package com.qiuguanru.coursenotes.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.model.SearchResult;

import java.util.ArrayList;
import java.util.List;

public class SearchResultAdapter extends RecyclerView.Adapter<SearchResultAdapter.VH> {
    public interface Listener {
        void onClick(SearchResult result);
    }

    private final List<SearchResult> items = new ArrayList<>();
    private final Listener listener;

    public SearchResultAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<SearchResult> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_search_result, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        SearchResult r = items.get(position);
        holder.tvCourse.setText(r.courseName == null ? "" : r.courseName);
        holder.tvTitle.setText(r.noteTitle == null ? "" : r.noteTitle);
        holder.tvSnippet.setText((r.snippet == null || r.snippet.isEmpty()) ? "—" : r.snippet);
        holder.itemView.setOnClickListener(v -> listener.onClick(r));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvCourse;
        TextView tvTitle;
        TextView tvSnippet;

        VH(@NonNull View itemView) {
            super(itemView);
            tvCourse = itemView.findViewById(R.id.tvCourse);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvSnippet = itemView.findViewById(R.id.tvSnippet);
        }
    }
}

