package com.exampleoio.litenotes;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;

public class NotesAdapter extends RecyclerView.Adapter<NotesAdapter.NoteViewHolder> {
    private ArrayList<MainActivity.NoteItem> notes;
    private OnNoteDeleteListener onDeleteListener;

    public interface OnNoteDeleteListener {
        void onDelete(int position);
    }

    public NotesAdapter(ArrayList<MainActivity.NoteItem> notes, OnNoteDeleteListener listener) {
        this.notes = notes;
        this.onDeleteListener = listener;
    }

    @Override
    public NoteViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_note, parent, false);
        return new NoteViewHolder(v);
    }

    @Override
    public void onBindViewHolder(NoteViewHolder holder, int position) {
        MainActivity.NoteItem item = notes.get(position);
        holder.text.setText(item.text);
        holder.date.setText(item.date);
        holder.itemView.setOnLongClickListener(v -> {
            if (onDeleteListener != null) onDeleteListener.onDelete(position);
            return true;
        });
    }

    @Override
    public int getItemCount() { return notes.size(); }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        TextView text, date;
        public NoteViewHolder(View itemView) {
            super(itemView);
            text = itemView.findViewById(R.id.textNoteText);
            date = itemView.findViewById(R.id.textNoteDate);
        }
    }
}