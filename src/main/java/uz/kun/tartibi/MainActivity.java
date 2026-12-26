package uz.kun.tartibi;

import android.app.*;
import android.app.usage.*;
import android.content.*;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.AlarmClock;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import java.text.SimpleDateFormat;
import java.util.*;

public class MainActivity extends Activity {
    private static final int BG = 0xFF0F1226, CARD = 0xFF1C2142, WHITE = 0xFFFFFFFF,
        GREY = 0xFFA4ACD4, BLUE = 0xFF5B6CFF, GREEN = 0xFF16A875,
        ORANGE = 0xFFE8833A, PURPLE = 0xFF8B5CF6;
    private TextView phone;
    private Button wake, sleep;
    private CheckBox eng, it, school;
    private LinearLayout history;
    private SharedPreferences data;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        data = getSharedPreferences("kun", MODE_PRIVATE);
        getWindow().setStatusBarColor(BG);
        LinearLayout box = column();
        box.setPadding(px(16), px(20), px(16), px(24));

        text(box, "Kun tartibim", 28, WHITE);
        text(box, new SimpleDateFormat("dd.MM.yyyy", Locale.US).format(new Date()), 14, GREY);

        LinearLayout top = card(box, BLUE);
        text(top, "📱 Bugun telefonda", 15, WHITE);
        phone = text(top, "", 34, WHITE);

        LinearLayout row = new LinearLayout(this);
        box.addView(row);
        wake = button(row, "", ORANGE, () -> save(day(0) + "w", time()));
        sleep = button(row, "", PURPLE, () -> save(sleepDay() + "s", time()));

        LinearLayout tasks = card(box, CARD);
        text(tasks, "📚 Uy vazifalari", 18, WHITE);
        eng = check(tasks, "Ingliz tili", "e");
        it = check(tasks, "IT", "i");
        school = check(tasks, "Maktab", "h");

        LinearLayout alarms = card(box, CARD);
        text(alarms, "⏰ Budilnik", 18, WHITE);
        button(alarms, "Toq kunlar 8:00", GREEN, () -> weekly(8,
            Calendar.MONDAY, Calendar.WEDNESDAY, Calendar.FRIDAY));
        button(alarms, "Juft kunlar 7:00", GREEN, () -> weekly(7,
            Calendar.TUESDAY, Calendar.THURSDAY, Calendar.SATURDAY));
        button(alarms, "Boshqa vaqt", BG, () ->
            new TimePickerDialog(this, (p, h, m) -> open(
                new Intent(AlarmClock.ACTION_SET_ALARM)
                    .putExtra(AlarmClock.EXTRA_HOUR, h)
                    .putExtra(AlarmClock.EXTRA_MINUTES, m)), 6, 0, true).show());

        button(box, "🎓 eMaktab", BLUE, () -> open(new Intent(Intent.ACTION_VIEW,
            Uri.parse("https://login.emaktab.uz"))));
        button(box, "Ruxsat berish", CARD, () ->
            open(new Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)));

        text(box, "Oxirgi 7 kun", 20, WHITE);
        history = column();
        box.addView(history);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(BG);
        scroll.addView(box);
        setContentView(scroll);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refresh();
    }

    private int px(int dp) {
        return (int) (dp * getResources().getDisplayMetrics().density);
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(px(18));
        return d;
    }

    private LinearLayout card(LinearLayout parent, int color) {
        LinearLayout c = column();
        c.setBackground(shape(color));
        c.setPadding(px(16), px(12), px(16), px(12));
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.setMargins(0, px(12), 0, 0);
        parent.addView(c, p);
        return c;
    }

    private TextView text(LinearLayout parent, String s, int size, int color) {
        TextView t = new TextView(this);
        t.setText(s);
        t.setTextSize(size);
        t.setTextColor(color);
        t.setPadding(0, px(4), 0, px(4));
        if (size >= 18) t.setTypeface(Typeface.DEFAULT_BOLD);
        parent.addView(t);
        return t;
    }

    private Button button(LinearLayout parent, String s, int color, Runnable action) {
        Button x = new Button(this);
        x.setText(s);
        x.setAllCaps(false);
        x.setTextSize(16);
        x.setTextColor(WHITE);
        x.setBackground(shape(color));
        x.setStateListAnimator(null);
        x.setPadding(px(8), px(14), px(8), px(14));
        x.setOnClickListener(v -> action.run());
        boolean side = parent.getOrientation() == LinearLayout.HORIZONTAL;
        LinearLayout.LayoutParams p =
            new LinearLayout.LayoutParams(side ? 0 : -1, -2, side ? 1 : 0);
        p.setMargins(side ? px(4) : 0, px(10), side ? px(4) : 0, 0);
        parent.addView(x, p);
        return x;
    }

    private CheckBox check(LinearLayout parent, String s, String key) {
        CheckBox c = new CheckBox(this);
        c.setText(s);
        c.setTextSize(17);
        c.setTextColor(WHITE);
        c.setButtonTintList(ColorStateList.valueOf(GREEN));
        c.setPadding(px(8), px(10), 0, px(10));
        c.setOnClickListener(v -> save(day(0) + key, c.isChecked() ? "✅" : "❌"));
        parent.addView(c);
        return c;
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
        wake.setText("☀️ Turdim\n" + get(today + "w", "bosing"));
        sleep.setText("🌙 Uxladim\n" + get(sleepDay() + "s", "bosing"));
        eng.setChecked(get(today + "e", "").equals("✅"));
        it.setChecked(get(today + "i", "").equals("✅"));
        school.setChecked(get(today + "h", "").equals("✅"));
        long min = usage() / 60000;
        phone.setText(min / 60 + " soat " + min % 60 + " daq");
        history.removeAllViews();
        for (int n = 0; n < 7; n++) {
            String d = day(n);
            LinearLayout c = card(history, CARD);
            text(c, d, 15, GREY);
            text(c, "☀️ " + get(d + "w", "?") + "    🌙 " + get(d + "s", "?"), 16, WHITE);
            text(c, "Ingliz " + get(d + "e", "❌") + "  IT " + get(d + "i", "❌")
                + "  Maktab " + get(d + "h", "❌"), 15, WHITE);
        }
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
