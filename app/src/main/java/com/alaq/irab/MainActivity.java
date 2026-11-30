package com.alaq.irab;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import android.content.res.ColorStateList;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Locale;

public class MainActivity extends Activity {

    int green = Color.rgb(20, 83, 61);
    int dark = Color.rgb(25, 35, 30);
    int cream = Color.rgb(247, 246, 238);

    LinearLayout main;
    EditText surahInput, ayahInput, textInput;
    TextView result;

    String[] books = {
        "irab-alquran-01.txt",
        "irab-alquran-02.txt",
        "irab-alquran-03.txt",
        "irab-alquran-04.txt",
        "irab-alquran-06.txt",
        "irab-alquran-07.txt",
        "irab-alquran-08.txt"
    };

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

        addButton("بحث عن إعراب الآية", v -> searchAyah());

        addHeading("البحث النصي");

        textInput = addInput("اكتب كلمة أو جملة للبحث");

        addButton("بحث في الكتب", v -> searchBooks());

        addHeading("نتائج البحث");

        result = new TextView(this);
        result.setText("اكتب كلمة ثم اضغط بحث في الكتب");
        result.setTextSize(16);
        result.setTextColor(dark);
        result.setGravity(Gravity.RIGHT);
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
        addButton("حول البرنامج", v -> showAbout());
    }

    void showAbout() {
        main.removeAllViews();

        TextView title = new TextView(this);
        title.setText("حول برنامج إعراب القرآن");
        title.setTextSize(24);
        title.setTextColor(green);
        title.setGravity(Gravity.CENTER);
        title.setPadding(10, 30, 10, 30);
        main.addView(title, fullWidth());

        TextView details = new TextView(this);
        details.setText(
            "فكرة إنشاء البرنامج\n" +
            "نصرالله غني العلاق\n\n" +
            "مطور البرنامج\n" +
            "عباس هاشم العلاق\n\n" +
            "للتواصل\n" +
            "للبرمجة وتطوير المواقع\n\n" +
            "الهاتف: 07712464103\n" +
            "إنستغرام: a0.1u"
        );
        details.setTextSize(18);
        details.setTextColor(dark);
        details.setGravity(Gravity.RIGHT);
        details.setPadding(20, 30, 20, 30);
        details.setBackgroundColor(Color.WHITE);
        main.addView(details, fullWidth());

        addButton("العودة إلى الصفحة الرئيسية", v -> recreate());
    }

