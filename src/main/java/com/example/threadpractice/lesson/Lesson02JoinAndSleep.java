package com.example.threadpractice.lesson;

import com.example.threadpractice.model.LessonSupport;

public class Lesson02JoinAndSleep {

    public static void main(String[] args) throws InterruptedException {
        LessonSupport.log("=== LESSON 02: join() va sleep() ===");

        Object lock = new Object();

        Thread thread1 = new Thread(() -> {
            synchronized (lock) {
                LessonSupport.log("Thread 1 da vao synchronized block.");

                // sleep() chi lam thread hien tai ngu.
                // Quan trong: no KHONG nha lock.
                // Vi vay thread 2 khong the vao block nay cho toi khi thread 1 ra ngoai.
                LessonSupport.log("Thread 1 sleep 3 giay nhung van giu lock.");
                LessonSupport.sleepSilently(3000);
                LessonSupport.log("Thread 1 sap roi synchronized block.");
            }
        }, "lesson02-worker-1");

        Thread thread2 = new Thread(() -> {
            LessonSupport.sleepSilently(300);
            LessonSupport.log("Thread 2 dang co gang vao synchronized block...");
            synchronized (lock) {
                LessonSupport.log("Thread 2 da vao duoc block sau khi thread 1 nha lock.");
            }
        }, "lesson02-worker-2");

        thread1.start();
        thread2.start();

        LessonSupport.log("Main dang join() de cho 2 worker hoan tat.");
        thread1.join();
        thread2.join();

        LessonSupport.log("=== KET THUC LESSON 02 ===");
    }
}
