package com.example.voicenotes;

import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;

public class EditNoteActivity extends AppCompatActivity {

    private EditText editText;
    private File file;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_note);

        editText = findViewById(R.id.editTextEditor);
        Button btnSaveChanges = findViewById(R.id.btnSaveChanges);

        String filePath = getIntent().getStringExtra("filePath");
        file = new File(filePath);

        // Citim conținutul fișierului
        try (FileInputStream fis = new FileInputStream(file)) {
            byte[] data = new byte[(int) file.length()];
            fis.read(data);
            editText.setText(new String(data));
        } catch (IOException e) {
            e.printStackTrace();
            Toast.makeText(this, "Eroare la citire!", Toast.LENGTH_SHORT).show();
        }

        // Salvăm modificările
        btnSaveChanges.setOnClickListener(v -> {
            String newText = editText.getText().toString();
            try (FileOutputStream fos = new FileOutputStream(file, false)) {
                fos.write(newText.getBytes());
                Toast.makeText(this, "Modificări salvate", Toast.LENGTH_SHORT).show();
            } catch (IOException e) {
                e.printStackTrace();
                Toast.makeText(this, "Eroare la salvare!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
