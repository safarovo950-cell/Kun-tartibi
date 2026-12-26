package uz.kun.tartibi;

import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.net.Uri;
import android.os.*;
import android.provider.AlarmClock;
import android.provider.Settings;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private LinearLayout box;
    private TextView phone, history;
    private Button wake, sleep;
    private CheckBox eng, it, school;
    private SharedPreferences data;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        data = getSharedPreferences("kun", MODE_PRIVATE);
        box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(40, 60, 40, 40);
        box.setBackgroundColor(0xFFEEF2FB);

        label("Kun tartibim", 30);
        phone = label("", 20);
        wake = button("", () -> save(day(0) + "w", time()));
        sleep = button("", () -> save(sleepDay() + "s", time()));
        eng = check("Ingliz tili uy vazifasi", "e");
        it = check("IT uy vazifasi", "i");
        school = check("Maktab uy vazifasi", "h");
        button("Budilnik qo‘yish", () ->
            new TimePickerDialog(this, (p, h, m) -> open(
                new Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_HOUR, h)
                    .putExtra(AlarmClock.EXTRA_MINUTES, m)), 6, 0, true).show());
        button("Toq kunlar 8:00", () -> weekly(8,
            Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.FRIDAY));
        button("Juft kunlar 7:00", () -> weekly(7,
            Calendar.TUESDAY, Calendar.THURSDAY, Calendar.SATURDAY));
        button("eMaktab", () -> open(new Intent(Intent.ACTION_VIEW,
            Uri.parse("https://login.emaktab.uz"))));
        button("Ruxsat berish", () ->
            open(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));
        label("Oxirgi 7 kun", 20);
        history = label("", 15);

        ScrollView scroll = new ScrollView(this);
        scroll.addView(box);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private void weekly(int hour, Integer... days) {
        open(new Intent(AlarmClock.ACTION_SET_ALARM)
            .putExtra(AlarmClock.EXTRA_HOUR, hour)
            .putExtra(AlarmClock.EXTRA_MINUTES, 0)
            .putIntegerArrayListExtra(AlarmClock.EXTRA_DAYS,
                new ArrayList<>(Arrays.asList(days))));
    }

    private void open(Intent i) {
        try {
            startActivity(i);
        } catch (Exception e) {
            Toast.makeText(this, "Ochib bo‘lmadi", Toast.LENGTH_LONG).show();
        }
    }

    private TextView label(String s, int size) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(0xFF1B2350);
        t.setPadding(0, 12, 0, 12);
        box.addView(t);
        return t;
    }

    private Button button(String s, Runnable action) {
        Button x = new Button(this);
        x.setText(s);
        x.setAllCaps(false);
        x.setOnClickListener(v -> action.run());
        box.addView(x);
        return x;
    }

    private CheckBox check(String s, String key) {
        CheckBox c = new CheckBox(this);
        c.setText(s);
        c.setTextSize(18);
        c.setTextColor(0xFF1B2350);
        c.setOnClickListener(v -> save(day(0) + key, c.isChecked() ? "✅" : "❌"));
        box.addView(c);
        return c;
    }

    private String day(int ago) {
        Calendar c = Calendar.getInstance();
        c.add(Calendar.DATE, -ago);
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(c.getTime());
    }

    private String sleepDay() {
        return day(Calendar.getInstance().get(Calendar.HOUR_OF_DAY) < 5 ? 1 : 0);
    }

    private String time() {
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
    }

    private String get(String key, String empty) {
        return data.getString(key, empty);
    }

    private void save(String key, String value) {
        data.edit().putString(key, value).apply();
        refresh();
    }

    private void refresh() {
        String today = day(0);
        wake.setText("Uyg‘ondim: " + get(today + "w", "bosing"));
        sleep.setText("Uxlayapman: " + get(sleepDay() + "s", "bosing"));
        eng.setChecked(get(today + "e", "").equals("✅"));
        it.setChecked(get(today + "i", "").equals("✅"));
        school.setChecked(get(today + "h", "").equals("✅"));
        long min = usage() / 60000;
        phone.setText("Bugun telefonda: " + min / 60 + " soat " + min % 60 + " daqiqa");
        String s = "";
        for (int n = 0; n < 7; n++) {
            String d = day(n);
            s += d + "\nTurdim " + get(d + "w", "?") + ", uxladim " + get(d + "s", "?")
                + "\nIngliz " + get(d + "e", "❌") + ", IT " + get(d + "i", "❌")
                + ", maktab " + get(d + "h", "❌") + "\n\n";
        }
        history.setText(s);
    }

    private long usage() {
        Calendar c = Calendar.getInstance();
        c.set(Calendar.HOUR_OF_DAY, 0);
        c.set(Calendar.MINUTE, 0);
        c.set(Calendar.SECOND, 0);
        long now = System.currentTimeMillis();
        UsageStatsManager u = (UsageStatsManager) getSystemService(USAGE_STATS_SERVICE);
        UsageEvents events = u.queryEvents(c.getTimeInMillis(), now);
        UsageEvents.Event e = new UsageEvents.Event();
        Map<String, Long> running = new HashMap<>();
        long total = 0;
        while (events != null && events.hasNextEvent()) {
            events.getNextEvent(e);
            String key = e.getPackageName() + e.getClassName();
            if (e.getEventType() == 1) {
                running.put(key, e.getTimeStamp());
            } else if (e.getEventType() == 2) {
                Long start = running.remove(key);
                if (start != null) total += e.getTimeStamp() - start;
            }
        }
        for (long start : running.values()) total += now - start;
        return total;
    }
}
