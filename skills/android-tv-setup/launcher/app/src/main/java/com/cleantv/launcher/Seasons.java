package com.cleantv.launcher;

import java.util.Arrays;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

/** Which seasonal background applies on a date. Plain Java, so it can be tested off the TV. */
final class Seasons {

    static final String SUMMER = "summer", AUTUMN = "autumn", WINTER = "winter", SPRING = "spring",
            CHRISTMAS = "christmas";

    /** Time zones south of the equator that are not covered by the prefixes below. */
    private static final Set<String> SOUTH_ZONES = new HashSet<>(Arrays.asList(
            "Pacific/Auckland", "Pacific/Chatham", "Pacific/Fiji", "Pacific/Tongatapu", "Pacific/Apia",
            "Pacific/Noumea", "Pacific/Efate", "Pacific/Norfolk", "Pacific/Tahiti", "Pacific/Port_Moresby",
            "America/Santiago", "America/Sao_Paulo", "America/Montevideo", "America/Asuncion",
            "America/La_Paz", "America/Lima", "America/Punta_Arenas", "America/Campo_Grande",
            "America/Cuiaba", "America/Bahia", "America/Recife", "America/Fortaleza", "America/Maceio",
            "America/Belem", "America/Araguaina", "America/Porto_Velho", "America/Rio_Branco",
            "Africa/Johannesburg", "Africa/Maputo", "Africa/Harare", "Africa/Windhoek", "Africa/Lusaka",
            "Africa/Gaborone", "Africa/Maseru", "Africa/Mbabane", "Africa/Blantyre", "Africa/Lubumbashi",
            "Africa/Luanda", "Africa/Dar_es_Salaam", "Africa/Kigali", "Africa/Bujumbura",
            "Indian/Mauritius", "Indian/Reunion", "Indian/Antananarivo", "Indian/Mayotte", "Indian/Comoro",
            "Asia/Jakarta", "Asia/Makassar", "Asia/Jayapura", "Asia/Dili", "Atlantic/St_Helena",
            "Atlantic/Stanley", "Atlantic/South_Georgia"));

    private Seasons() {
    }

    /** True when a time zone id lies in the southern hemisphere. */
    static boolean isSouthern(String zoneId) {
        if (zoneId == null) return false;
        return zoneId.startsWith("Australia/") || zoneId.startsWith("Antarctica/")
                || zoneId.startsWith("America/Argentina/") || zoneId.equals("Antarctica")
                || zoneId.equals("NZ") || zoneId.startsWith("Brazil/") || zoneId.startsWith("Chile/")
                || SOUTH_ZONES.contains(zoneId);
    }

    /**
     * The background key for a date: "christmas" from 1 to 26 December when enabled, otherwise the
     * meteorological season (whole months: Dec-Feb, Mar-May, Jun-Aug, Sep-Nov).
     *
     * @param hemisphere "north", "south" or "auto" (decided from {@code zoneId})
     */
    static String key(Calendar date, String hemisphere, String zoneId, boolean christmas) {
        int month = date.get(Calendar.MONTH), day = date.get(Calendar.DAY_OF_MONTH);
        if (christmas && month == Calendar.DECEMBER && day <= 26) return CHRISTMAS;
        return season(date, hemisphere, zoneId);
    }

    static String season(Calendar date, String hemisphere, String zoneId) {
        boolean south = "south".equals(hemisphere) || (!"north".equals(hemisphere) && isSouthern(zoneId));
        String north;
        switch (date.get(Calendar.MONTH)) {
            case Calendar.DECEMBER: case Calendar.JANUARY: case Calendar.FEBRUARY: north = WINTER; break;
            case Calendar.MARCH: case Calendar.APRIL: case Calendar.MAY: north = SPRING; break;
            case Calendar.JUNE: case Calendar.JULY: case Calendar.AUGUST: north = SUMMER; break;
            default: north = AUTUMN;
        }
        if (!south) return north;
        switch (north) {
            case WINTER: return SUMMER;
            case SUMMER: return WINTER;
            case SPRING: return AUTUMN;
            default: return SPRING;
        }
    }
}
