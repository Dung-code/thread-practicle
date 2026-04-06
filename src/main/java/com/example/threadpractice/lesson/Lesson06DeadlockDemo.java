package com.example.threadpractice.lesson;

import com.example.threadpractice.model.LessonSupport;

public class Lesson06DeadlockDemo {

    public static void main(String[] args) throws InterruptedException {
        LessonSupport.log("=== LESSON 06: deadlock demo ===");
        LessonSupport.log("Day la bai hoc co chu y. Neu mo phan deadlockThatHangs() chuong trinh co the treo.");

        safeLockOrdering();

        // Mo dong duoi de tu quan sat deadlock.
        // deadlockThatHangs();

        LessonSupport.log("=== KET THUC LESSON 06 ===");
    }

    private static void safeLockOrdering() throws InterruptedException {
        Object lockA = new Object();
        Object lockB = new Object();

        Runnable job = () -> {
            synchronized (lockA) {
                LessonSupport.log("Dang giu lockA, chuan bi lay lockB.");
                LessonSupport.sleepSilently(200);
                synchronized (lockB) {
                    LessonSupport.log("Da lay duoc ca lockA va lockB.");
                }
            }
        };

        Thread t1 = new Thread(job, "safe-1");
        Thread t2 = new Thread(job, "safe-2");

        t1.start();
        t2.start();
        t1.join();
        t2.join();
    }

    private static void deadlockThatHangs() {
        Object lockA = new Object();
        Object lockB = new Object();

        Thread t1 = new Thread(() -> {
            synchronized (lockA) {
                LessonSupport.log("t1 dang giu lockA va doi lockB.");
                LessonSupport.sleepSilently(300);
                synchronized (lockB) {
                    LessonSupport.log("t1 lay duoc lockB.");
                }
            }
        }, "deadlock-1");

        Thread t2 = new Thread(() -> {
            synchronized (lockB) {
                LessonSupport.log("t2 dang giu lockB va doi lockA.");
                LessonSupport.sleepSilently(300);
                synchronized (lockA) {
                    LessonSupport.log("t2 lay duoc lockA.");
                }
            }
        }, "deadlock-2");

        t1.start();
        t2.start();
    }
}
