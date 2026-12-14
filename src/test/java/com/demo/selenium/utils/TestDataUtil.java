package com.demo.selenium.utils;

import java.util.concurrent.atomic.AtomicInteger;

public final class TestDataUtil {

    private static final AtomicInteger COUNTER = new AtomicInteger(10);

    private TestDataUtil() {
    }

    private static String uniqueSuffix() {
        long millis = System.currentTimeMillis() % 100_000L;
        int seq = COUNTER.getAndIncrement() % 90 + 10;
        return String.format("%05d%02d", millis, seq);
    }

    /**
     * Trả về username động khớp ^[a-zA-Z0-9_]{3,20}$ (11 ký tự).
     */
    public static String uniqueUsername() {
        return "usr_" + uniqueSuffix();
    }

    public static String uniqueEmail(String username) {
        return username + "@cinema.test";
    }

    /**
     * Trả về mã suất chiếu động khớp ^[A-Z0-9-]{3,15}$ (10 ký tự).
     */
    public static String uniqueShowCode() {
        return "MV-" + uniqueSuffix();
    }
}
