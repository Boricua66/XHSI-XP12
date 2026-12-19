#!/usr/bin/env bash
# XHSI XP12 Community Edition | Linux x64 | GPL-2.0-or-later
# Run as your normal desktop user. No downloads or privileged operations.
set -euo pipefail
export LC_ALL=C
umask 077
unset CDPATH
backup= recovery= success=0
fail() { printf 'FAIL - %s\n' "$*" >&2; exit 1; }
finish() {
    if (( ! success )); then
        echo "FAIL - Incomplete. Keep X-Plane and XHSI closed." >&2
        if [[ -n $backup ]]; then printf 'Backup location: %s\n' "$backup" >&2; fi
        if [[ -n $recovery ]]; then printf 'Preserved files: %s\n' "$recovery" >&2; fi
    fi
}
trap finish EXIT
trap 'exit 1' HUP INT TERM
(( $# == 0 )) || [[ $# == 1 && $1 == --restore ]] || fail 'Use bash install.sh [--restore]'
action=${1:-install}
pkg=$(cd -P -- "$(dirname -- "$0")" && pwd -P)
home=$(cd -P -- "$HOME" && pwd -P)
store="$home/XHSI-Backups"
jar=XHSI-XP12-Community.jar
desktop=xhsi-xp12-community.desktop
menu="$home/.local/share/applications/$desktop"
tele=XHSI2_plugin/64/lin.xpl
wx=xhsi-weather/64/lin.xpl
sim="$pkg/Simulator-computer"
auto="$pkg/Weather-configuration/mode.txt"
jhash=df5d8a670eb287ad23c804c6c6cc978d64a47c5e2dca1b1a2790b11b82775b5d
thash=945341217472142424d8bae158891bb9644fd005f515f51cc5ae85d1133dac08
whash=f2932ad74d8187521cf6e6b034594009cb5e61c1fd6896efe4ca4f948d59fcde

verify() {
    local sum
    [[ -f $1 && ! -L $1 ]] || fail "Missing or linked file: $1"
    sum=$(sha256sum < "$1")
    [[ ${sum%% *} == "$2" ]] || fail "SHA-256 mismatch: $1"
}
closed() {
    local live
    live=$(ps -eww -o comm=,args= | awk '
        { name=tolower($1); line=tolower($0) }
        name ~ /^(x-plane|xhsi)/ || (name ~ /^java/ && line ~ /xhsi|[ /]test[.]jar/) {print $1}')
    [[ -z $live ]] || fail 'Close X-Plane and XHSI before continuing.'
}
folder() {
    local dir=$1
    [[ -n $dir ]] || return 0
    if [[ $dir == "~/"* ]]; then dir="$home/${dir:2}"; fi
    [[ -d $dir && $dir != *$'\n'* ]] || fail "Folder not found: $dir"
    (cd -P -- "$dir" && pwd -P)
}
# Fingerprint relative paths, regular file contents and link targets.
fingerprint() (
    cd -- "$1"
    { find . -printf '%y %p %l\0' | sort -z
      find . -type f -print0 | sort -z | xargs -0 -r sha256sum
    } | sha256sum
)
verify "$sim/$tele" "$thash"
verify "$sim/$wx" "$whash"
verify "$pkg/Display-computer/$jar" "$jhash"
cmp -s "$auto" <(printf 'Automatic\n') || fail 'Invalid supplied mode.txt'
closed
[[ ! -L $store ]] || fail 'Backup folder cannot be a link.'
# Lock the existing home directory without creating a lock file.
exec 9<"$home"
flock -n 9 || fail 'Another upgrade or restore is active.'
offer() {
    local d prev
    [[ -d $1 && -x $1 && $1 != *$'\n'* ]] || return 0
    d=$(folder "$1") || return 0
    [[ $d/ != "$store/"* && $d/ != "$pkg/"* && $d != "$home" ]] || return 0
    if [[ $role == X-Plane ]]; then
        [[ -d $d/Resources/plugins ]] || return 0
    else
        [[ $d != */Display-computer || ! -f $d/../SHA256SUMS.txt ]] || return 0
    fi
    for prev in "${choices[@]}"; do
        [[ $prev != "$d" ]] || return 0
    done
    choices+=("$d")
}
choose() {
    local role=$1 list="$home/.x-plane/x-plane_install_12.txt" d i reply
    local -a choices=() others=()
    printf '\nLooking for %s folders...\n' "$role"
    if [[ $role == X-Plane ]]; then
        if [[ -f $list && -r $list ]]; then
            while IFS= read -r d || [[ -n $d ]]; do
                d=${d#$'\xef\xbb\xbf'}
                offer "${d%$'\r'}"
            done < "$list"
        fi
        offer "$home/X-Plane 12"
        offer "$home/X-Plane-12"
    else
        # Walk profiles in descending preference-file time, regardless of JAR age.
        local hit
        local -a profiles=() partial=()
        local -A has_jar=()
        while IFS= read -r -d '' hit; do
            d=${hit#* }
            d=${d%/*}
            if [[ $hit == */XHSI.properties ]]; then
                profiles+=("$d")
            else
                has_jar["$d"]=1
                if [[ ! -f $d/XHSI.properties ]]; then others+=("$d"); fi
            fi
        done < <(find "$home" \( -path "$store" -o -samefile "$pkg" -o -path "$home/.local/share/Trash" \) -prune -o \
            -type f \( -name XHSI.properties -o -iname 'XHSI*.jar' \) -printf '%T@ %p\0' 2>/dev/null | sort -z -k1,1nr)
        for d in "${profiles[@]}"; do
            if [[ ${has_jar[$d]+yes} ]]; then offer "$d"; else partial+=("$d"); fi
        done
        for d in "${partial[@]}" "${others[@]}"; do offer "$d"; done
    fi
    local visible=${#choices[@]}
    if [[ $role == XHSI ]] && (( visible > 5 )); then visible=5; fi
    for ((i=0; i<visible; i++)); do printf '  %d) %s\n' "$((i+1))" "${choices[i]}"; done
    if (( visible < ${#choices[@]} )); then
        printf 'M to show the remaining %d folders, or type a folder path.\n' "$((${#choices[@]}-visible))"
    fi
    if (( ${#choices[@]} )); then echo 'Enter selects 1. Check the path before accepting.'
    else echo 'No match. Type an existing folder or S to skip.'; fi
    while true; do
        IFS= read -r -p "$role - number, folder path without quotes, or S to skip: " reply
        case $reply in
            s|S|skip|Skip|SKIP) selected=; return ;;
            '') (( ${#choices[@]} )) || continue; reply=1 ;;
        esac
        if [[ $reply == [mM] ]] && (( visible < ${#choices[@]} )); then
            for ((i=visible; i<${#choices[@]}; i++)); do
                printf '  %d) %s\n' "$((i+1))" "${choices[i]}"
            done
            visible=${#choices[@]}
            continue
        fi
        if [[ $reply =~ ^[0-9]+$ ]]; then
            for ((i=0; i<visible; i++)); do
                if [[ $reply == "$((i+1))" ]]; then selected=${choices[i]}; return; fi
            done
            echo 'Choose a listed number.'
        else
            selected=$(folder "$reply")
            return
        fi
    done
}
if [[ $action == install ]]; then
    choose X-Plane
    xp=$selected
    choose XHSI
    app=$selected
else
    shopt -s nullglob
    for b in "$store"/20*; do
        if [[ -d $b && -f $b/READY && ! -L $b ]]; then backup=$b; fi
    done
    [[ -n $backup ]] || fail 'No completed backup found.'
    [[ ! -e $backup/RESTORED ]] || fail 'Latest backup already restored.'
    [[ $(fingerprint "$backup/original") == "$(<"$backup/READY")" ]] || fail 'Backup integrity mismatch.'
    mapfile -t roots < "$backup/original/locations"
    (( ${#roots[@]} == 2 )) || fail 'Invalid backup paths.'
    xp=${roots[0]}
    app=${roots[1]}
fi
[[ -n $xp || -n $app ]] || fail 'Both roles skipped. No files changed.'
for dir in "$xp" "$app"; do
    [[ -n $dir ]] || continue
    [[ $dir == /* && $dir != / && $(folder "$dir") == "$dir" ]] || fail "Invalid path: $dir"
    [[ $dir/ != "$pkg/"* ]] || fail "Choose an installed folder outside the extracted ZIP."
    [[ $store/ != "$dir/"* && $dir/ != "$store/"* ]] || fail 'Keep backups outside both installations.'
done
plugins="$xp/Resources/plugins"
mode="$plugins/xhsi-weather/mode.txt"
paths=() names=()
track() {
    [[ ! -L $1 ]] || fail "Linked destination: $1"
    if [[ -e $1 ]]; then
        if [[ $3 == dir ]]; then [[ -d $1 ]] || fail "Expected folder: $1"
        else [[ -f $1 ]] || fail "Expected file: $1"; fi
    fi
    paths+=("$1"); names+=("$2")
}
if [[ -n $xp ]]; then
    [[ -d $plugins && -w $plugins && $(folder "$plugins") == "$plugins" ]] ||
        fail 'Select the X-Plane root containing writable Resources/plugins.'
    [[ $app/ != "$plugins/"* && $pkg/ != "$plugins/"* ]] || fail 'Keep the app and extracted ZIP outside plugins.'
    for item in XHSI2_plugin xhsi-weather; do
        track "$plugins/$item" "$item" dir
        for dir in "$plugins/$item" "$plugins/$item/64"; do
            [[ ! -L $dir && ( ! -e $dir || ( -d $dir && -w $dir ) ) ]] || fail "Unsafe folder: $dir"
        done
    done
    track "$plugins/XHSI_plugin.cfg" XHSI_plugin.cfg file
    for f in "$plugins/$tele" "$plugins/$wx" "$mode"; do
        [[ ! -L $f && ( ! -e $f || -f $f ) ]] || fail "Unsafe file: $f"
    done
fi
if [[ -n $app ]]; then
    [[ -w $app && $app/ != "$pkg/"* ]] || fail 'Choose your writable installed application folder.'
    shopt -s nullglob nocaseglob
    jars=("$app"/XHSI*.jar)
    shopt -u nullglob nocaseglob
    if [[ $action == install ]]; then
        [[ -f $app/XHSI.properties || ${#jars[@]} -gt 0 ]] || fail 'Choose a folder with XHSI.properties or an XHSI JAR.'
    else
        shopt -s nullglob nocaseglob
        jars=("$backup"/original/XHSI*.jar)
        shopt -u nullglob nocaseglob
    fi
    track "$app/$jar" "$jar" file
    for f in "${jars[@]}"; do
        name=${f##*/}
        if [[ $name != "$jar" ]]; then track "$app/$name" "$name" file; fi
    done
    track "$app/XHSI.properties" XHSI.properties file
    # A declined offer and older backups never change a menu entry on restore.
    if [[ $action == install || -f $backup/menu-selected ]]; then
        for dir in "$home/.local" "$home/.local/share" "$home/.local/share/applications"; do
            [[ ! -L $dir && ( ! -e $dir || -d $dir ) ]] || fail "Unsafe menu folder: $dir"
        done
        track "$menu" "$desktop" file
    fi
    if [[ $action == install ]] && ! type -P java >/dev/null; then
        echo 'WARNING - Java was not found. XHSI cannot start until a desktop Java runtime is installed and java is on PATH.' >&2
    fi
fi
put_mode=0
if [[ $action == install && -n $xp ]]; then
    if [[ ! -f $mode ]]; then
        put_mode=1
        echo 'Missing mode.txt. Automatic will be installed if you confirm.'
    else
        value=
        [[ -r $mode ]] || fail "Cannot read $mode"
        IFS= read -r -d '' -n 256 value < "$mode" || :
        value=${value%%$'\n'*}
        value=${value%%$'\r'*}
        case $value in
            Automatic|Manual|Disabled) printf 'Keeping mode.txt: %s\n' "$value" ;;
            *) printf 'Unrecognized first line of mode.txt: %q\n' "$value"
               read -r -p 'Use Automatic instead? [y/N] ' answer
               case $answer in
                   y|Y|yes|YES|Yes) put_mode=1 ;;
                   *) echo 'Keeping the unrecognized value. Weather acquisition will remain disabled.' ;;
               esac ;;
        esac
    fi
fi

# Copy to a unique file beside the target, then switch it into place.
put() {
    local tmp
    mkdir -p -- "$(dirname -- "$2")"
    tmp=$(mktemp -- "$2.upgrade.XXXXXXXX")
    cp -- "$1" "$tmp"
    chmod 644 "$tmp"
    cmp -s "$1" "$tmp" || fail "Copy mismatch: $2"
    mv -T -- "$tmp" "$2"
}
menu_entry() {
    # A desktop Path is a string, not a shell command. Keep spaces literal.
    local path=$app
    path=${path//\\/\\\\}
    path=${path//$'\t'/\\t}
    path=${path//$'\r'/\\r}
    printf '%s\n' '[Desktop Entry]' 'Type=Application' 'Name=XHSI XP12 Community' \
        "Path=$path" 'Exec=java -jar XHSI-XP12-Community.jar' 'Terminal=false'
}
offer_menu() {
    local choice
    printf 'Create a menu shortcut? [Y/n] '
    if ! IFS= read -r choice; then echo 'No response. Shortcut unchanged.'; return; fi
    case $choice in
        ''|y|Y|yes|YES|Yes) ;;
        *) echo 'Shortcut unchanged.'; return ;;
    esac
    # Only overwrite the same file that was backed up, or create a new one.
    if [[ -f $original/$desktop ]]; then
        [[ -f $menu && ! -L $menu ]] && cmp -s "$original/$desktop" "$menu" ||
            fail 'Menu entry changed during installation. Left it untouched.'
    else
        [[ ! -e $menu && ! -L $menu ]] || fail 'A menu entry appeared during installation. Left it untouched.'
    fi
    menu_entry > "$backup/menu-selected"
    put "$backup/menu-selected" "$menu"
    cmp -s "$backup/menu-selected" "$menu" || fail 'Shortcut verification failed.'
    echo 'Open the application menu and type XHSI. Select XHSI XP12 Community.'
}
printf '\nXHSI R2 + WX-012A | %s\n' "$action"
printf 'Simulator: %s\nDisplay:   %s\n' "${xp:-skipped}" "${app:-skipped}"
if [[ $action == install ]]; then
    planned="$store/$(date -u +%Y%m%dT%H%M%S.%NZ)"
    printf 'Backup folder: %s\n' "$planned"
    for f in "${paths[@]}"; do
        if [[ -e $f ]]; then printf '  Back up: %s\n' "$f"; fi
    done
    if [[ -n $xp ]]; then
        printf '  Install: %s\n' "$plugins/$tele" "$plugins/$wx"
        if (( put_mode )); then printf '  Set Automatic: %s\n' "$mode"
        else printf '  Keep: %s\n' "$mode"; fi
    fi
    if [[ -n $app ]]; then
        printf '  Install: %s\n  Optional menu shortcut after PASS: %s\n' "$app/$jar" "$menu"
    fi
    echo 'Existing preferences and plugin settings stay in place. Installed files will be verified.'
else
    printf 'Use backup: %s\nKeep current items inside this backup before restoring.\n' "$backup"
    for i in "${!paths[@]}"; do
        if [[ -e $backup/original/${names[i]} ]]; then printf '  Restore: %s\n' "${paths[i]}"
        elif [[ -e ${paths[i]} ]]; then printf '  Move aside: %s\n' "${paths[i]}"; fi
    done
fi
read -r -p "Proceed with $action? [y/N] " answer
case $answer in
    y|Y|yes|YES|Yes) ;;
    *) echo 'Cancelled. No files changed.'; success=1; exit 0 ;;
esac
closed
if [[ $action == install ]]; then
    mkdir -p -- "$store"
    mkdir -- "$planned"
    backup=$planned
    printf 'Backup location: %s\n' "$backup"
    original="$backup/original"
    mkdir -- "$original"
    printf '%s\n%s\n' "$xp" "$app" > "$original/locations"
    for i in "${!paths[@]}"; do
        src=${paths[i]}
        [[ -e $src ]] || continue
        dst="$original/${names[i]}"
        cp -a -- "$src" "$dst"
        diff -qr --no-dereference -- "$src" "$dst" || fail "Backup mismatch: $src"
    done
    fingerprint "$original" > "$backup/digest"
    closed
    mv -T -- "$backup/digest" "$backup/READY"
    if [[ -n $xp ]]; then
        put "$sim/$tele" "$plugins/$tele"
        put "$sim/$wx" "$plugins/$wx"
        if (( put_mode )); then put "$auto" "$mode"; fi
    fi
    if [[ -n $app ]]; then put "$pkg/Display-computer/$jar" "$app/$jar"; fi
    if [[ -n $xp ]]; then
        verify "$plugins/$tele" "$thash"
        verify "$plugins/$wx" "$whash"
        if (( put_mode )); then cmp -s "$auto" "$mode" || fail 'mode.txt mismatch'; fi
    fi
    if [[ -n $app ]]; then verify "$app/$jar" "$jhash"; fi
    echo 'PASS - Three package binaries and all selected installed binaries verified.'
    if [[ -n $app ]]; then
        echo 'Warning: older shortcuts still start the previous XHSI.'
        printf 'Terminal fallback:\ncd -- %q && java -jar %q\n' "$app" "$jar"
        offer_menu
    else
        echo 'Simulator only. Run bash install.sh on the display computer for the launch command.'
    fi
else
    printf 'Restoring: %s\n' "$backup"
    recovery=$(mktemp -d -- "$backup/before-restore.XXXXXXXX")
    printf 'Keeping current files in: %s\n' "$recovery"
    for i in "${!paths[@]}"; do
        dst=${paths[i]}
        item=${names[i]}
        src="$backup/original/$item"
        if [[ -e $dst ]]; then mv -T -- "$dst" "$recovery/$item"; fi
        if [[ -e $src ]]; then
            if [[ $item == "$desktop" ]]; then mkdir -p -- "$(dirname -- "$dst")"; fi
            cp -a -- "$src" "$dst"
            diff -qr --no-dereference -- "$src" "$dst" || fail "Restore mismatch: $dst"
        else
            [[ ! -e $dst ]] || fail "Unexpected item: $dst"
        fi
    done
    printf '%s\n' "$recovery" > "$backup/RESTORED"
    echo 'PASS - Previous installation restored and compared with the backup.'
fi
success=1
