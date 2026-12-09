package com.utils;

import java.util.concurrent.ConcurrentHashMap;

import javax.servlet.http.HttpServletRequest;

/**
 * 登录失败锁定：同一来源 IP + 用户名连续失败 5 次后锁定 15 分钟。
 * 单体部署用内存计数即可；多实例部署时应换成共享存储。
 */
public class LoginGuard {

    private static final int MAX_FAILURES = 5;
    private static final long LOCK_MILLIS = 15 * 60 * 1000L;

    private static class State {
        int failures;
        long lockUntil;
    }

    private static final ConcurrentHashMap<String, State> STATES = new ConcurrentHashMap<>();

    private static String clientIp(HttpServletRequest request) {
        if (request == null) {
            return "unknown";
        }
        String forwarded = request.getHeader("X-Forwarded-For");
        if (forwarded != null && !forwarded.trim().isEmpty()) {
            return forwarded.split(",")[0].trim();
        }
        String realIp = request.getHeader("X-Real-IP");
        if (realIp != null && !realIp.trim().isEmpty()) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    private static String key(String username, HttpServletRequest request) {
        String name = username == null ? "" : username.trim().toLowerCase();
        return clientIp(request) + "|" + name;
    }

    public static boolean isLocked(String username, HttpServletRequest request) {
        State state = STATES.get(key(username, request));
        return state != null && System.currentTimeMillis() < state.lockUntil;
    }

    public static void recordFailure(String username, HttpServletRequest request) {
        State state = STATES.computeIfAbsent(key(username, request), k -> new State());
        synchronized (state) {
            long now = System.currentTimeMillis();
            if (now < state.lockUntil) {
                return;
            }
            if (state.lockUntil != 0) {
                // 锁定已到期：清零计数重新开始
                state.lockUntil = 0;
                state.failures = 0;
            }
            state.failures++;
            if (state.failures >= MAX_FAILURES) {
                state.lockUntil = now + LOCK_MILLIS;
                state.failures = 0;
            }
        }
    }

    public static void recordSuccess(String username, HttpServletRequest request) {
        STATES.remove(key(username, request));
    }

    /** 仅供测试清理用 */
    static void clearAll() {
        STATES.clear();
    }
}
