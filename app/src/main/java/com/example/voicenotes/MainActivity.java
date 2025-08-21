package com.example.voicenotes;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.os.Environment;
import android.speech.RecognizerIntent;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Locale;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_CODE_SPEECH_INPUT = 100;
    private EditText editTextNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        Button btnRecord = findViewById(R.id.btnRecord);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnViewMessages = findViewById(R.id.btnViewMessages);
        editTextNote = findViewById(R.id.editTextNote);

        // Cerere permisiuni la pornire
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.RECORD_AUDIO) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.RECORD_AUDIO}, 1);
        }

        // Buton înregistrare
        btnRecord.setOnClickListener(v -> startSpeechToText());

        // Buton salvare
        btnSave.setOnClickListener(v -> saveNote());

        // Buton vizualizare mesaje
        btnViewMessages.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MessagesActivity.class);
            startActivity(intent);
        });
    }

    private void startSpeechToText() {
        Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
        intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault());

        try {
            startActivityForResult(intent, REQUEST_CODE_SPEECH_INPUT);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(this, "Recunoașterea vocală nu este suportată pe acest dispozitiv", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        if (requestCode == REQUEST_CODE_SPEECH_INPUT && resultCode == RESULT_OK && data != null) {
            ArrayList<String> result = data.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
            editTextNote.setText(result.get(0));
        }
    }

    private void saveNote() {
        String text = editTextNote.getText().toString();
        if (text.isEmpty()) {
            Toast.makeText(this, "Scrie sau înregistrează ceva înainte de a salva!", Toast.LENGTH_SHORT).show();
            return;
        }

        File dir = new File(getExternalFilesDir(null), "VoiceNotes");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        String fileName = "note_" + System.currentTimeMillis() + ".txt";
        File file = new File(dir, fileName);

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(text.getBytes());
            Toast.makeText(this, "Mesaj salvat: " + fileName, Toast.LENGTH_SHORT).show();
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Eroare la salvare!", Toast.LENGTH_SHORT).show();
        }
    }
}
