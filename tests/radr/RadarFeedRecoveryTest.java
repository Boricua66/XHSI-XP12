/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Added during XHSI XP12 development.
 * Last recorded development change: 2026-11-30.
 * Existing copyright and license notices are preserved.
 * SPDX-License-Identifier: GPL-2.0-or-later
 */

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.lang.reflect.Field;

import net.sourceforge.xhsi.model.WeatherRepository;
import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder;

public class RadarFeedRecoveryTest {

    private static int passed = 0;

    private static void check(boolean condition, String message) {
        if (!condition) {
            throw new AssertionError(message);
        }
        passed++;
        System.out.println("PASS: " + message);
    }

    private static void modern(WeatherRepository repository) {

        ByteBuffer packet = ByteBuffer.allocate(29)
                .order(ByteOrder.LITTLE_ENDIAN);

        packet.put(new byte[] {'R','A','D','R','5'});
        packet.putFloat(10.0f);
        packet.putFloat(10.0f);
        packet.putFloat(2250.0f);
        packet.putFloat(2750.0f);
        packet.putFloat(0.5f);
        packet.putFloat(1.0f);

        repository.updateRadarPoints(
                RadarPacketDecoder.decode(packet.array(), 29));
    }

    private static void legacy(WeatherRepository repository) {
        byte[] slice = new byte[61];
        slice[0] = 5;
        repository.updateArea(10, 10, 0, slice);
    }

    private static void ageFeed(
            WeatherRepository repository,
            String fieldName,
            long ageMillis) throws Exception {

        Field field =
                WeatherRepository.class.getDeclaredField(fieldName);

        field.setAccessible(true);

        field.setLong(repository,
                System.currentTimeMillis() - ageMillis);
    }

    public static void main(String[] args) throws Exception {

        WeatherRepository repository = new WeatherRepository();

        check(!repository.updated(),
                "Initial feed inactive");

        legacy(repository);

        check(repository.updated(),
                "Legacy feed activates reception status");

        check(repository.get_storm_level(10, 10) == 5,
                "Legacy weather intensity available");

        modern(repository);

        check(repository.get_storm_level(10, 10) == 9,
                "Modern feed takes precedence");

        ageFeed(repository, "lastRadarUpdate", 7000L);

        legacy(repository);

        check(repository.updated(),
                "Active legacy feed maintains reception status");

        check(repository.get_storm_level(10, 10) == 5,
                "Expired modern feed falls back to legacy");

        ageFeed(repository, "last_update", 7000L);

        check(!repository.updated(),
                "Both expired feeds deactivate reception status");

        check(repository.get_storm_level(10, 10) == -2,
                "Both expired feeds return unknown weather");

        modern(repository);

        check(repository.updated(),
                "Modern feed recovery activates reception status");

        check(repository.get_storm_level(10, 10) == 9,
                "Modern weather restored after interruption");

        check(repository.get_interpolated_storm_level(10, 10) == 9,
                "Fine resolution query restored");

        repository.init();

        check(!repository.updated(),
                "Reset clears both feed timestamps");

        check(repository.get_storm_level(10, 10) == -2,
                "Reset clears weather samples");

        System.out.println("ALL " + passed + " TESTS PASSED");
    }
}
