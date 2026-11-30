package com.mostafa.gpacalc;

import android.app.Activity;
import android.graphics.Color;
import android.os.Bundle;
import android.text.InputType;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.util.Locale;

public class MainActivity extends Activity {
    final boolean ar = Locale.getDefault().getLanguage().equals("ar");
    final String[] names = {"A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D+", "D", "F"};
    final double[] pts = {4.0, 4.0, 3.7, 3.3, 3.0, 2.7, 2.3, 2.0, 1.7, 1.3, 1.0, 0.0};
    LinearLayout rows;
    TextView result;
    EditText prevGpa, prevCredits;

    String t(String en, String a) { return ar ? a : en; }
    int dp(int v) { return (int) (v * getResources().getDisplayMetrics().density + 0.5f); }

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setTitle(t("GPA Calculator", "حاسبة المعدل GPA"));
        ScrollView sv = new ScrollView(this);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(16), dp(16), dp(24));
        sv.addView(root);

        TextView h = new TextView(this);
        h.setText(t("Previous record (optional)", "معدلك السابق (اختياري)"));
        h.setTextSize(16);
        root.addView(h);
        LinearLayout prev = new LinearLayout(this);
        prevGpa = num(t("Previous GPA", "المعدل السابق"), true);
        prevCredits = num(t("Previous credits", "الساعات السابقة"), true);
        prev.addView(prevGpa, new LinearLayout.LayoutParams(0, -2, 1));
        prev.addView(prevCredits, new LinearLayout.LayoutParams(0, -2, 1));
        root.addView(prev);

        TextView h2 = new TextView(this);
        h2.setText(t("This semester", "الترم الحالي"));
        h2.setTextSize(16);
        h2.setPadding(0, dp(16), 0, 0);
        root.addView(h2);

        rows = new LinearLayout(this);
        rows.setOrientation(LinearLayout.VERTICAL);
        root.addView(rows);
        for (int i = 0; i < 5; i++) addRow();

        Button add = new Button(this);
        add.setText(t("+ Add course", "+ إضافة مادة"));
        add.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { addRow(); } });
        root.addView(add);

        Button calc = new Button(this);
        calc.setText(t("Calculate GPA", "احسب المعدل"));
        calc.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { calculate(); } });
        root.addView(calc);

        result = new TextView(this);
        result.setTextSize(20);
        result.setGravity(Gravity.CENTER);
        result.setPadding(0, dp(16), 0, 0);
        root.addView(result);
        setContentView(sv);
    }

    EditText num(String hint, boolean decimal) {
        EditText e = new EditText(this);
        e.setHint(hint);
        e.setInputType(InputType.TYPE_CLASS_NUMBER | (decimal ? InputType.TYPE_NUMBER_FLAG_DECIMAL : 0));
        return e;
    }

    void addRow() {
        final LinearLayout r = new LinearLayout(this);
        r.setGravity(Gravity.CENTER_VERTICAL);
        Spinner s = new Spinner(this);
        s.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_dropdown_item, names));
        s.setSelection(1);
        EditText c = num(t("Credits", "الساعات"), true);
        c.setText("3");
        Button x = new Button(this);
        x.setText("X");
        x.setOnClickListener(new View.OnClickListener() { public void onClick(View v) { rows.removeView(r); } });
        r.addView(s, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(c, new LinearLayout.LayoutParams(0, -2, 1));
        r.addView(x, new LinearLayout.LayoutParams(dp(56), -2));
        rows.addView(r);
    }

    double parse(EditText e) {
        try { return Double.parseDouble(e.getText().toString().trim()); } catch (Exception ex) { return 0; }
    }

    void calculate() {
        double points = 0, credits = 0;
        for (int i = 0; i < rows.getChildCount(); i++) {
            LinearLayout r = (LinearLayout) rows.getChildAt(i);
            Spinner s = (Spinner) r.getChildAt(0);
            double c = parse((EditText) r.getChildAt(1));
            if (c <= 0) continue;
            points += pts[s.getSelectedItemPosition()] * c;
            credits += c;
        }
        if (credits == 0) {
            result.setTextColor(Color.RED);
            result.setText(t("Enter credits for at least one course", "اكتب ساعات مادة واحدة على الأقل"));
            return;
        }
        double sem = points / credits;
        double pg = parse(prevGpa), pc = parse(prevCredits);
        double cum = (points + pg * pc) / (credits + pc);
        result.setTextColor(Color.parseColor("#1565C0"));
        String s = t("Semester GPA: ", "معدل الترم: ") + String.format(Locale.US, "%.2f", sem);
        if (pc > 0) s += "\n" + t("Cumulative GPA: ", "المعدل التراكمي: ") + String.format(Locale.US, "%.2f", cum);
        result.setText(s);
    }
}
