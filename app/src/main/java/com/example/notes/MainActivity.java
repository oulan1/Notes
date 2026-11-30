package com.example.notes;

import androidx.appcompat.app.AppCompatActivity;

import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

public class MainActivity extends AppCompatActivity {

    private static final String FILE_NAME = "note.txt";

    private EditText noteEditor;
    private boolean isBold = false;
    private boolean isItalic = false;
    private float textSizeSp = 18f;
    private int colorIndex = 0;

    private final int[] colors = {
            Color.parseColor("#111111"),
            Color.parseColor("#6200EE"),
            Color.parseColor("#1565C0"),
            Color.parseColor("#2E7D32"),
            Color.parseColor("#C62828")
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        noteEditor = findViewById(R.id.noteEditor);
        loadNoteInternal(false);
    }

    public void saveNote(View view) {
        String text = noteEditor.getText().toString();
        try (FileOutputStream fos = openFileOutput(FILE_NAME, MODE_PRIVATE)) {
            fos.write(text.getBytes(StandardCharsets.UTF_8));
            Toast.makeText(this, "Заметка сохранена", Toast.LENGTH_SHORT).show();
        } catch (IOException ex) {
            Toast.makeText(this, "Ошибка сохранения: " + ex.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    public void openNote(View view) {
        loadNoteInternal(true);
    }

    private void loadNoteInternal(boolean showMessages) {
        try (FileInputStream fin = openFileInput(FILE_NAME)) {
            byte[] bytes = new byte[fin.available()];
            fin.read(bytes);
            String text = new String(bytes, StandardCharsets.UTF_8);
            noteEditor.setText(text);
            noteEditor.setSelection(text.length());
            if (showMessages) {
                Toast.makeText(this, "Заметка загружена", Toast.LENGTH_SHORT).show();
            }
        } catch (IOException ex) {
            if (showMessages) {
                Toast.makeText(this, "Сохранённых заметок пока нет", Toast.LENGTH_SHORT).show();
            }
        }
    }

    public void clearNote(View view) {
        noteEditor.setText("");
    }

    public void toggleBold(View view) {
        isBold = !isBold;
        applyTextStyle();
    }

    public void toggleItalic(View view) {
        isItalic = !isItalic;
        applyTextStyle();
    }

    private void applyTextStyle() {
        int style = Typeface.NORMAL;
        if (isBold && isItalic) {
            style = Typeface.BOLD_ITALIC;
        } else if (isBold) {
            style = Typeface.BOLD;
        } else if (isItalic) {
            style = Typeface.ITALIC;
        }
        noteEditor.setTypeface(null, style);
    }

    public void increaseSize(View view) {
        if (textSizeSp < 36f) {
            textSizeSp += 2f;
            noteEditor.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        }
    }

    public void decreaseSize(View view) {
        if (textSizeSp > 12f) {
            textSizeSp -= 2f;
            noteEditor.setTextSize(TypedValue.COMPLEX_UNIT_SP, textSizeSp);
        }
    }

    public void changeColor(View view) {
        colorIndex = (colorIndex + 1) % colors.length;
        noteEditor.setTextColor(colors[colorIndex]);
    }
}