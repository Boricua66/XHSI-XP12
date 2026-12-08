/*
 * XHSI XP12 Community Edition
 * Independent Weather Plugin
 * Beta 3 RC3 P04 - persistent host mode
 * SPDX-License-Identifier: GPL-2.0-or-later
 *
 * Original implementation.
 * Existing telemetry plugin is not modified.
 */

#define WIN32_LEAN_AND_MEAN
#define _WIN32_WINNT 0x0600

#include <winsock2.h>
#include <ws2tcpip.h>
#include <windows.h>
#include <stdio.h>
#include <stdlib.h>
#include <string.h>
#include <stdarg.h>
#include <errno.h>

#include "XPLMPlugin.h"
#include "XPLMProcessing.h"
#include "XPLMUtilities.h"
#include "XPLMMenus.h"

#define MAX_DEST 4
#define WEATHER_PORT 48003
#define REQUEST_PORT 49000
#define REPLY_PORT 49001
#define MAX_PACKET 1600
#define MAX_BATCH 128
#define AUTO_DELAY_MS 30000ULL

static SOCKET rx = INVALID_SOCKET;
static SOCKET tx = INVALID_SOCKET;

static struct sockaddr_in targets[MAX_DEST];
static int target_count = 0;

static XPLMMenuID parent_menu = NULL;
static XPLMMenuID weather_menu = NULL;
static int menu_index = -1;

static int ready = 0;
static int registered = 0;
static int active = 0;
static int verbose = 0;
static int loss_reported = 0;

enum weather_mode { MODE_DISABLED, MODE_MANUAL, MODE_AUTOMATIC };
static enum weather_mode acquisition_mode = MODE_DISABLED;

static int auto_pending = 0;
static ULONGLONG auto_due = 0;

static ULONGLONG last_packet = 0;
static ULONGLONG requested_at = 0;
static ULONGLONG last_report = 0;

static unsigned long long received = 0;
static unsigned long long forwarded = 0;
static unsigned long long rejected = 0;
static unsigned long long errors = 0;

static const unsigned char request[] = {
    'R','A','D','R',0,'5','0',0
};

static const unsigned char stop[] = {
    'R','A','D','R',0,'0',0
};

static void log_message(const char *format, ...)
{
    char message[512];
    char line[600];

    va_list args;

    va_start(args, format);
    vsnprintf(message, sizeof(message), format, args);
    va_end(args);

    snprintf(line, sizeof(line),
        "XHSI-weather: %s\n", message);

    XPLMDebugString(line);
}

static enum weather_mode read_mode(void)
{
    char root[2048];
    char path[4096];
    char line[64];
    FILE *file;

    XPLMGetSystemPath(root);
    snprintf(path, sizeof(path),
        "%sResources/plugins/xhsi-weather/mode.txt", root);
    file = fopen(path, "r");
    if (!file) {
        log_message("Mode file unavailable; acquisition disabled");
        return MODE_DISABLED;
    }
    if (!fgets(line, sizeof(line), file)) {
        fclose(file);
        log_message("Empty mode file; acquisition disabled");
        return MODE_DISABLED;
    }
    fclose(file);
    line[strcspn(line, "\r\n")] = '\0';
    if (strcmp(line, "Automatic") == 0) return MODE_AUTOMATIC;
    if (strcmp(line, "Manual") == 0) return MODE_MANUAL;
    if (strcmp(line, "Disabled") != 0)
        log_message("Unrecognized mode; acquisition disabled");
    return MODE_DISABLED;
}

static struct sockaddr_in simulator_address(void)
{
    struct sockaddr_in address;

    memset(&address, 0, sizeof(address));

    address.sin_family = AF_INET;
    address.sin_port = htons(REQUEST_PORT);
    address.sin_addr.s_addr = htonl(INADDR_LOOPBACK);

    return address;
}

static void report(void)
{
    log_message(
        "received=%llu forwarded=%llu rejected=%llu errors=%llu",
        received, forwarded, rejected, errors);
}

