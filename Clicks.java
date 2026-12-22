package com.voloshka.visuals.utils;

import java.util.ArrayDeque;

public final class Clicks {
    private static final ArrayDeque<Long> LEFT = new ArrayDeque<>(), RIGHT = new ArrayDeque<>();

    public static void record(int button) {
        ArrayDeque<Long> q = button == 0 ? LEFT : button == 1 ? RIGHT : null;
        if (q == null) return;
        prune(q);
        q.add(System.currentTimeMillis());
    }

    private static int prune(ArrayDeque<Long> q) {
        long limit = System.currentTimeMillis() - 1000;
        while (!q.isEmpty() && q.peekFirst() < limit) q.pollFirst();
        return q.size();
    }

    public static int left() { return prune(LEFT); }
    public static int right() { return prune(RIGHT); }
}
