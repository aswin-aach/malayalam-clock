package in.aswin.malayalamclock;

import java.time.LocalDate;
import java.time.ZonedDateTime;
import io.github.anjalymsajeev.kollavarsham.core.KollavarshamCalendar;
import io.github.anjalymsajeev.kollavarsham.core.MalayalamDate;
import io.github.anjalymsajeev.kollavarsham.locale.NamesKt;
import io.github.anjalymsajeev.kollavarsham.locale.CalendarLocale;
import io.github.anjalymsajeev.kollavarsham.locale.Transliteration;

public final class CalendarText {
    private static final String[] WEEK = {"തിങ്കൾ", "ചൊവ്വ", "ബുധൻ", "വ്യാഴം", "വെള്ളി", "ശനി", "ഞായർ"};
    private static final String[] MONTH = {"ജനുവരി", "ഫെബ്രുവരി", "മാർച്ച്", "ഏപ്രിൽ", "മേയ്", "ജൂൺ", "ജൂലൈ", "ഓഗസ്റ്റ്", "സെപ്റ്റംബർ", "ഒക്ടോബർ", "നവംബർ", "ഡിസംബർ"};
    private static final KollavarshamCalendar CALENDAR = KollavarshamCalendar.Companion.create();

    private CalendarText() {}
    public static String gregorian(LocalDate date) {
        return WEEK[date.getDayOfWeek().getValue()-1]+", "+date.getDayOfMonth()+" "+MONTH[date.getMonthValue()-1];
    }
    public static MalayalamDate convert(LocalDate date) {
        return CALENDAR.fromGregorian(date);
    }
    public static String kollam(LocalDate date) {
        MalayalamDate m = convert(date);
        return m.getYear()+" "+NamesKt.displayName(m.getMonth(), CalendarLocale.MALAYALAM, Transliteration.COMMON)+" "+m.getDay();
    }
    public static long nextMidnightMillis(ZonedDateTime now) {
        return now.toLocalDate().plusDays(1).atStartOfDay(now.getZone()).toInstant().toEpochMilli();
    }
}
