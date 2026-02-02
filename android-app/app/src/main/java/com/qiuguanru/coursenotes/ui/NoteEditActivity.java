package com.qiuguanru.coursenotes.ui;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.qiuguanru.coursenotes.AppConfig;
import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.data.AuthStore;
import com.qiuguanru.coursenotes.model.Media;
import com.qiuguanru.coursenotes.model.Note;
import com.qiuguanru.coursenotes.model.NoteCreateRequest;
import com.qiuguanru.coursenotes.model.NoteUpdateRequest;
import com.qiuguanru.coursenotes.network.ApiClient;
import com.qiuguanru.coursenotes.ui.adapter.MediaAdapter;
import com.qiuguanru.coursenotes.util.ApiErrorUtil;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.List;

import okhttp3.MultipartBody;
import okhttp3.RequestBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class NoteEditActivity extends AppCompatActivity {
    private static final int REQ_PICK_FILE = 1001;

    private long courseId;
    private long noteId;

    private TextInputEditText etTitle;
    private TextInputEditText etContent;
    private MaterialButton btnSave;
    private MaterialButton btnAddAttachment;
    private MediaAdapter mediaAdapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_note_edit);

        courseId = getIntent().getLongExtra("courseId", -1);
        noteId = getIntent().getLongExtra("noteId", -1);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        TextView tvTitle = findViewById(R.id.tvTitle);
        tvTitle.setText(noteId > 0 ? "编辑笔记" : "添加笔记");

        etTitle = findViewById(R.id.etTitle);
        etContent = findViewById(R.id.etContent);
        btnSave = findViewById(R.id.btnSave);
        btnAddAttachment = findViewById(R.id.btnAddAttachment);

        RecyclerView rvMedia = findViewById(R.id.rvMedia);
        rvMedia.setLayoutManager(new LinearLayoutManager(this));
        mediaAdapter = new MediaAdapter(new MediaAdapter.Listener() {
            @Override
            public void onOpen(Media media) {
                openAttachment(media);
            }

            @Override
            public void onDelete(Media media) {
                confirmDeleteMedia(media);
            }
        }, false);
        rvMedia.setAdapter(mediaAdapter);

        btnSave.setOnClickListener(v -> saveNote());
        btnAddAttachment.setOnClickListener(v -> {
            if (noteId <= 0) {
                toast("请先保存笔记，再上传附件");
                return;
            }
            pickFile();
        });

        if (noteId > 0) {
            loadNote();
        }
    }

    private void loadNote() {
        ApiClient.api(this).getNote(noteId).enqueue(new Callback<Note>() {
            @Override
            public void onResponse(Call<Note> call, Response<Note> response) {
                if (response.code() == 401) {
                    onUnauthorized();
                    return;
                }
                if (response.isSuccessful() && response.body() != null) {
                    Note n = response.body();
                    etTitle.setText(n.title);
                    etContent.setText(n.content);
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

    private void saveNote() {
        String title = etTitle.getText() == null ? "" : etTitle.getText().toString().trim();
        String content = etContent.getText() == null ? "" : etContent.getText().toString();

        if (title.isEmpty()) {
            toast("标题不能为空");
            return;
        }

        btnSave.setEnabled(false);
        if (noteId > 0) {
            ApiClient.api(this).updateNote(noteId, new NoteUpdateRequest(title, emptyToNull(content))).enqueue(new Callback<Note>() {
                @Override
                public void onResponse(Call<Note> call, Response<Note> response) {
                    btnSave.setEnabled(true);
                    if (response.code() == 401) {
                        onUnauthorized();
                        return;
                    }
                    if (response.isSuccessful() && response.body() != null) {
                        toast("已保存");
                        Note n = response.body();
                        mediaAdapter.setItems(n.media);
                    } else {
                        toast(ApiErrorUtil.message(response));
                    }
                }

                @Override
                public void onFailure(Call<Note> call, Throwable t) {
                    btnSave.setEnabled(true);
                    toast(ApiErrorUtil.throwable(t));
                }
            });
        } else {
            ApiClient.api(this).createNote(courseId, new NoteCreateRequest(title, emptyToNull(content))).enqueue(new Callback<Note>() {
                @Override
                public void onResponse(Call<Note> call, Response<Note> response) {
                    btnSave.setEnabled(true);
                    if (response.code() == 401) {
                        onUnauthorized();
                        return;
                    }
                    if (response.isSuccessful() && response.body() != null) {
                        Note n = response.body();
                        noteId = n.id;
                        toast("已创建，可继续上传附件");
                        loadNote();
                    } else {
                        toast(ApiErrorUtil.message(response));
                    }
                }

                @Override
                public void onFailure(Call<Note> call, Throwable t) {
                    btnSave.setEnabled(true);
                    toast(ApiErrorUtil.throwable(t));
                }
            });
        }
    }

    private void pickFile() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("*/*");
        intent.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"image/*", "application/pdf", "video/*"});
        startActivityForResult(intent, REQ_PICK_FILE);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_PICK_FILE && resultCode == RESULT_OK && data != null) {
            Uri uri = data.getData();
            if (uri != null) {
                upload(uri);
            }
        }
    }

    private void upload(Uri uri) {
        String mime = getContentResolver().getType(uri);
        String fileName = getDisplayName(uri);
        if (fileName == null || fileName.isEmpty()) {
            fileName = "file";
        }

        byte[] bytes;
        try {
            bytes = readAllBytes(uri);
        } catch (IOException e) {
            toast("读取文件失败");
            return;
        }

        RequestBody rb = RequestBody.create(mime == null ? null : okhttp3.MediaType.parse(mime), bytes);
        MultipartBody.Part part = MultipartBody.Part.createFormData("file", fileName, rb);

        btnAddAttachment.setEnabled(false);
        ApiClient.api(this).uploadMedia(noteId, part).enqueue(new Callback<com.qiuguanru.coursenotes.model.Media>() {
            @Override
            public void onResponse(Call<com.qiuguanru.coursenotes.model.Media> call, Response<com.qiuguanru.coursenotes.model.Media> response) {
                btnAddAttachment.setEnabled(true);
                if (response.code() == 401) {
                    onUnauthorized();
                    return;
                }
                if (response.isSuccessful()) {
                    toast("上传成功");
                    loadNote();
                } else {
                    toast(ApiErrorUtil.message(response));
                }
            }

            @Override
            public void onFailure(Call<com.qiuguanru.coursenotes.model.Media> call, Throwable t) {
                btnAddAttachment.setEnabled(true);
                toast(ApiErrorUtil.throwable(t));
            }
        });
    }

    private void confirmDeleteMedia(Media media) {
        new AlertDialog.Builder(this)
                .setTitle("删除附件")
                .setMessage("确认删除该附件？")
                .setPositiveButton("删除", (d, w) -> deleteMedia(media.id))
                .setNegativeButton("取消", null)
                .show();
    }

    private void deleteMedia(long mediaId) {
        ApiClient.api(this).deleteMedia(mediaId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.code() == 401) {
                    onUnauthorized();
                    return;
                }
                if (response.isSuccessful()) {
                    toast("已删除");
                    loadNote();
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

    private String getDisplayName(Uri uri) {
        Cursor cursor = null;
        try {
            cursor = getContentResolver().query(uri, null, null, null, null);
            if (cursor != null && cursor.moveToFirst()) {
                int idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (idx >= 0) {
                    return cursor.getString(idx);
                }
            }
        } catch (Exception ignored) {
        } finally {
            if (cursor != null) cursor.close();
        }
        return null;
    }

    private static byte[] readAllBytes(Uri uri, InputStream in) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = in.read(buf)) >= 0) {
            out.write(buf, 0, n);
        }
        return out.toByteArray();
    }

    private byte[] readAllBytes(Uri uri) throws IOException {
        InputStream in = getContentResolver().openInputStream(uri);
        if (in == null) {
            throw new IOException("null input stream");
        }
        try {
            return readAllBytes(uri, in);
        } finally {
            try {
                in.close();
            } catch (Exception ignored) {
            }
        }
    }

    private static String emptyToNull(String s) {
        if (s == null) return null;
        String t = s.trim();
        return t.isEmpty() ? null : t;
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
