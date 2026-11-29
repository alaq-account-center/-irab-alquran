package com.alaq.irab;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;

public class MainActivity extends Activity {

    int green = Color.rgb(20, 83, 61);
    int dark = Color.rgb(25, 35, 30);
    int cream = Color.rgb(247, 246, 238);

    LinearLayout main;
    EditText surahInput, ayahInput, textInput;
    TextView result;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        ScrollView scroll = new ScrollView(this);
        scroll.setBackgroundColor(cream);

        main = new LinearLayout(this);
        main.setOrientation(LinearLayout.VERTICAL);
        main.setPadding(22, 30, 22, 30);
        main.setGravity(Gravity.CENTER_HORIZONTAL);
        main.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        scroll.addView(main);
        setContentView(scroll);

        TextView title = new TextView(this);
        title.setText("إعراب القرآن");
        title.setTextSize(30);
        title.setTextColor(green);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 15, 0, 10);
        main.addView(title);

        TextView subtitle = new TextView(this);
        subtitle.setText("القرآن الكريم وإعراب الكرباسي");
        subtitle.setTextSize(17);
        subtitle.setTextColor(dark);
        subtitle.setGravity(Gravity.CENTER);
        subtitle.setPadding(0, 0, 0, 25);
        main.addView(subtitle);

        addHeading("البحث عن آية");

        surahInput = addInput("اسم السورة");
        ayahInput = addInput("رقم الآية");

        addButton("بحث عن إعراب الآية", v ->
            showMessage("سيتم ربط البحث بكتب الكرباسي في المرحلة القادمة.")
        );

        addHeading("البحث النصي");

        textInput = addInput("اكتب كلمة أو جملة للبحث");

        addButton("بحث في الأجزاء", v ->
            showMessage("سيتم تجهيز فهرس البحث النصي للأجزاء السبعة.")
        );

        addHeading("نتائج البحث");

        result = new TextView(this);
        result.setText("نتائج الإعراب ستظهر هنا");
        result.setTextSize(17);
        result.setTextColor(dark);
        result.setGravity(Gravity.CENTER);
        result.setPadding(15, 25, 15, 25);
        result.setBackgroundColor(Color.WHITE);
        main.addView(result, fullWidth());

        TextView footer = new TextView(this);
        footer.setText("يعمل دون إنترنت • الإصدار الأول");
        footer.setTextColor(Color.GRAY);
        footer.setTextSize(13);
        footer.setGravity(Gravity.CENTER);
        footer.setPadding(0, 30, 0, 10);
        main.addView(footer);
    }

    LinearLayout.LayoutParams fullWidth() {
        return new LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        );
    }

    void addHeading(String text) {
        TextView heading = new TextView(this);
        heading.setText(text);
        heading.setTextSize(20);
        heading.setTextColor(green);
        heading.setGravity(Gravity.RIGHT);
        heading.setPadding(0, 25, 0, 12);
        main.addView(heading);
    }

    EditText addInput(String hint) {
        EditText input = new EditText(this);
        input.setHint(hint);
        input.setTextSize(16);
        input.setSingleLine(true);
        input.setPadding(15, 12, 15, 12);
        input.setBackgroundColor(Color.WHITE);
        input.setGravity(Gravity.RIGHT | Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams params = fullWidth();
        params.bottomMargin = 12;
        main.addView(input, params);
        return input;
    }

    void addButton(String text, View.OnClickListener listener) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(Color.WHITE);
        button.setTextSize(16);
        button.setBackgroundTintList(
            android.content.res.ColorStateList.valueOf(green)
        );
        button.setOnClickListener(listener);
        LinearLayout.LayoutParams params = fullWidth();
        params.bottomMargin = 12;
        main.addView(button, params);
    }

    void showMessage(String message) {
        result.setText(message);
    }
}
