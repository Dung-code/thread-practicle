package com.example.threadpractice.lesson;

import com.example.threadpractice.model.LessonSupport;

import java.util.concurrent.atomic.AtomicInteger;

public class Lesson03RaceCondition {

    private static int unsafeCounter = 0;
    private static int synchronizedCounter = 0;
    private static final AtomicInteger atomicCounter = new AtomicInteger(0);
    private static final Object LOCK = new Object();

    public static void main(String[] args) throws InterruptedException {
        LessonSupport.log("=== LESSON 03: race condition ===");
        runUnsafeCase();
        runSynchronizedCase();
        runAtomicCase();
        LessonSupport.log("=== KET THUC LESSON 03 ===");
    }

    private static void runUnsafeCase() throws InterruptedException {
        unsafeCounter = 0;
        Thread t1 = new Thread(() -> incrementUnsafe(100_000), "unsafe-1");
        Thread t2 = new Thread(() -> incrementUnsafe(100_000), "unsafe-2");

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        LessonSupport.log("Unsafe counter du kien = 200000, thuc te = " + unsafeCounter);
        LessonSupport.log("Ly do sai: counter++ gom doc gia tri, cong 1, ghi lai. Ba buoc nay khong atomic.");
    }

    private static void runSynchronizedCase() throws InterruptedException {
        synchronizedCounter = 0;
        Thread t1 = new Thread(() -> incrementWithSynchronized(100_000), "sync-1");
        Thread t2 = new Thread(() -> incrementWithSynchronized(100_000), "sync-2");

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        LessonSupport.log("Synchronized counter = " + synchronizedCounter);
    }

    private static void runAtomicCase() throws InterruptedException {
        atomicCounter.set(0);
        Thread t1 = new Thread(() -> incrementWithAtomic(100_000), "atomic-1");
        Thread t2 = new Thread(() -> incrementWithAtomic(100_000), "atomic-2");

        t1.start();
        t2.start();
        t1.join();
        t2.join();

        LessonSupport.log("Atomic counter = " + atomicCounter.get());
    }

    private static void incrementUnsafe(int times) {
        for (int i = 0; i < times; i++) {
            unsafeCounter++;
        }
    }

    private static void incrementWithSynchronized(int times) {
        for (int i = 0; i < times; i++) {
            synchronized (LOCK) {
                synchronizedCounter++;
            }
        }
    }

    private static void incrementWithAtomic(int times) {
        for (int i = 0; i < times; i++) {
            atomicCounter.incrementAndGet();
        }
    }
}
