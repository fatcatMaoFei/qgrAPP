package com.qiuguanru.coursenotes.ui.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.model.Course;

import java.util.ArrayList;
import java.util.List;

public class CourseAdapter extends RecyclerView.Adapter<CourseAdapter.VH> {
    public interface Listener {
        void onClick(Course course);

        void onLongClick(Course course);
    }

    private final List<Course> items = new ArrayList<>();
    private final Listener listener;

    public CourseAdapter(Listener listener) {
        this.listener = listener;
    }

    public void setItems(List<Course> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    public Course getItem(int position) {
        return items.get(position);
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_course, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH holder, int position) {
        Course c = items.get(position);
        holder.tvName.setText(c.name == null ? "" : c.name);

        StringBuilder sb = new StringBuilder();
        if (c.semester != null && !c.semester.isEmpty()) {
            sb.append(c.semester);
        }
        if (c.classTime != null && !c.classTime.isEmpty()) {
            if (sb.length() > 0) sb.append(" / ");
            sb.append(c.classTime);
        }
        holder.tvMeta.setText(sb.length() == 0 ? "—" : sb.toString());

        holder.itemView.setOnClickListener(v -> listener.onClick(c));
        holder.itemView.setOnLongClickListener(v -> {
            listener.onLongClick(c);
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvName;
        TextView tvMeta;

        VH(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvCourseName);
            tvMeta = itemView.findViewById(R.id.tvCourseMeta);
        }
    }
}

