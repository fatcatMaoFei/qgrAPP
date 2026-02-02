package com.qiuguanru.coursenotes.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.data.AuthStore;
import com.qiuguanru.coursenotes.model.SearchResult;
import com.qiuguanru.coursenotes.network.ApiClient;
import com.qiuguanru.coursenotes.ui.adapter.SearchResultAdapter;
import com.qiuguanru.coursenotes.util.ApiErrorUtil;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class SearchActivity extends AppCompatActivity {
    private TextInputEditText etSearch;
    private SearchResultAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        MaterialButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        etSearch = findViewById(R.id.etSearch);
        MaterialButton btnSearch = findViewById(R.id.btnSearch);
        btnSearch.setOnClickListener(v -> search());

        RecyclerView rv = findViewById(R.id.rvResults);
        rv.setLayoutManager(new LinearLayoutManager(this));
        adapter = new SearchResultAdapter(result -> {
            Intent it = new Intent(SearchActivity.this, NoteDetailActivity.class);
            it.putExtra("noteId", result.noteId);
            startActivity(it);
        });
        rv.setAdapter(adapter);
    }

    private void search() {
        String q = etSearch.getText() == null ? "" : etSearch.getText().toString().trim();
        ApiClient.api(this).searchGlobal(q).enqueue(new Callback<List<SearchResult>>() {
            @Override
            public void onResponse(Call<List<SearchResult>> call, Response<List<SearchResult>> response) {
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
            public void onFailure(Call<List<SearchResult>> call, Throwable t) {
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

