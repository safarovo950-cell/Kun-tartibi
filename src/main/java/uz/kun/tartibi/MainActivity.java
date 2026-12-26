package uz.kun.tartibi;

import android.app.*;
import android.app.usage.*;
import android.content.Intent;
import android.os.*;
import android.provider.AlarmClock;
import android.provider.Settings;
import android.widget.*;
import java.util.*;

public class MainActivity extends Activity {
    private TextView text;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 40, 40, 40);
        text = new TextView(this);
        text.setTextSize(22);
        box.addView(text);

        Button allow = new Button(this);
        allow.setText("Ruxsat berish");
        allow.setOnClickListener(v ->
            startActivity(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        box.addView(allow);

        Button alarm = new Button(this);
        alarm.setText("Budilnik qo'yish");
        alarm.setOnClickListener(v -> new TimePickerDialog(this, (p, h, m) -> {
            Intent i = new Intent(AlarmClock.ACTION_SET_ALARM)
                .putExtra(AlarmClock.EXTRA_HOUR, h)
                .putExtra(AlarmClock.EXTRA_MINUTES, m)
                .putExtra(AlarmClock.EXTRA_MESSAGE, "Turish vaqti");
            try {
                startActivity(i);
            } catch (Exception e) {
                Toast.makeText(this, "Soat ilovasi ochilmadi", Toast.LENGTH_LONG).show();
            }
        }, 6, 0, true).show());
        box.addView(alarm);
        setContentView(box);
    }

    @Override
    protected void onResume() {
        super.onResume();
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        long now = System.currentTimeMillis();
        UsageStatsManager u = (UsageStatsManager) getSystemService(USAGE_STATS_SERVICE);
        UsageEvents events = u.queryEvents(c.getTimeInMillis(), now);
        UsageEvents.Event e = new UsageEvents.Event();
        Map<String, Long> open = new HashMap<>();
        long total = 0;
        while (events != null && events.hasNextEvent()) {
            events.getNextEvent(e);
            String key = e.getPackageName() + e.getClassName();
            if (e.getEventType() == 1) {
                open.put(key, e.getTimeStamp());
            } else if (e.getEventType() == 2) {
                Long start = open.remove(key);
                if (start != null) total += e.getTimeStamp() - start;
            }
        }
        for (long start : open.values()) total += now - start;
        long min = total / 60000;
        text.setText("Bugun telefonda: " + min / 60 + " soat " + min % 60
            + " daqiqa\n\n0 chiqsa, ruxsat bering.");
    }
}
