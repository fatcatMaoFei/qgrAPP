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
import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.data.AuthStore;
import com.qiuguanru.coursenotes.model.Course;
import com.qiuguanru.coursenotes.network.ApiClient;
import com.qiuguanru.coursenotes.ui.adapter.CourseAdapter;
import com.qiuguanru.coursenotes.util.ApiErrorUtil;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourseListActivity extends AppCompatActivity {
    private CourseAdapter adapter;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_list);

        RecyclerView rv = findViewById(R.id.rvCourses);
        rv.setLayoutManager(new LinearLayoutManager(this));

        adapter = new CourseAdapter(new CourseAdapter.Listener() {
            @Override
            public void onClick(Course course) {
                Intent it = new Intent(CourseListActivity.this, NoteListActivity.class);
                it.putExtra("courseId", course.id);
                it.putExtra("courseName", course.name);
                startActivity(it);
            }

            @Override
            public void onLongClick(Course course) {
                showCourseMenu(course);
            }
        });
        rv.setAdapter(adapter);

        MaterialButton btnSearch = findViewById(R.id.btnSearch);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);
        FloatingActionButton fabAdd = findViewById(R.id.fabAdd);

        btnSearch.setOnClickListener(v -> startActivity(new Intent(this, SearchActivity.class)));
        btnLogout.setOnClickListener(v -> {
            AuthStore.clear(this);
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
        fabAdd.setOnClickListener(v -> startActivity(new Intent(this, CourseEditActivity.class)));
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadCourses();
    }

    private void loadCourses() {
        ApiClient.api(this).listCourses().enqueue(new Callback<List<Course>>() {
            @Override
            public void onResponse(Call<List<Course>> call, Response<List<Course>> response) {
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
            public void onFailure(Call<List<Course>> call, Throwable t) {
                toast(ApiErrorUtil.throwable(t));
            }
        });
    }

    private void showCourseMenu(Course course) {
        String[] items = new String[]{"编辑", "删除"};
        new AlertDialog.Builder(this)
                .setTitle(course.name)
                .setItems(items, (dialog, which) -> {
                    if (which == 0) {
                        Intent it = new Intent(this, CourseEditActivity.class);
                        it.putExtra("courseId", course.id);
                        it.putExtra("name", course.name);
                        it.putExtra("semester", course.semester);
                        it.putExtra("classTime", course.classTime);
                        startActivity(it);
                    } else if (which == 1) {
                        confirmDelete(course);
                    }
                })
                .show();
    }

    private void confirmDelete(Course course) {
        new AlertDialog.Builder(this)
                .setTitle("删除课程")
                .setMessage("确认删除该课程？将同时删除课程下的笔记。")
                .setPositiveButton("删除", (d, w) -> deleteCourse(course.id))
                .setNegativeButton("取消", null)
                .show();
    }

    private void deleteCourse(long courseId) {
        ApiClient.api(this).deleteCourse(courseId).enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.code() == 401) {
                    onUnauthorized();
                    return;
                }
                if (response.isSuccessful()) {
                    toast("已删除");
                    loadCourses();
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

