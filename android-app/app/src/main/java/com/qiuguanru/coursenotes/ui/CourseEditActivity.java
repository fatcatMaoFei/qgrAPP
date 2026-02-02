package com.qiuguanru.coursenotes.ui;

import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.qiuguanru.coursenotes.R;
import com.qiuguanru.coursenotes.data.AuthStore;
import com.qiuguanru.coursenotes.model.Course;
import com.qiuguanru.coursenotes.model.CourseCreateRequest;
import com.qiuguanru.coursenotes.model.CourseUpdateRequest;
import com.qiuguanru.coursenotes.network.ApiClient;
import com.qiuguanru.coursenotes.util.ApiErrorUtil;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class CourseEditActivity extends AppCompatActivity {
    private long courseId = -1;
    private TextInputEditText etName;
    private TextInputEditText etSemester;
    private TextInputEditText etClassTime;
    private MaterialButton btnSave;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_course_edit);

        TextView tvTitle = findViewById(R.id.tvTitle);
        etName = findViewById(R.id.etName);
        etSemester = findViewById(R.id.etSemester);
        etClassTime = findViewById(R.id.etClassTime);
        btnSave = findViewById(R.id.btnSave);

        courseId = getIntent().getLongExtra("courseId", -1);
        if (courseId > 0) {
            tvTitle.setText("编辑课程");
            etName.setText(getIntent().getStringExtra("name"));
            etSemester.setText(getIntent().getStringExtra("semester"));
            etClassTime.setText(getIntent().getStringExtra("classTime"));
        } else {
            tvTitle.setText("添加课程");
        }

        btnSave.setOnClickListener(v -> save());
    }

    private void save() {
        String name = etName.getText() == null ? "" : etName.getText().toString().trim();
        String semester = etSemester.getText() == null ? "" : etSemester.getText().toString().trim();
        String classTime = etClassTime.getText() == null ? "" : etClassTime.getText().toString().trim();
        if (name.isEmpty()) {
            toast("课程名称不能为空");
            return;
        }

        btnSave.setEnabled(false);
        if (courseId > 0) {
            ApiClient.api(this).updateCourse(courseId, new CourseUpdateRequest(name, emptyToNull(semester), emptyToNull(classTime)))
                    .enqueue(new Callback<Course>() {
                        @Override
                        public void onResponse(Call<Course> call, Response<Course> response) {
                            btnSave.setEnabled(true);
                            if (response.code() == 401) {
                                onUnauthorized();
                                return;
                            }
                            if (response.isSuccessful()) {
                                toast("已保存");
                                finish();
                            } else {
                                toast(ApiErrorUtil.message(response));
                            }
                        }

                        @Override
                        public void onFailure(Call<Course> call, Throwable t) {
                            btnSave.setEnabled(true);
                            toast(ApiErrorUtil.throwable(t));
                        }
                    });
        } else {
            ApiClient.api(this).createCourse(new CourseCreateRequest(name, emptyToNull(semester), emptyToNull(classTime)))
                    .enqueue(new Callback<Course>() {
                        @Override
                        public void onResponse(Call<Course> call, Response<Course> response) {
                            btnSave.setEnabled(true);
                            if (response.code() == 401) {
                                onUnauthorized();
                                return;
                            }
                            if (response.isSuccessful()) {
                                toast("已创建");
                                finish();
                            } else {
                                toast(ApiErrorUtil.message(response));
                            }
                        }

                        @Override
                        public void onFailure(Call<Course> call, Throwable t) {
                            btnSave.setEnabled(true);
                            toast(ApiErrorUtil.throwable(t));
                        }
                    });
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
        finish();
    }

    private void toast(String msg) {
        Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
    }
}

