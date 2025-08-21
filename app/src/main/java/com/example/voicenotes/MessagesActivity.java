package com.example.voicenotes;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.EditText;
import android.widget.ListView;
import android.widget.Toast;

import java.io.File;
import java.util.ArrayList;

public class MessagesActivity extends AppCompatActivity {

    private ArrayList<File> filesList;
    private ArrayAdapter<String> adapter;
    private ArrayList<String> fileNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_messages);

        ListView listView = findViewById(R.id.listViewMessages);

        File dir = new File(getExternalFilesDir(null), "VoiceNotes");
        if (!dir.exists()) {
            dir.mkdirs();
        }

        File[] files = dir.listFiles();
        fileNames = new ArrayList<>();
        filesList = new ArrayList<>();

        if (files != null) {
            for (File f : files) {
                filesList.add(f);
                fileNames.add(f.getName());
            }
        }

        adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, fileNames);
        listView.setAdapter(adapter);

        // Clic scurt = deschidere fișier în editor
        listView.setOnItemClickListener((parent, view, position, id) -> {
            File selectedFile = filesList.get(position);
            Intent intent = new Intent(MessagesActivity.this, EditNoteActivity.class);
            intent.putExtra("filePath", selectedFile.getAbsolutePath());
            startActivity(intent);
        });

        // Apăsare lungă = meniu cu ștergere sau redenumire
        listView.setOnItemLongClickListener((parent, view, position, id) -> {
            File fileSelected = filesList.get(position);

            String[] options = {"Șterge", "Redenumește"};
            new AlertDialog.Builder(MessagesActivity.this)
                    .setTitle("Opțiuni fișier")
                    .setItems(options, (dialog, which) -> {
                        if (which == 0) {
                            // Ștergere
                            if (fileSelected.delete()) {
                                Toast.makeText(MessagesActivity.this, "Fișier șters", Toast.LENGTH_SHORT).show();
                                filesList.remove(position);
                                fileNames.remove(position);
                                adapter.notifyDataSetChanged();
                            } else {
                                Toast.makeText(MessagesActivity.this, "Eroare la ștergere!", Toast.LENGTH_SHORT).show();
                            }
                        } else if (which == 1) {
                            // Redenumire
                            showRenameDialog(fileSelected, position);
                        }
                    })
                    .show();
            return true;
        });
    }

    private void showRenameDialog(File file, int position) {
        EditText input = new EditText(this);
        input.setHint("Nume nou pentru fișier");

        new AlertDialog.Builder(this)
                .setTitle("Redenumire fișier")
                .setView(input)
                .setPositiveButton("Salvează", (dialog, which) -> {
                    String newName = input.getText().toString().trim();
                    if (!newName.isEmpty()) {
                        if (!newName.endsWith(".txt")) {
                            newName += ".txt";
                        }

                        File newFile = new File(file.getParent(), newName);
                        if (file.renameTo(newFile)) {
                            filesList.set(position, newFile);
                            fileNames.set(position, newFile.getName());
                            adapter.notifyDataSetChanged();
                            Toast.makeText(this, "Redenumire reușită", Toast.LENGTH_SHORT).show();
                        } else {
                            Toast.makeText(this, "Eroare la redenumire!", Toast.LENGTH_SHORT).show();
                        }
                    }
                })
                .setNegativeButton("Anulează", null)
                .show();
    }
}
