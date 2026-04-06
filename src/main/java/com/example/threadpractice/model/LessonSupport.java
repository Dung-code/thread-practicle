package com.example.threadpractice.model;

import java.time.LocalTime;

public final class LessonSupport {

    private LessonSupport() {
    }

    public static void log(String message) {
        System.out.printf("[%s][%s] %s%n",
                LocalTime.now(),
                Thread.currentThread().getName(),
                message);
    }

    public static void sleepSilently(long millis) {
        try {
            Thread.sleep(millis);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            log("Bi interrupt trong luc sleep, da dat lai co interrupt.");
        }
    }
}
