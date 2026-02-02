package com.qiuguanru.coursenotes.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.model.Media;

import java.util.ArrayList;
import java.util.List;

public class MediaAdapter extends RecyclerView.Adapter<MediaAdapter.VH> {
    public interface Listener {
        void onOpen(Media media);

        void onDelete(Media media);
    }

    private final List<Media> items = new ArrayList<>();
    private final Listener listener;
    private final boolean readOnly;

    public MediaAdapter(Listener listener, boolean readOnly) {
        this.listener = listener;
        this.readOnly = readOnly;
    }

    public void setItems(List<Media> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_media, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Media m = items.get(position);
        holder.tvName.setText((m.originalName == null || m.originalName.isEmpty()) ? m.url : m.originalName);
        holder.tvType.setText(m.type == null ? "" : m.type);
        holder.itemView.setOnClickListener(v -> listener.onOpen(m));

        if (readOnly) {
            holder.btnDelete.setVisibility(View.GONE);
        } else {
            holder.btnDelete.setVisibility(View.VISIBLE);
            holder.btnDelete.setOnClickListener(v -> listener.onDelete(m));
        }
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName;
        TextView tvType;
        MaterialButton btnDelete;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvMediaName);
            tvType = itemView.findViewById(R.id.tvMediaType);
            btnDelete = itemView.findViewById(R.id.btnDelete);
        }
    }
}

