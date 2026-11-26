package com.tapstamp;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Feed history screen: every saved feed, newest first, plus a manual "log a feed" button. */
public class MainActivity extends Activity {

    private static final int CREAM = 0xFFFFF8F1;
    private static final int INK = 0xFF2F3E5C;
    private static final int BLUE = 0xFFCFE8F7;
    private static final int PEACH = 0xFFF7B7A3;

    private ArrayAdapter<String> adapter;
    private final List<String> rows = new ArrayList<>();
    private TextView count;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        float d = getResources().getDisplayMetrics().density;
        int pad = (int) (18 * d);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(pad, (int) (36 * d), pad, pad);
        root.setBackgroundColor(CREAM);

        TextView title = new TextView(this);
        title.setText("Feed Log");
        title.setTextSize(26);
        title.setTextColor(INK);
        title.setTypeface(null, android.graphics.Typeface.BOLD);
        root.addView(title);

        TextView hint = new TextView(this);
        hint.setText("Add the widget: long-press your home screen, choose Widgets, then Feed Log.");
        hint.setTextSize(13);
        hint.setTextColor(0xFF6B7A99);
        hint.setPadding(0, (int) (4 * d), 0, (int) (14 * d));
        root.addView(hint);

        Button stamp = pill("Log a feed now", PEACH, d);
        stamp.setOnClickListener(v -> {
            Store.add(this, System.currentTimeMillis());
            StampWidget.refreshAll(this);
            reload();
        });
        root.addView(stamp, rowParams(d, 0));

        LinearLayout bar = new LinearLayout(this);
        bar.setOrientation(LinearLayout.HORIZONTAL);

        Button copy = pill("Copy all", BLUE, d);
        copy.setOnClickListener(v -> copyAll());
        LinearLayout.LayoutParams half = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        half.setMargins(0, 0, (int) (4 * d), 0);
        bar.addView(copy, half);

        Button clear = pill("Clear", BLUE, d);
        clear.setOnClickListener(v -> {
            Store.clear(this);
            StampWidget.refreshAll(this);
            reload();
        });
        LinearLayout.LayoutParams half2 = new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        half2.setMargins((int) (4 * d), 0, 0, 0);
        bar.addView(clear, half2);
        root.addView(bar, rowParams(d, 0));

        count = new TextView(this);
        count.setTextSize(14);
        count.setTextColor(INK);
        count.setPadding(0, (int) (14 * d), 0, (int) (6 * d));
        root.addView(count);

        ListView list = new ListView(this);
        list.setDivider(new android.graphics.drawable.ColorDrawable(0xFFF0E4D8));
        list.setDividerHeight((int) d);
        adapter = new ArrayAdapter<String>(this, android.R.layout.simple_list_item_1, rows) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                TextView tv = (TextView) super.getView(position, convertView, parent);
                tv.setTextColor(INK);
                tv.setTextSize(16);
                return tv;
            }
        };
        list.setAdapter(adapter);
        root.addView(list, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        setContentView(root);
    }

    private Button pill(String text, int color, float d) {
        Button btn = new Button(this);
        btn.setText(text);
        btn.setAllCaps(false);
        btn.setTextSize(15);
        btn.setTextColor(INK);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(color);
        bg.setCornerRadius(24 * d);
        btn.setBackground(bg);
        return btn;
    }

    private LinearLayout.LayoutParams rowParams(float d, int top) {
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, top, 0, (int) (8 * d));
        return lp;
    }

    @Override
    protected void onResume() {
        super.onResume();
        reload();
    }

    private void reload() {
        List<Long> taps = Store.all(this);
        rows.clear();
        int n = taps.size();
        for (int i = n - 1; i >= 0; i--) {
            rows.add(Store.full(taps.get(i)));
        }
        adapter.notifyDataSetChanged();
        int today = Store.todayCount(taps);
        count.setText(n == 0 ? "No feeds logged yet"
                : n + (n == 1 ? " feed logged" : " feeds logged") + "  ·  " + today + " today");
    }

    private void copyAll() {
        List<Long> taps = Store.all(this);
        List<String> lines = new ArrayList<>();
        for (Long t : taps) lines.add(Store.full(t));
        Collections.reverse(lines);
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        cm.setPrimaryClip(ClipData.newPlainText("Feed Log", String.join("\n", lines)));
        Toast.makeText(this, "Copied " + lines.size() + " feeds", Toast.LENGTH_SHORT).show();
    }
}
