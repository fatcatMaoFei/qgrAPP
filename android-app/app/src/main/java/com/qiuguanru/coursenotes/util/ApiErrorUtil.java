package com.qiuguanru.coursenotes.util;

import org.json.JSONObject;

import retrofit2.Response;

public final class ApiErrorUtil {
    private ApiErrorUtil() {
    }

    public static String message(Response<?> response) {
        try {
            if (response.errorBody() == null) {
                return "请求失败";
            }
            String body = response.errorBody().string();
            JSONObject obj = new JSONObject(body);
            String msg = obj.optString("message", "");
            if (msg != null && !msg.isEmpty()) {
                return msg;
            }
            return "请求失败";
        } catch (Exception ignored) {
            return "请求失败";
        }
    }

    public static String throwable(Throwable t) {
        if (t == null) {
            return "网络错误";
        }
        String m = t.getMessage();
        return (m == null || m.isEmpty()) ? "网络错误" : m;
    }
}

