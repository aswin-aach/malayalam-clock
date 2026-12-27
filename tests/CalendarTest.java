import in.aswin.malayalamclock.CalendarText;
import java.time.*;
import io.github.anjalymsajeev.kollavarsham.core.*;
public class CalendarTest {
    public static void main(String[] args) {
        String[][] rows = {
            {"2026-04-14","1201-09-01"}, {"2026-08-17","1202-01-01"}, {"2026-09-17","1202-02-01"},
            {"2026-10-18","1202-03-01"}, {"2026-11-17","1202-04-01"}, {"2026-12-16","1202-05-01"},
            {"2026-12-27","1202-05-12"}, {"2027-01-15","1202-06-01"}, {"2027-02-13","1202-07-01"},
            {"2027-03-15","1202-08-01"}, {"2027-04-15","1202-09-01"}, {"2027-05-15","1202-10-01"},
            {"2027-06-16","1202-11-01"}, {"2027-07-17","1202-12-01"}, {"2027-08-18","1203-01-01"},
            {"2027-08-28","1203-01-11"}, {"2027-09-13","1203-01-27"}, {"2027-12-25","1203-05-09"}
        };
        int pass=0;
        long start=System.nanoTime();
        for(String[] row:rows) {
            String result=CalendarText.convert(LocalDate.parse(row[0])).toString();
            check(row[1].equals(result), row[0]+" expected "+row[1]+" got "+result);
            System.out.println("PASS "+row[0]+" = "+result); pass++;
        }
        System.out.printf("External date checks: %d/%d (first batch %.1f ms)%n", pass,rows.length,(System.nanoTime()-start)/1e6);
        var c=KollavarshamCalendar.Companion.create();
        LocalDate date=LocalDate.of(2026,1,1), end=LocalDate.of(2028,1,1);
        int days=0;
        MalayalamDate prev=null;
        while(date.isBefore(end)) {
            var m=CalendarText.convert(date);
            check(c.toGregorian(m).equals(date), "round-trip "+date);
            if(prev!=null) check(c.plusDays(prev,1).equals(m),"adjacency "+date);
            check(!CalendarText.kollam(date).isBlank(),"empty result");
            prev=m; date=date.plusDays(1); days++;
        }
        System.out.println("PASS "+days+" consecutive days: round trips, adjacency, formatting (internal consistency)");
        check(CalendarText.gregorian(LocalDate.of(2026,12,27)).equals("ഞായർ, 27 ഡിസംബർ"),"Gregorian label");
        check(CalendarText.kollam(LocalDate.of(2026,12,27)).equals("1202 ധനു 12"),"Kollam label");
        ZoneId zone=ZoneId.of("Asia/Kolkata");
        ZonedDateTime before=ZonedDateTime.of(2026,12,31,23,59,59,0,zone);
        ZonedDateTime after=before.plusSeconds(1);
        check(CalendarText.nextMidnightMillis(before)==after.toInstant().toEpochMilli(),"midnight schedule");
        check(CalendarText.gregorian(after.toLocalDate()).equals("വെള്ളി, 1 ജനുവരി"),"Gregorian year rollover");
        check(CalendarText.kollam(after.toLocalDate()).equals("1202 ധനു 17"),"Malayalam day rollover");
        ZonedDateTime dst=ZonedDateTime.of(2027,3,14,1,0,0,0,ZoneId.of("America/New_York"));
        check(CalendarText.nextMidnightMillis(dst)==dst.toLocalDate().plusDays(1).atStartOfDay(dst.getZone()).toInstant().toEpochMilli(),"DST midnight schedule");
        System.out.println("PASS Malayalam labels, midnight, year rollover, DST scheduling");
    }
    static void check(boolean condition,String message) {
        if(!condition) throw new AssertionError(message);
    }
}
