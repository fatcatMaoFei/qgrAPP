package com.qiuguanru.coursenotes;

public final class AppConfig {
    // 模拟器访问本机后端：10.0.2.2
    // 真机访问本机后端：改为你的电脑局域网 IP，例如 http://192.168.1.20:8080/
    public static final String BASE_URL = "http://10.0.2.2:8080/";

    private AppConfig() {
    }
}

