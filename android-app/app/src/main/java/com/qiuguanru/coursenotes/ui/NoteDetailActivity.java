package com.qiuguanru.coursenotes.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.qiuguanru.coursenotes.AppConfig;
import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.data.AuthStore;
import com.qiuguanru.coursenotes.model.Media;
import com.qiuguanru.coursenotes.model.Note;
import com.qiuguanru.coursenotes.network.ApiClient;
import com.qiuguanru.coursenotes.ui.adapter.MediaAdapter;
import com.qiuguanru.coursenotes.util.ApiErrorUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NoteDetailActivity extends AppCompatActivity {
    private long noteId;
    private TextView tvTitle;
    private TextView tvContent;
    private MediaAdapter mediaAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_detail);

        noteId = getIntent().getLongExtra("noteId", -1);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        tvTitle = findViewById(R.id.tvTitle);
        tvContent = findViewById(R.id.tvContent);

        RecyclerView rv = findViewById(R.id.rvMedia);
        rv.setLayoutManager(new LinearLayoutManager(this));
        mediaAdapter = new MediaAdapter(new MediaAdapter.Listener() {
            @Override
            public void onOpen(Media media) {
                openAttachment(media);
            }

            @Override
            public void onDelete(Media media) {
                // readOnly
            }
        }, true);
        rv.setAdapter(mediaAdapter);
    }

    @Override
    protected void onResume() {
        super.onResume();
        load();
    }

    private void load() {
        ApiClient.api(this).getNote(noteId).enqueue(new Callback<Note>() {
            @Override
            public void onResponse(Call<Note> call, Response<Note> response) {
                if (response.code() == 401) {
                    onUnauthorized();
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    Note n = response.body();
                    tvTitle.setText(n.title == null ? "" : n.title);
                    tvContent.setText(n.content == null ? "" : n.content);
                    mediaAdapter.setItems(n.media);
                } else {
                    toast(ApiErrorUtil.message(response));
                }
            }

            @Override
            public void onFailure(Call<Note> call, Throwable t) {
                toast(ApiErrorUtil.throwable(t));
            }
        });
    }

    private void openAttachment(Media media) {
        if (media == null || media.url == null || media.url.isEmpty()) {
            return;
        }
        String path = media.url.startsWith("/") ? media.url.substring(1) : media.url;
        Uri uri = Uri.parse(AppConfig.BASE_URL + path);
        Intent it = new Intent(Intent.ACTION_VIEW);
        it.setData(uri);
        try {
            startActivity(it);
        } catch (Exception e) {
            toast("无法打开该文件");
        }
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

