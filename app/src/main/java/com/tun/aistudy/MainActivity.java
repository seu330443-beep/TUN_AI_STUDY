package com.tun.aistudy;

import android.app.*;
import android.os.*;
import android.content.*;
import android.graphics.*;
import android.graphics.drawable.*;
import android.net.Uri;
import java.net.HttpURLConnection;
import java.net.URL;
import java.io.OutputStream;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import org.json.JSONObject;
import android.provider.MediaStore;
import android.view.*;
import android.widget.*;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;

public class MainActivity extends Activity {

    int bg = Color.rgb(7, 11, 28);
    int purple = Color.rgb(65, 110, 255);
    int white = Color.WHITE;
    int muted = Color.rgb(165, 169, 195);

    LinearLayout root;
    ImageView preview;
    TextView ocrResult;
    LinearLayout chatMessages;
    long chatSessionId;
    TextRecognizer recognizer;
EditText questionInput;
    Spinner grade, language, subject;

    static final int CAMERA_REQUEST = 100;
    static final int GALLERY_REQUEST = 200;

    GradientDrawable shape(int color, int radius) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(radius); d.setStroke(1, Color.rgb(55, 90, 160));
        return d;
    }

    TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size); t.setFontFeatureSettings("kern"); t.setElegantTextHeight(true);
        t.setTextColor(color);
        t.setTypeface(android.graphics.Typeface.create(bold ? "sans-serif-medium" : "sans-serif", bold ? 0 : 0)); t.setIncludeFontPadding(false); t.setLineSpacing(0, 1.0f);
        return t;
    }

    TextView button(String value, int color) {
        TextView t = text(value, 16, white, true);
        t.setGravity(Gravity.CENTER); t.setLetterSpacing(0.06f); t.setShadowLayer(8, 0, 2, Color.rgb(100, 150, 255));
        t.setPadding(12, 0, 12, 0);
        GradientDrawable gd = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{Color.rgb(35, 105, 255), Color.rgb(135, 65, 255)}); gd.setCornerRadius(22); t.setBackground(gd); t.setElevation(10);
        return t;
    }

    void space(int h) {
        View v = new View(this);
        root.addView(v, new LinearLayout.LayoutParams(1, h));
    }


    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        recognizer = TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        chatSessionId = System.currentTimeMillis();

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 12, 16, 16);
        GradientDrawable background = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(4, 10, 30), Color.rgb(15, 18, 55), Color.rgb(5, 10, 32)}
        );
        root.setBackground(background);

        LinearLayout screen = new LinearLayout(this);
        screen.setOrientation(LinearLayout.VERTICAL);
        screen.setBackground(background);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(true);
        scroll.setSmoothScrollingEnabled(true);
        scroll.addView(root);
        screen.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1));
        setContentView(screen);

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        TextView logo = text("✦", 28, Color.CYAN, true);
        logo.setGravity(Gravity.CENTER);
        logo.setBackground(shape(Color.rgb(20, 45, 95), 18));
        header.addView(logo, new LinearLayout.LayoutParams(44, 44));

        LinearLayout brand = new LinearLayout(this);
        brand.setOrientation(LinearLayout.VERTICAL);
        brand.setPadding(12, 0, 0, 0);
        brand.addView(text("TUN AI STUDY", 19, white, true));
        brand.addView(text("YOUR SMART LEARNING PARTNER", 10, Color.CYAN, true));
        header.addView(brand, new LinearLayout.LayoutParams(0, -2, 1));
        header.addView(text("⚙", 21, white, true));
        root.addView(header);

        space(8);

        LinearLayout hero = new LinearLayout(this);
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER);
        hero.setPadding(16, 12, 16, 12);
        GradientDrawable heroBg = new GradientDrawable(
            GradientDrawable.Orientation.TL_BR,
            new int[]{Color.rgb(20, 75, 160), Color.rgb(75, 35, 145)}
        );
        heroBg.setCornerRadius(26);
        heroBg.setStroke(1, Color.rgb(65, 165, 255));
        hero.setBackground(heroBg);
        hero.addView(text("WELCOME TO", 12, Color.CYAN, true));
        hero.addView(text("TUN AI STUDY", 21, white, true));
        hero.addView(text("Learn  •  Scan  •  Ask  •  Grow", 13, white, true));

        ImageView robot = new ImageView(this);
        robot.setImageResource(R.drawable.ai_robot);
        robot.setScaleType(ImageView.ScaleType.FIT_CENTER);
        LinearLayout.LayoutParams rp = new LinearLayout.LayoutParams(-1, 95);
        rp.topMargin = 10;
        hero.addView(robot, rp);
        root.addView(hero);

        space(8);
        root.addView(text("YOUR LEARNING SETTINGS", 13, Color.CYAN, true));
        space(6);

        LinearLayout settings = new LinearLayout(this);
        settings.setOrientation(LinearLayout.HORIZONTAL);
        grade = new Spinner(this);
        String[] grades = new String[12];
        for (int i = 0; i < 12; i++) grades[i] = "Grade " + (i + 1);
        grade.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, grades));
        grade.setBackground(shape(Color.rgb(20, 35, 70), 16));
        settings.addView(grade, new LinearLayout.LayoutParams(0, 48, 1));

        language = new Spinner(this);
        String[] languages = {"မြန်မာဘာသာ", "English"};
        language.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, languages));
        language.setBackground(shape(Color.rgb(20, 35, 70), 16));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, 48, 1);
        lp.leftMargin = 10;
        settings.addView(language, lp);
        root.addView(settings);
        space(8);
        root.addView(text("CHOOSE SUBJECT", 13, Color.CYAN, true));
        space(6);
        subject = new Spinner(this);
        String[] subjects = {"General", "Mathematics", "English", "Science", "Physics", "Chemistry", "Biology", "History", "Geography", "Computer"};
        subject.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, subjects));
        subject.setBackground(shape(Color.rgb(20, 35, 70), 16));
        root.addView(subject, new LinearLayout.LayoutParams(-1, 48));

        space(8);
        root.addView(text("SCAN YOUR QUESTION", 17, white, true));
        space(6);

        LinearLayout actions = new LinearLayout(this);
        actions.setOrientation(LinearLayout.HORIZONTAL);
        TextView camera = button("📷 CAMERA", purple);
        actions.addView(camera, new LinearLayout.LayoutParams(0, 50, 1));
        camera.setOnClickListener(v -> openCamera());

        TextView gallery = button("🖼 GALLERY", purple);
        LinearLayout.LayoutParams gp = new LinearLayout.LayoutParams(0, 50, 1);
        gp.leftMargin = 10;
        actions.addView(gallery, gp);
        gallery.setOnClickListener(v -> openGallery());
        root.addView(actions);

        space(7);
        preview = new ImageView(this);
        preview.setVisibility(View.GONE);
        preview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        preview.setBackground(shape(Color.rgb(20, 35, 70), 18));
        root.addView(preview, new LinearLayout.LayoutParams(-1, 340));

        space(7);
        LinearLayout ocrCard = new LinearLayout(this);
        ocrCard.setOrientation(LinearLayout.VERTICAL);
        ocrCard.setPadding(16, 16, 16, 16);
        ocrCard.setBackground(shape(Color.rgb(15, 27, 57), 18));
        ocrCard.addView(text("▣  OCR SCANNER", 14, Color.CYAN, true));
        ocrResult = text("Recognized text and AI answers appear here...", 14, white, false);
        LinearLayout.LayoutParams op = new LinearLayout.LayoutParams(-1, -2);
        op.topMargin = 10;
        ocrCard.addView(ocrResult, op);
        root.addView(ocrCard);

        space(8);
        LinearLayout chatCard = new LinearLayout(this);
        chatCard.setOrientation(LinearLayout.VERTICAL);
        chatCard.setPadding(14, 14, 14, 14);
        chatCard.setBackground(shape(Color.rgb(15, 27, 57), 18));

        LinearLayout chatHeader = new LinearLayout(this);
        chatHeader.setGravity(Gravity.CENTER_VERTICAL);
        TextView chatTitle = text("CHAT", 16, Color.CYAN, true);
        chatHeader.addView(chatTitle, new LinearLayout.LayoutParams(0, -2, 1));

        TextView historyButton = button("HISTORY", purple);
        historyButton.setTextSize(11);
        historyButton.setOnClickListener(v -> showChatHistory());
        chatHeader.addView(historyButton, new LinearLayout.LayoutParams(100, 38));
        chatCard.addView(chatHeader);

        chatMessages = new LinearLayout(this);
        chatMessages.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams messagesParams =
            new LinearLayout.LayoutParams(-1, -2);
        messagesParams.topMargin = 12;
        chatCard.addView(chatMessages, messagesParams);
        root.addView(chatCard);

        space(8);
        root.addView(text("ASK YOUR AI TUTOR", 17, white, true));
        space(6);
        questionInput = new EditText(this);
        questionInput.setHint("Type your question here...");
        questionInput.setTextColor(white);
        questionInput.setHintTextColor(muted);
        questionInput.setPadding(16, 14, 16, 14);
        questionInput.setMinLines(2);
        questionInput.setGravity(Gravity.TOP);
        questionInput.setBackground(shape(Color.rgb(20, 35, 70), 17));
        

        space(7);
        TextView askButton = button("✦   ASK AI   ➜", purple);
        
        askButton.setOnClickListener(v -> askAI());

        LinearLayout composer = new LinearLayout(this);
        composer.setOrientation(LinearLayout.HORIZONTAL);
        composer.setGravity(Gravity.CENTER_VERTICAL);
        composer.setPadding(10, 8, 10, 8);
        composer.setBackground(shape(Color.rgb(8, 18, 42), 18));

        composer.addView(questionInput, new LinearLayout.LayoutParams(0, -2, 1));
        LinearLayout.LayoutParams sendParams = new LinearLayout.LayoutParams(58, 54);
        sendParams.leftMargin = 8;
        composer.addView(askButton, sendParams);
        screen.addView(composer, new LinearLayout.LayoutParams(-1, -2));

        space(8);
        TextView footer = text("TUN AI STUDY  •  LEARN SMARTER", 10, muted, true);
        footer.setGravity(Gravity.CENTER);
        root.addView(footer);
    }

    void openCamera() {
        Intent intent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);

        if (intent.resolveActivity(getPackageManager()) != null) {
            startActivityForResult(intent, CAMERA_REQUEST);
        } else {
            Toast.makeText(this, "Camera not available", Toast.LENGTH_SHORT).show();
        }
    }

    void openGallery() {
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");

        startActivityForResult(
            Intent.createChooser(intent, "Choose a question photo"),
            GALLERY_REQUEST
        );
    }

    @Override
    protected void onActivityResult(
        int requestCode, int resultCode, Intent data
    ) {
        super.onActivityResult(requestCode, resultCode, data);

        if (resultCode != RESULT_OK || data == null) {
            return;
        }

        try {
            if (requestCode == GALLERY_REQUEST) {
                Uri imageUri = data.getData();

                if (imageUri != null) {
                    preview.setImageURI(imageUri);
                    readTextFromImage(imageUri);
                    preview.setVisibility(View.VISIBLE);
                }

            } else if (requestCode == CAMERA_REQUEST) {
                Bitmap bitmap = (Bitmap) data.getExtras().get("data");

                if (bitmap != null) {
                    preview.setImageBitmap(bitmap);
                    readTextFromBitmap(bitmap);
                    preview.setVisibility(View.VISIBLE);
                }
            }

        } catch (Exception e) {
            Toast.makeText(
                this,
                "Cannot open this image",
                Toast.LENGTH_SHORT
            ).show();
        }
    }

    void readTextFromImage(Uri imageUri) {
        try {
            InputImage image = InputImage.fromFilePath(this, imageUri);
            ocrResult.setText("📖 Reading image...");
            recognizer.process(image)
                .addOnSuccessListener(result -> {
                    String found = result.getText();
                    ocrResult.setText(found.isEmpty()
                        ? "No text found in this image."
                        : "📖 Recognized Text:\n\n" + found);
                })
                .addOnFailureListener(e ->
                    ocrResult.setText("OCR failed: " + e.getMessage()));
        } catch (Exception e) {
            ocrResult.setText("Cannot read image: " + e.getMessage());
        }
    }

    void readTextFromBitmap(Bitmap bitmap) {
        InputImage image = InputImage.fromBitmap(bitmap, 0);
        ocrResult.setText("📖 Reading image...");
        recognizer.process(image)
            .addOnSuccessListener(result -> {
                String found = result.getText();
                ocrResult.setText(found.isEmpty()
                    ? "No text found in this image."
                    : "📖 Recognized Text:\n\n" + found);
            })
            .addOnFailureListener(e ->
                ocrResult.setText("OCR failed: " + e.getMessage()));
    }

