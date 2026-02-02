package com.qiuguanru.coursenotes.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import com.google.android.material.textfield.TextInputEditText;
import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.data.AuthStore;
import com.qiuguanru.coursenotes.model.Note;
import com.qiuguanru.coursenotes.network.ApiClient;
import com.qiuguanru.coursenotes.ui.adapter.NoteAdapter;
import com.qiuguanru.coursenotes.util.ApiErrorUtil;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NoteListActivity extends AppCompatActivity {
    private long courseId;
    private String courseName;

    private NoteAdapter adapter;
    private TextInputEditText etSearch;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_list);

        courseId = getIntent().getLongExtra("courseId", -1);
        courseName = getIntent().getStringExtra("courseName");

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        android.widget.TextView tvCourseName = findViewById(R.id.tvCourseName);
        tvCourseName.setText(courseName == null ? "" : courseName);

        etSearch = findViewById(R.id.etSearch);
        MaterialButton btnSearch = findViewById(R.id.btnSearch);
        btnSearch.setOnClickListener(v -> doSearch());

        RecyclerView rv = findViewById(R.id.rvNotes);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new NoteAdapter(new NoteAdapter.Listener() {
            @Override
            public void onClick(Note note) {
                Intent it = new Intent(NoteListActivity.this, NoteDetailActivity.class);
                it.putExtra("noteId", note.id);
                startActivity(it);
            }

            @Override
            public void onLongClick(Note note) {
                showNoteMenu(note);
            }
        });
        rv.setAdapter(adapter);

        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);
        fabAdd.setOnClickListener(v -> {
            Intent it = new Intent(this, NoteEditActivity.class);
            it.putExtra("courseId", courseId);
            it.putExtra("courseName", courseName);
            startActivity(it);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadNotes();
    }

    private void loadNotes() {
        ApiClient.api(this).listNotes(courseId).enqueue(new Callback<List<Note>>() {
            @Override
            public void onResponse(Call<List<Note>> call, Response<List<Note>> response) {
                if (response.code() == 401) {
                    onUnauthorized();
                    return;
                }
                if (response.isSuccessful()) {
                    adapter.setItems(response.body());
                } else {
                    toast(ApiErrorUtil.message(response));
                }
            }

            @Override
            public void onFailure(Call<List<Note>> call, Throwable t) {
                toast(ApiErrorUtil.throwable(t));
            }
        });
    }

    private void doSearch() {
        String q = etSearch.getText() == null ? "" : etSearch.getText().toString().trim();
        if (q.isEmpty()) {
            loadNotes();
            return;
        }
        ApiClient.api(this).searchInCourse(courseId, q).enqueue(new Callback<List<com.qiuguanru.coursenotes.model.SearchResult>>() {
            @Override
            public void onResponse(Call<List<com.qiuguanru.coursenotes.model.SearchResult>> call, Response<List<com.qiuguanru.coursenotes.model.SearchResult>> response) {
                if (response.code() == 401) {
                    onUnauthorized();
                    return;
                }
                if (response.isSuccessful()) {
                    // 将 SearchResult 映射为 Note 列表展示（只展示标题/片段）
                    List<com.qiuguanru.coursenotes.model.SearchResult> results = response.body();
                    java.util.ArrayList<Note> notes = new java.util.ArrayList<>();
                    if (results != null) {
                        for (com.qiuguanru.coursenotes.model.SearchResult r : results) {
                            Note n = new Note();
                            n.id = r.noteId;
                            n.courseId = r.courseId;
                            n.title = r.noteTitle;
                            n.content = r.snippet;
                            notes.add(n);
                        }
                    }
                    adapter.setItems(notes);
                } else {
                    toast(ApiErrorUtil.message(response));
                }
            }

            @Override
            public void onFailure(Call<List<com.qiuguanru.coursenotes.model.SearchResult>> call, Throwable t) {
                toast(ApiErrorUtil.throwable(t));
            }
        });
    }

    private void showNoteMenu(Note note) {
        String[] items = new String[]{"编辑", "删除"};
        new AlertDialog.Builder(this)
                .setTitle(note.title)
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        Intent it = new Intent(this, NoteEditActivity.class);
                        it.putExtra("noteId", note.id);
                        it.putExtra("courseId", courseId);
                        it.putExtra("courseName", courseName);
                        startActivity(it);
                    } else if (which == 1) {
                        confirmDelete(note.id);
                    }
                })
                .show();
    }

    private void confirmDelete(long noteId) {
        new AlertDialog.Builder(this)
                .setTitle("删除笔记")
                .setMessage("确认删除该笔记？")
                .setPositiveButton("删除", (d, w) -> deleteNote(noteId))
                .setNegativeButton("取消", null)
                .show();
    }

    private void deleteNote(long noteId) {
        ApiClient.api(this).deleteNote(noteId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.code() == 401) {
                    onUnauthorized();
                    return;
                }
                if (response.isSuccessful()) {
                    toast("已删除");
                    loadNotes();
                } else {
                    toast(ApiErrorUtil.message(response));
                }
            }

            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                toast(ApiErrorUtil.throwable(t));
            }
        });
    }

    private void onUnauthorized() {
        AuthStore.clear(this);
        toast("登录已过期，请重新登录");
        startActivity(new Intent(this, LoginActivity.class));
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}