static int read_destinations(void)
{
    char root[2048];
    char path[4096];
    char line[256];
    char key[64];
    char value[64];
    char expected[64];

    char ips[MAX_DEST][64] = {{0}};
    int enabled[MAX_DEST] = {0};

    struct sockaddr_in candidate[MAX_DEST];

    int count = 0;
    int i;
    int j;
    FILE *file;

    XPLMGetSystemPath(root);

    snprintf(path, sizeof(path),
        "%sResources/plugins/XHSI_plugin.cfg", root);

    file = fopen(path, "r");

    if (!file) {
        /* A fresh main plugin uses loopback when no file exists. */
        if (errno == ENOENT) {
            memset(targets, 0, sizeof(targets));
            targets[0].sin_family = AF_INET;
            targets[0].sin_port = htons(WEATHER_PORT);
            targets[0].sin_addr.s_addr = htonl(INADDR_LOOPBACK);
            target_count = 1;
            log_message("No saved destinations; using main plugin loopback default");
            return 1;
        }
        log_message("Cannot read XHSI destination configuration");
        return 0;
    }

    while (fgets(line, sizeof(line), file)) {

        if (sscanf(line, "%63s %63s", key, value) != 2) {
            continue;
        }

        for (i = 0; i < MAX_DEST; ++i) {

            snprintf(expected, sizeof(expected),
                "dest_enable[%d]", i);

            if (strcmp(key, expected) == 0) {
                enabled[i] = strcmp(value, "1") == 0;
            }

            snprintf(expected, sizeof(expected),
                "dest_ip[%d]", i);

            if (strcmp(key, expected) == 0) {
                snprintf(ips[i], sizeof(ips[i]),
                    "%s", value);
            }
        }
    }

    fclose(file);

    for (i = 0; i < MAX_DEST; ++i) {

        struct sockaddr_in address;
        unsigned long ip;
        int duplicate = 0;

        if (!enabled[i]) {
            continue;
        }

        memset(&address, 0, sizeof(address));

        address.sin_family = AF_INET;
        address.sin_port = htons(WEATHER_PORT);

        if (InetPtonA(AF_INET, ips[i],
            &address.sin_addr) != 1) {

            log_message("Invalid destination %d", i);
            continue;
        }

        ip = ntohl(address.sin_addr.s_addr);

        if (ip == 0 || ip >= 0xE0000000UL) {

            log_message("Skipped non-unicast address %s",
                ips[i]);
            continue;
        }

        for (j = 0; j < count; ++j) {

            if (candidate[j].sin_addr.s_addr ==
                address.sin_addr.s_addr) {

                duplicate = 1;
                break;
            }
        }

        if (!duplicate) {
            candidate[count++] = address;

            log_message("Destination %s:%d",
                ips[i], WEATHER_PORT);
        }
    }

    if (count == 0) {
        log_message("No enabled unicast destinations");
        return 0;
    }

    memcpy(targets, candidate,
        (size_t)count * sizeof(candidate[0]));

    target_count = count;

    return 1;
}

static void close_sockets(void)
{
    if (rx != INVALID_SOCKET) {
        closesocket(rx);
        rx = INVALID_SOCKET;
    }

    if (tx != INVALID_SOCKET) {
        closesocket(tx);
        tx = INVALID_SOCKET;
    }
}

static int open_sockets(void)
{
    struct sockaddr_in local;
    u_long nonblocking = 1;
    int buffer_size = 262144;

    if (rx != INVALID_SOCKET &&
        tx != INVALID_SOCKET) {
        return 1;
    }

    close_sockets();

    rx = socket(AF_INET, SOCK_DGRAM, IPPROTO_UDP);
    tx = socket(AF_INET, SOCK_DGRAM, IPPROTO_UDP);

    if (rx == INVALID_SOCKET ||
        tx == INVALID_SOCKET) {
        goto failed;
    }

    memset(&local, 0, sizeof(local));

    local.sin_family = AF_INET;
    local.sin_port = 0;
    local.sin_addr.s_addr = htonl(INADDR_LOOPBACK);

    if (bind(rx,
        (struct sockaddr *)&local,
        sizeof(local)) == SOCKET_ERROR) {
        goto failed;
    }

    setsockopt(rx, SOL_SOCKET, SO_RCVBUF,
        (const char *)&buffer_size,
        sizeof(buffer_size));

    if (ioctlsocket(rx, FIONBIO,
        &nonblocking) == SOCKET_ERROR) {
        goto failed;
    }

    if (ioctlsocket(tx, FIONBIO,
        &nonblocking) == SOCKET_ERROR) {
        goto failed;
    }

    return 1;

failed:

    log_message("Socket initialization failed: %d",
        WSAGetLastError());

    close_sockets();

    return 0;
}

