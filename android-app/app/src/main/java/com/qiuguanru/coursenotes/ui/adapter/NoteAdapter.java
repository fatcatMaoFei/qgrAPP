package com.qiuguanru.coursenotes.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.model.Note;

import java.util.ArrayList;
import java.util.List;

public class NoteAdapter extends RecyclerView.Adapter<NoteAdapter.VH> {
    public interface Listener {
        void onClick(Note note);

        void onLongClick(Note note);
    }

    private final List<Note> items = new ArrayList<>();
    private final Listener listener;

    public NoteAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Note> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_note, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Note n = items.get(position);
        holder.tvTitle.setText(n.title == null ? "" : n.title);
        holder.tvSnippet.setText(snippet(n.content));
        holder.itemView.setOnClickListener(v -> listener.onClick(n));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(n);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    private static String snippet(String content) {
        if (content == null || content.isEmpty()) return "—";
        String t = content.trim();
        if (t.length() <= 80) return t;
        return t.substring(0, 80) + "...";
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvTitle;
        TextView tvSnippet;

        VH(@NonNull View itemView) {
            super(itemView);
            tvTitle = itemView.findViewById(R.id.tvNoteTitle);
            tvSnippet = itemView.findViewById(R.id.tvNoteSnippet);
        }
    }
}