void askAI() {
    String question = questionInput.getText().toString().trim();
        String imageText = ocrResult.getText().toString();
        String marker = "📖 Recognized Text:";
        if (imageText.startsWith(marker)) {
            imageText = imageText.substring(marker.length()).trim();
        } else {
            imageText = "";
        }
        String finalQuestion = question + (imageText.isEmpty() ? "" : "\n\nText from image:\n" + imageText);

    if (finalQuestion.trim().isEmpty()) {
        Toast.makeText(this, "မေးခွန်းရေးပါ", Toast.LENGTH_SHORT).show();
        return;
    }

    ocrResult.setText("AI စဉ်းစားနေပါသည်...");

    new Thread(() -> {
        try {
            URL url = new URL("http://127.0.0.1:3000/ask");
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);

            JSONObject data = new JSONObject();
            data.put("question", finalQuestion);
            data.put("grade", grade.getSelectedItem().toString());
            data.put("subject", subject.getSelectedItem().toString());
            data.put("language", language.getSelectedItem().toString());

            OutputStream os = conn.getOutputStream();
            os.write(data.toString().getBytes("UTF-8"));
            os.close();

            BufferedReader reader = new BufferedReader(
                new InputStreamReader(conn.getInputStream())
            );

            StringBuilder result = new StringBuilder();
            String line;

            while ((line = reader.readLine()) != null) {
                result.append(line);
            }

            reader.close();

            JSONObject answerData = new JSONObject(result.toString());
            String answer = answerData.optString("answer", "AI အဖြေမရပါ");

            runOnUiThread(() -> {
                appendChat(finalQuestion, answer);
                ocrResult.setText("အဖြေကို Chat History ထဲ သိမ်းပြီးပါပြီ။");
                questionInput.setText("");
            });

            conn.disconnect();

        } catch (Exception e) {
            runOnUiThread(() ->
                ocrResult.setText("AI Error: " + e.getMessage())
            );
        }
    }).start();
}    
void addBubble(String message, boolean user) {
        TextView bubble = text(message, 14, white, false);
        bubble.setPadding(14, 11, 14, 11);
        bubble.setBackground(shape(
            user ? Color.rgb(35, 95, 220) : Color.rgb(48, 58, 82), 18
        ));
        LinearLayout line = new LinearLayout(this);
        line.setGravity(user ? Gravity.RIGHT : Gravity.LEFT);
        LinearLayout.LayoutParams bubbleParams =
            new LinearLayout.LayoutParams(-2, -2);
        bubbleParams.width = (int)(getResources().getDisplayMetrics().widthPixels * 0.75f);
        bubbleParams.topMargin = 8;
        line.addView(bubble, bubbleParams);
        chatMessages.addView(line);
    }

    void appendChat(String question, String answer) {
        android.content.SharedPreferences prefs =
            getSharedPreferences("tun_chat", MODE_PRIVATE);
        String key = "archive_" + chatSessionId;
        String old = prefs.getString(key, "");
        String entry = old
            + (old.isEmpty() ? "" : "\\n\\n")
            + "မေးခွန်း:\\n" + question
            + "\\n\\nအဖြေ:\\n" + answer
            + "\\n━━━━━━━━━━━━━━━━━━━━";
        prefs.edit().putString(key, entry).apply();

        addBubble(question, true);
        addBubble(answer, false);
    }

    void showChatHistory() {
        android.content.SharedPreferences prefs =
            getSharedPreferences("tun_chat", MODE_PRIVATE);
        java.util.Map<String, ?> all = prefs.getAll();
        java.util.ArrayList<String> keys = new java.util.ArrayList<>();
        java.util.ArrayList<String> labels = new java.util.ArrayList<>();

        for (String key : all.keySet()) {
            if (key.startsWith("archive_")) {
                keys.add(key);
                labels.add("Chat " + key.substring(8));
            }
        }

        if (prefs.contains("history")) {
            keys.add("history");
            labels.add("အရင်သိမ်းထားသော Chat");
        }

        if (keys.isEmpty()) {
            new AlertDialog.Builder(this)
                .setMessage("သိမ်းထားတဲ့ Chat မရှိသေးပါ။")
                .setPositiveButton("OK", null).show();
            return;
        }

        String[] items = labels.toArray(new String[0]);
        new AlertDialog.Builder(this)
            .setTitle("CHAT HISTORY")
            .setItems(items, (dialog, which) -> {
                String saved = prefs.getString(keys.get(which), "");
                ScrollView view = new ScrollView(this);
                TextView content = text(saved, 14, Color.BLACK, false);
                content.setPadding(18, 18, 18, 18);
                view.addView(content);
                new AlertDialog.Builder(this)
                    .setTitle(items[which])
                    .setView(view)
                    .setPositiveButton("ပိတ်မယ်", null)
                    .show();
            })
            .setNegativeButton("ပိတ်မယ်", null)
            .show();
    }

    protected void onDestroy() {
        if (recognizer != null) recognizer.close();
        super.onDestroy();
    }

}