static void request_radar(void)
{
    struct sockaddr_in endpoint = simulator_address();

    /* Manual or automatic acquisition consumes the
       single pending startup request. */

    auto_pending = 0;

    if (!ready || acquisition_mode == MODE_DISABLED) {
        log_message("RADR request refused: acquisition disabled or plugin not ready");
        return;
    }

    if (!read_destinations() || !open_sockets()) {
        return;
    }

    if (sendto(rx,
        (const char *)request,
        (int)sizeof(request), 0,
        (struct sockaddr *)&endpoint,
        sizeof(endpoint)) != (int)sizeof(request)) {

        log_message("RADR request failed: %d",
            WSAGetLastError());

        return;
    }

    received = 0;
    forwarded = 0;
    rejected = 0;
    errors = 0;

    requested_at = GetTickCount64();
    last_report = requested_at;
    last_packet = 0;
    loss_reported = 0;
    active = 1;

    log_message("RADR requested; %d destinations",
        target_count);
}

static void stop_radar(void)
{
    struct sockaddr_in endpoint = simulator_address();

    if (auto_pending) {
        auto_pending = 0;
        log_message("Pending automatic RADR request cancelled");
    }

    if (active) {

        /*
         * Best-effort stop only while recent reception
         * suggests that this requester owns the feed.
         */

        if (rx != INVALID_SOCKET &&
            last_packet != 0 &&
            GetTickCount64() - last_packet < 1000) {

            if (sendto(rx,
                (const char *)stop,
                (int)sizeof(stop), 0,
                (struct sockaddr *)&endpoint,
                sizeof(endpoint)) == (int)sizeof(stop)) {

                log_message("RADR stop requested");
            }
        }

        report();
    }

    active = 0;
    close_sockets();

    log_message("Weather relay stopped");
}

static int valid_packet(
    const unsigned char *packet,
    int length,
    const struct sockaddr_in *sender)
{
    if (sender->sin_addr.s_addr !=
        htonl(INADDR_LOOPBACK)) {
        return 0;
    }

    if (ntohs(sender->sin_port) != REPLY_PORT) {
        return 0;
    }

    if (length < 29 ||
        (length - 5) % 24 != 0) {
        return 0;
    }

    return memcmp(packet, "RADR", 4) == 0;
}

static float weather_loop(
    float elapsed,
    float since_loop,
    int counter,
    void *refcon)
{
    unsigned char packet[MAX_PACKET];

    struct sockaddr_in sender;

    int sender_length;
    int length;
    int batch;
    int i;

    ULONGLONG now;

    (void)elapsed;
    (void)since_loop;
    (void)counter;
    (void)refcon;

    /*
     * One automatic acquisition per enable cycle.
     * Never automatically reclaim an interrupted feed.
     */

    now = GetTickCount64();

    if (ready && auto_pending) {

        if (auto_due == 0) {

            auto_due = now + AUTO_DELAY_MS;

            log_message(
                "Flight loop active; 30-second stabilization started");
        }

        if (now >= auto_due) {

            auto_pending = 0;

            log_message("Automatic startup RADR acquisition");

            request_radar();
        }
    }

    if (!active || rx == INVALID_SOCKET) {
        return 0.1f;
    }

    for (batch = 0; batch < MAX_BATCH; ++batch) {

        sender_length = sizeof(sender);

        length = recvfrom(rx,
            (char *)packet, sizeof(packet), 0,
            (struct sockaddr *)&sender,
            &sender_length);

        if (length == SOCKET_ERROR) {

            int code = WSAGetLastError();

            if (code == WSAEWOULDBLOCK) {
                break;
            }

            if (code == WSAEMSGSIZE) {
                ++rejected;
                continue;
            }

            ++errors;
            break;
        }

        if (!valid_packet(packet, length, &sender)) {
            ++rejected;
            continue;
        }

        if (received == 0) {
            log_message("First RADR packet: %d bytes",
                length);
        }

        if (loss_reported) {
            log_message("RADR reception restored");
        }

        last_packet = GetTickCount64();
        loss_reported = 0;

        ++received;

        for (i = 0; i < target_count; ++i) {

            int result = sendto(tx,
                (const char *)packet,
                length, 0,
                (struct sockaddr *)&targets[i],
                sizeof(targets[i]));

            if (result == length) {
                ++forwarded;
            } else {
                ++errors;
            }
        }
    }

    now = GetTickCount64();

    if (!loss_reported &&
        now - (last_packet ?
            last_packet : requested_at) > 5000) {

        log_message(
            "No recent RADR reception; manual resend available");

        loss_reported = 1;
    }

    if (verbose && now - last_report >= 5000) {
        report();
        last_report = now;
    }

    return 0.02f;
}

