package in.aswin.malayalamclock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.provider.AlarmClock;
import android.util.Log;
import android.widget.RemoteViews;
import java.time.ZonedDateTime;

public final class ClockWidget extends AppWidgetProvider {
    private static final String MIDNIGHT = "in.aswin.malayalamclock.MIDNIGHT";

    @Override public void onUpdate(Context c, AppWidgetManager m, int[] ids) { refresh(c); }
    @Override public void onAppWidgetOptionsChanged(Context c, AppWidgetManager m, int id, Bundle options) { refresh(c); }
    @Override public void onEnabled(Context c) { refresh(c); }
    @Override public void onDisabled(Context c) {
        AlarmManager alarms = c.getSystemService(AlarmManager.class);
        alarms.cancel(alarmIntent(c));
    }
    @Override public void onReceive(Context c, Intent intent) {
        String action = intent.getAction();
        if (MIDNIGHT.equals(action) || Intent.ACTION_DATE_CHANGED.equals(action)
                || Intent.ACTION_TIME_CHANGED.equals(action) || Intent.ACTION_TIMEZONE_CHANGED.equals(action)
                || Intent.ACTION_BOOT_COMPLETED.equals(action) || Intent.ACTION_MY_PACKAGE_REPLACED.equals(action)) {
            refresh(c);
        } else {
            super.onReceive(c, intent);
        }
    }

    private static PendingIntent alarmIntent(Context c) {
        return PendingIntent.getBroadcast(c, 1, new Intent(c, ClockWidget.class).setAction(MIDNIGHT),
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    private static PendingIntent showAlarmsIntent(Context c) {
        Intent intent = new Intent(AlarmClock.ACTION_SHOW_ALARMS)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        // Avoid launching an unsupported activity. The manifest query makes
        // compatible alarm apps visible without exposing the full app list.
        if (intent.resolveActivity(c.getPackageManager()) == null) {
            return null;
        }
        // Let Android select the default alarm app (or offer a chooser).
        return PendingIntent.getActivity(c, 2, intent,
                PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
    }

    static void refresh(Context c) {
        AppWidgetManager manager = AppWidgetManager.getInstance(c);
        int[] ids = manager.getAppWidgetIds(new ComponentName(c, ClockWidget.class));
        if (ids.length == 0) return;
        // Both date lines use the same snapshot in the phone's local time zone.
        ZonedDateTime now = ZonedDateTime.now();
        RemoteViews views = new RemoteViews(c.getPackageName(), R.layout.widget_clock);
        views.setTextViewText(R.id.gregorian, CalendarText.gregorian(now.toLocalDate()));
        try {
            views.setTextViewText(R.id.kollam, CalendarText.kollam(now.toLocalDate()));
        } catch (RuntimeException e) {
            Log.w("MalayalamClock", "Date conversion failed", e);
            views.setTextViewText(R.id.kollam, "മലയാള തീയതി ലഭ്യമല്ല");
        }
        // Attach to the root, including the space around the three clock rows.
        // A null PendingIntent also clears a previously configured click action.
        views.setOnClickPendingIntent(android.R.id.background, showAlarmsIntent(c));
        manager.updateAppWidget(ids, views);
        // No exact-alarm permission or long-running service. The system may defer this alarm.
        c.getSystemService(AlarmManager.class).setAndAllowWhileIdle(
                AlarmManager.RTC, CalendarText.nextMidnightMillis(now), alarmIntent(c));
    }
}
