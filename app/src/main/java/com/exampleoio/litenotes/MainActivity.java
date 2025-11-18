package com.exampleoio.litenotes;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.cardview.widget.CardView;
import androidx.appcompat.widget.AppCompatButton;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Context;
import android.content.SharedPreferences;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONException;
import java.util.ArrayList;

public class MainActivity extends AppCompatActivity {

    private EditText inputNote;
    private AppCompatButton btnAddNote, btnClearNotes;
    private RecyclerView listNotes;
    private NotesAdapter notesAdapter;
    private ArrayList<NoteItem> notes;
    private TextView placeholderNote;

    private static final String PREFS_NAME = "LiteNotesPrefs";
    private static final String KEY_NOTES = "notes";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        inputNote = findViewById(R.id.inputNote);
        btnAddNote = findViewById(R.id.btnAddNote);
        btnClearNotes = findViewById(R.id.btnClearNotes);
        listNotes = findViewById(R.id.listNotes);
        placeholderNote = findViewById(R.id.placeholderNote);

        notes = loadNotes();
        notesAdapter = new NotesAdapter(notes, new NotesAdapter.OnNoteDeleteListener() {
            @Override
            public void onDelete(int position) {
                notes.remove(position);
                notesAdapter.notifyItemRemoved(position);
                saveNotes();
                updatePlaceholder();
            }
        });

        listNotes.setLayoutManager(new LinearLayoutManager(this));
        listNotes.setAdapter(notesAdapter);

        btnAddNote.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                addNote();
            }
        });

        btnClearNotes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                confirmClear();
            }
        });

        updatePlaceholder();
    }

    private void addNote() {
        String noteText = inputNote.getText().toString().trim();
        if (TextUtils.isEmpty(noteText)) {
            Toast.makeText(this, "Please enter a note.", Toast.LENGTH_SHORT).show();
            return;
        }
        String dateStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm", java.util.Locale.getDefault()).format(new java.util.Date());
        notes.add(new NoteItem(noteText, dateStr));
        notesAdapter.notifyItemInserted(notes.size() - 1);
        inputNote.setText("");
        saveNotes();
        updatePlaceholder();
    }

    private void confirmClear() {
        AlertDialog.Builder builder = new AlertDialog.Builder(this);
        builder.setTitle("Clear All Notes")
                .setMessage("Are you sure you want to delete all notes?")
                .setPositiveButton("Yes", (dialog, which) -> {
                    notes.clear();
                    notesAdapter.notifyDataSetChanged();
                    saveNotes();
                    updatePlaceholder();
                })
                .setNegativeButton("No", null)
                .show();
    }

    private void saveNotes() {
        JSONArray arr = new JSONArray();
        for (NoteItem item : notes) {
            JSONObject obj = new JSONObject();
            try {
                obj.put("text", item.text);
                obj.put("date", item.date);
            } catch (JSONException e) {}
            arr.put(obj);
        }
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        prefs.edit().putString(KEY_NOTES, arr.toString()).apply();
    }

    private ArrayList<NoteItem> loadNotes() {
        ArrayList<NoteItem> out = new ArrayList<>();
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String raw = prefs.getString(KEY_NOTES, "");
        if (!raw.isEmpty()) {
            try {
                JSONArray arr = new JSONArray(raw);
                for (int i = 0; i < arr.length(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    String text = obj.optString("text", "");
                    String date = obj.optString("date", "");
                    if (!text.isEmpty() && !date.isEmpty()) {
                        out.add(new NoteItem(text, date));
                    }
                }
            } catch (JSONException e) {}
        }
        return out;
    }

    private void updatePlaceholder() {
        if (notes.isEmpty()) {
            placeholderNote.setVisibility(View.VISIBLE);
        } else {
            placeholderNote.setVisibility(View.GONE);
        }
    }

    // NoteItem class for note with text and date
    static class NoteItem {
        String text;
        String date;
        NoteItem(String text, String date) {
            this.text = text;
            this.date = date;
        }
    }
}