static void menu_handler(void *menu, void *item)
{
    const char *action = (const char *)item;

    (void)menu;

    if (!ready || !action) {
        return;
    }

    if (strcmp(action, "request") == 0) {
        request_radar();
    } else if (strcmp(action, "stop") == 0) {
        stop_radar();
    } else if (strcmp(action, "logging") == 0) {

        verbose = !verbose;

        log_message("UDP logging %s",
            verbose ? "enabled" : "disabled");

        report();
    }
}

PLUGIN_API int XPluginStart(
    char *name,
    char *signature,
    char *description)
{
    strcpy(name, "XHSI Weather RC3 P04");
    strcpy(signature, "boricua66.xhsi-weather");
    strcpy(description,
        "Independent RADR acquisition and distribution");

    parent_menu = XPLMFindPluginsMenu();

    if (!parent_menu) {
        return 0;
    }

    menu_index = XPLMAppendMenuItem(
        parent_menu, "XHSI Weather", NULL, 0);

    if (menu_index < 0) {
        return 0;
    }

    weather_menu = XPLMCreateMenu(
        "XHSI Weather", parent_menu,
        menu_index, menu_handler, NULL);

    if (!weather_menu) {
        XPLMRemoveMenuItem(parent_menu, menu_index);
        menu_index = -1;
        return 0;
    }

    XPLMAppendMenuItem(weather_menu,
        "Request / Resend RADR",
        (void *)"request", 0);

    XPLMAppendMenuItem(weather_menu,
        "Stop / Cancel Weather Relay",
        (void *)"stop", 0);

    XPLMAppendMenuItem(weather_menu,
        "Toggle UDP Logging",
        (void *)"logging", 0);

    log_message("P04 loaded; configurable acquisition");

    return 1;
}

PLUGIN_API int XPluginEnable(void)
{
    WSADATA data;

    if (WSAStartup(MAKEWORD(2, 2), &data) != 0) {
        log_message("Winsock initialization failed");
        return 0;
    }

    ready = 1;

    acquisition_mode = read_mode();
    auto_pending = acquisition_mode == MODE_AUTOMATIC;
    auto_due = 0;

    log_message("Acquisition mode: %s",
        acquisition_mode == MODE_AUTOMATIC ? "Automatic" :
        acquisition_mode == MODE_MANUAL ? "Manual" : "Disabled");
    if (auto_pending) {
        log_message(
            "Automatic RADR acquisition pending first flight loop");
    }

    XPLMRegisterFlightLoopCallback(
        weather_loop, 0.1f, NULL);

    registered = 1;

    return 1;
}

PLUGIN_API void XPluginDisable(void)
{
    if (registered) {

        XPLMUnregisterFlightLoopCallback(
            weather_loop, NULL);

        registered = 0;
    }

    stop_radar();

    if (ready) {
        WSACleanup();
        ready = 0;
    }
}

PLUGIN_API void XPluginStop(void)
{
    if (registered || ready) {
        XPluginDisable();
    }

    if (weather_menu) {
        XPLMDestroyMenu(weather_menu);
        weather_menu = NULL;
    }

    if (parent_menu && menu_index >= 0) {

        XPLMRemoveMenuItem(parent_menu, menu_index);
        menu_index = -1;
    }
}

PLUGIN_API void XPluginReceiveMessage(
    XPLMPluginID from,
    int message,
    void *parameter)
{
    /*
     * Postpone a pending startup request when the user
     * aircraft loads or is positioned at a new airport.
     * Do not rearm an already consumed request.
     */

    if (from != XPLM_PLUGIN_XPLANE ||
        !ready || !auto_pending) {
        return;
    }

    if ((message == XPLM_MSG_PLANE_LOADED &&
         parameter == NULL) ||
        message == XPLM_MSG_AIRPORT_LOADED) {

        auto_due = 0;

        log_message(
            "Flight loading event; startup stabilization deferred");
    }
}