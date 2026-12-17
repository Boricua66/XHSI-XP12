/*
 * XHSI XP12 Community Edition
 * XP12 modernization project: Boricua66
 * Modified from upstream XHSI revision 457.
 * Last recorded development change: 2026-11-30.
 * Existing copyright and license notices are preserved.
 */

/**
* WeatherRepository.java
* 
* Manages and provides access to the weather data
* via various accessors and search methods.
* 
* Copyright (C) 2017 Nicolas Carel
* 
* This program is free software; you can redistribute it and/or
* modify it under the terms of the GNU General Public License
* as published by the Free Software Foundation; either version 2 
* of the License, or (at your option) any later version.
*
* This library is distributed in the hope that it will be useful,
* but WITHOUT ANY WARRANTY; without even the implied warranty of
* MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
* GNU General Public License for more details.
* 
* You should have received a copy of the GNU Lesser General Public
* License along with this library; if not, write to the Free Software
* Foundation, Inc., 51 Franklin Street, Fifth Floor, Boston, MA  02110-1301  USA
*/

package net.sourceforge.xhsi.model;

import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.List;
import net.sourceforge.xhsi.model.xplane.RadarPacketDecoder.WeatherPoint;
import net.sourceforge.xhsi.model.xplane.RadarWeatherGrid;
import java.util.logging.Logger;

public class WeatherRepository {

	private static final Logger logger = Logger.getLogger("net.sourceforge.xhsi");

	private static WeatherRepository single_instance;

	private ArrayList<WeatherArea> weather_areas;
	
	private volatile long last_update;

        private final RadarWeatherGrid radarGrid =
                new RadarWeatherGrid(100000, 90000L);

        private volatile long lastRadarUpdate = 0L;

        private static final long FEED_TIMEOUT_MS = 6000L;

        private boolean feedActive(long timestamp) {
                long age = System.currentTimeMillis() - timestamp;
                return timestamp > 0L &&
                        age >= 0L && age < FEED_TIMEOUT_MS;
        }

        private boolean useModernRadar() {
                return feedActive(lastRadarUpdate);
        }

        public void updateRadarPoints(List<WeatherPoint> points) {
                long now = System.currentTimeMillis();
                radarGrid.update(points, now);
                lastRadarUpdate = now;
        }

        private float modernStormLevel(float lat, float lon, boolean interpolate) {
                if (Float.isNaN(lat) || Float.isInfinite(lat) ||
                    Float.isNaN(lon) || Float.isInfinite(lon) ||
                    lat < -90.0f || lat > 90.0f) {
                        return RadarWeatherGrid.UNKNOWN;
                }

                double normalized = lon;
                normalized = ((normalized + 180.0) % 360.0
                        + 360.0) % 360.0 - 180.0;

                long now = System.currentTimeMillis();
                float ratio = interpolate
                        ? radarGrid.interpolatedPrecipitationAt(lat, (float) normalized, now)
                        : radarGrid.precipitationAt(lat, (float) normalized, now);

                if (ratio < 0.0f) return ratio;
                if (ratio == 0.0f) return 0.0f;

                return Math.max(1.0f, ratio * 9.0f);
        }

	public WeatherRepository() {
		init();
	}
	
	public static WeatherRepository get_instance() {
		if (WeatherRepository.single_instance == null) {
			WeatherRepository.single_instance = new WeatherRepository();
		}
		return WeatherRepository.single_instance;
	}

	public void addWeatherArea(WeatherArea area) {
		weather_areas.add(area);
		this.dumpAreas();
	}

	public void init() { 
		weather_areas = new ArrayList<WeatherArea>();
		last_update=0;
                radarGrid.clear();
                lastRadarUpdate = 0L;
	}
	
    public void dumpAreas() {
    	logger.fine("Dumping Weather areas... ");
    	for (WeatherArea area:weather_areas ) {
    		logger.fine(" min_lat: " + area.min_lat);
    		logger.fine(" max_lat: " + area.max_lat);
    		logger.fine(" min_lon: " + area.min_lon);
    		logger.fine(" max_lon: " + area.max_lon);
    		logger.fine(" number_of_rows: " + area.number_of_rows);
    		logger.fine(" number_of_columns: " + area.number_of_columns);
    		logger.fine(" grid_size_x: " + area.grid_size_x);
    		logger.fine(" grid_size_y: " + area.grid_size_y);
    		logger.fine(" grid_step_x: " + area.grid_step_x);
    		logger.fine(" grid_step_y: " + area.grid_step_y);
    	}
    }
	
	public WeatherArea findWeatherArea( float lat, float lon ) {
		// find the first aera containing the coordinates
		for (WeatherArea area:weather_areas ) {
			if (lat >= area.min_lat && lat < area.max_lat && lon >= area.min_lon && lon < area.max_lon) {
				return area;
			}
		}
		return null;
	}

	public void updateArea(float lat, float lon, int slice_pos, byte[] slice) {
		WeatherArea area = findWeatherArea(lat, lon);
		if (area == null) {
			area = new WeatherArea( 61,  62,  lat,  lat+1,  lon,  lon+1);
			this.addWeatherArea(area);
		}
		area.write_slice(slice_pos, slice);
		last_update = System.currentTimeMillis();
	}
	
	public boolean updated() {
                return feedActive(lastRadarUpdate) ||
                        feedActive(last_update);
        }
	
	public String get_area_name( float lat, float lon ) {
		WeatherArea area = findWeatherArea( lat, lon );
		if (area != null) { 
			return area.name;
		} else {
			return "N/A";
		}
	}
	
	public int get_lat_offset( float lat, float lon ) {
		WeatherArea area = findWeatherArea( lat, lon );
		if (area != null) { 
			return area.get_lat_offset(  lat,  lon );
		} else {
			return -1;
		}
	}

	public int get_lon_offset( float lat, float lon ) {
		WeatherArea area = findWeatherArea( lat, lon );
		if (area != null) { 
			return area.get_lon_offset(  lat,  lon );
		} else {
			return -1;
		}
	}
	
	public float get_storm_level( float lat, float lon ) {
                if (useModernRadar()) return modernStormLevel(lat, lon, false);
                if (lastRadarUpdate > 0L && !feedActive(last_update))
                        return RadarWeatherGrid.UNKNOWN;
		float level = -2.0f; // area not found value
		WeatherArea area = findWeatherArea( lat, lon );
		if (area != null) level = area.get_storm_level(lat, lon);
		return level;
	}
	
	public float get_interpolated_storm_level( float lat, float lon ) {
                if (useModernRadar()) return modernStormLevel(lat, lon, true);
                if (lastRadarUpdate > 0L && !feedActive(last_update))
                        return RadarWeatherGrid.UNKNOWN;
		WeatherArea area = findWeatherArea( lat, lon );
		return (area != null) ? area.get_interpolated_storm_level(lat, lon) : -2.0f;
	}
}
