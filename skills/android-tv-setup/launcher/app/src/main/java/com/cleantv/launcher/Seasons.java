package com.cleantv.launcher;

import java.util.Arrays;
import java.util.Calendar;
import java.util.HashSet;
import java.util.Set;

/** Which seasonal background applies on a date. Plain Java, so it can be tested off the TV. */
final class Seasons {

    static final String SUMMER = "summer", AUTUMN = "autumn", WINTER = "winter", SPRING = "spring",
            CHRISTMAS = "christmas", HALLOWEEN = "halloween", EASTER = "easter";
    /** Themes that are not tied to a date; they mix in outside the holidays. */
    static final String SPACE = "space", FANTASY = "fantasy", CINEMA = "cinema";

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
     * The background key for a date. Holidays first, when enabled:
     *   christmas  1 to 26 December
     *   halloween  25 to 31 October
     *   easter     Palm Sunday to Easter Monday (Western Easter, worked out for each year)
     * otherwise the meteorological season (whole months: Dec-Feb, Mar-May, Jun-Aug, Sep-Nov).
     *
     * @param hemisphere "north", "south" or "auto" (decided from {@code zoneId})
     */
    static String key(Calendar date, String hemisphere, String zoneId,
                      boolean christmas, boolean halloween, boolean easter) {
        int month = date.get(Calendar.MONTH), day = date.get(Calendar.DAY_OF_MONTH);
        if (christmas && month == Calendar.DECEMBER && day <= 26) return CHRISTMAS;
        if (halloween && month == Calendar.OCTOBER && day >= 25) return HALLOWEEN;
        if (easter && isEasterWeek(date)) return EASTER;
        return season(date, hemisphere, zoneId);
    }

    /** Palm Sunday (Easter - 7 days) to Easter Monday (Easter + 1 day), inclusive. */
    static boolean isEasterWeek(Calendar date) {
        int year = date.get(Calendar.YEAR);
        Calendar easter = (Calendar) date.clone();
        easter.clear();
        easter.set(year, easterMonth(year), easterDay(year));
        int dayOfYear = date.get(Calendar.DAY_OF_YEAR), e = easter.get(Calendar.DAY_OF_YEAR);
        return dayOfYear >= e - 7 && dayOfYear <= e + 1;
    }

    /** Western (Gregorian) Easter Sunday: the anonymous Gregorian algorithm. Month is Calendar-style (0-based). */
    static int easterMonth(int year) {
        return easter(year) / 32 - 1;
    }

    static int easterDay(int year) {
        return easter(year) % 32;
    }

    /** month * 32 + day, month 3 or 4 (March/April). */
    private static int easter(int y) {
        int a = y % 19, b = y / 100, c = y % 100, d = b / 4, e = b % 4;
        int f = (b + 8) / 25, g = (b - f + 1) / 3, h = (19 * a + b - d - g + 15) % 30;
        int i = c / 4, k = c % 4, l = (32 + 2 * e + 2 * i - h - k) % 7;
        int m = (a + 11 * h + 22 * l) / 451;
        int month = (h + l - 7 * m + 114) / 31, day = (h + l - 7 * m + 114) % 31 + 1;
        return month * 32 + day;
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