void searchAyah() {
    String surah = normalize(surahInput.getText().toString());
    String numberText = ayahInput.getText().toString().trim();

    if (surah.isEmpty() || numberText.isEmpty()) {
        showMessage("اكتب اسم السورة ورقم الآية.");
        return;
    }

    numberText = numberText.replace('٠','0').replace('١','1')
        .replace('٢','2').replace('٣','3').replace('٤','4')
        .replace('٥','5').replace('٦','6').replace('٧','7')
        .replace('٨','8').replace('٩','9');

    final int ayah;
    try {
        ayah = Integer.parseInt(numberText);
    } catch (Exception e) {
        showMessage("رقم الآية غير صحيح.");
        return;
    }

    if (ayah < 1) {
        showMessage("رقم الآية غير صحيح.");
        return;
    }

    result.setText("جارٍ البحث...");

    new Thread(() -> {
        String output = null;

        for (String book : books) {
            boolean insideSurah = false;
            boolean foundAyah = false;
            boolean collectingVerse = false;

            StringBuilder section = new StringBuilder();
            StringBuilder verseHeader = new StringBuilder();

            try (BufferedReader reader = new BufferedReader(
                new InputStreamReader(
                    getAssets().open("books/text/" + book),
                    StandardCharsets.UTF_8))) {

                String line;

                while ((line = reader.readLine()) != null) {
                    String t = line.trim();

                    if (t.matches("^[0-9٠-٩]+\\s*[ـ-]\\s*سورة\\s*.+")) {
                        if (insideSurah) break;

                        String name = t.replaceFirst(
                            "^[0-9٠-٩]+\\s*[ـ-]\\s*سورة\\s*", "");

                        insideSurah = normalize(name).equals(surah);
                        continue;
                    }

                    if (!insideSurah) continue;

                    boolean startsVerse =
                        t.startsWith("(") && !t.contains(":)");

                    if (foundAyah && startsVerse) break;

                    if (!foundAyah && startsVerse) {
                        collectingVerse = true;
                        verseHeader.setLength(0);
                        verseHeader.append(t).append("\n");
                    } else if (collectingVerse) {
                        verseHeader.append(t).append("\n");
                    } else if (foundAyah) {
                        section.append(t).append("\n");
                    }

                    if (collectingVerse) {
                        String normalizedLine = t
                            .replace('٠','0').replace('١','1')
                            .replace('٢','2').replace('٣','3')
                            .replace('٤','4').replace('٥','5')
                            .replace('٦','6').replace('٧','7')
                            .replace('٨','8').replace('٩','9');

                        java.util.regex.Matcher m =
                            java.util.regex.Pattern
                                .compile("\\(([0-9]+)\\)\\)\\s*$")
                                .matcher(normalizedLine);

                        if (m.find()) {
                            collectingVerse = false;

                            if (Integer.parseInt(m.group(1)) == ayah) {
                                foundAyah = true;
                                section.append(verseHeader);
                            }

                            verseHeader.setLength(0);
                        }
                    }
                }

                if (foundAyah) {
                    output = "السورة: " + surah
                        + "\nرقم الآية: " + ayah
                        + "\nالجزء: " + book
                        + "\n\n" + section.toString();
                    break;
                }

            } catch (Exception ignored) {
            }
        }

        final String answer = output == null
            ? "لم يتم العثور على الآية."
            : output;

        runOnUiThread(() -> result.setText(answer));
    }).start();
}
    void searchBooks() {
        String query = normalize(textInput.getText().toString());

        if (query.isEmpty()) {
            showMessage("اكتب كلمة أو عبارة للبحث أولاً.");
            return;
        }

        result.setText("جارٍ البحث في الكتب الستة...");

        new Thread(() -> {
            StringBuilder output = new StringBuilder();
            int count = 0;

            for (String book : books) {
                if (count >= 30) break;

                String path = "books/text/" + book;

                try (InputStream stream = getAssets().open(path);
                     BufferedReader reader = new BufferedReader(
                         new InputStreamReader(stream, StandardCharsets.UTF_8))) {

                    String line;

                    while ((line = reader.readLine()) != null) {
                        if (count >= 30) break;

                        if (normalize(line).contains(query)) {
                            output.append("\n━━━━━━━━━━━━━━\n");
                            output.append("الجزء: ");
                            output.append(book.replace("irab-alquran-", "")
                                              .replace(".txt", ""));
                            output.append("\n\n");
                            output.append(line.trim());
                            output.append("\n");

                            count++;
                        }
                    }

                } catch (Exception e) {
                    output.append("\nتعذر قراءة الملف: ");
                    output.append(book);
                    output.append("\n");
                }
            }

            final String finalOutput;

            if (count == 0) {
                finalOutput = "لم يتم العثور على نتائج.\nجرّب كلمة أخرى.";
            } else {
                finalOutput = "عدد النتائج المعروضة: " + count
                    + "\n" + output.toString();
            }

            runOnUiThread(() -> result.setText(finalOutput));

        }).start();
    }

    String normalize(String text) {
        return text
            .replaceAll("[\\u064B-\\u065F\\u0670]", "")
            .replace("أ", "ا")
            .replace("إ", "ا")
            .replace("آ", "ا")
            .replace("ى", "ي")
            .toLowerCase(Locale.ROOT)
            .trim();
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
            ColorStateList.valueOf(green)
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
