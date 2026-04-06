package com.example.threadpractice.lesson;

import com.example.threadpractice.model.LessonSupport;

public class Lesson04VolatileStop {

    // volatile bao dam khi mot thread sua running,
    // thread khac se thay gia tri moi som hon va on dinh hon.
    private static volatile boolean running = true;

    public static void main(String[] args) throws InterruptedException {
        LessonSupport.log("=== LESSON 04: volatile stop flag ===");

        Thread worker = new Thread(() -> {
            long loopCounter = 0;

            // Worker lap lien tuc cho toi khi running = false.
            while (running) {
                loopCounter++;

                // In theo nhat ky thua de tranh log qua nhieu.
                if (loopCounter % 10_000_000 == 0) {
                    LessonSupport.log("Worker van dang chay, loopCounter = " + loopCounter);
                }
            }

            LessonSupport.log("Worker da nhin thay running = false va dung lai.");
        }, "volatile-worker");

        worker.start();

        LessonSupport.sleepSilently(1500);
        LessonSupport.log("Main doi running = false de yeu cau worker dung.");
        running = false;

        worker.join();
        LessonSupport.log("=== KET THUC LESSON 04 ===");
    }
}
