package com.example.threadpractice.lesson;

import com.example.threadpractice.model.LessonSupport;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class Lesson01RunVsStart {

    public static void main(String[] args) throws InterruptedException {
        LessonSupport.log("=== LESSON 01: run() vs start() ===");

        Thread runThreadA = new Thread(() -> doWork("run-thread-A"), "run-thread-A");
        Thread runThreadB = new Thread(() -> doWork("run-thread-B"), "run-thread-B");

        // Phan 1: goi run().
        // Day KHONG phai la chay da luong.
        // JVM khong tao thread moi.
        // Toan bo code se chay tren main thread.
        LessonSupport.log("Phan 1: goi run(), du kien chay tuan tu tren main.");
        LessonSupport.log("status runThreadA:"+runThreadA.getState());
        LessonSupport.log("status runThreadB :"+runThreadB.getState());
        runThreadA.run();
        runThreadB.run();

        LessonSupport.log("status runThreadA:"+runThreadA.getState());
        LessonSupport.log("status runThreadB :"+runThreadB.getState());
        runThreadA.join();
        runThreadB.join();


        LessonSupport.log("status runThreadA:"+runThreadA.getState());
        LessonSupport.log("status runThreadB :"+runThreadB.getState());

        LessonSupport.log("status runThreadA:"+runThreadA.getState());
        LessonSupport.log("status runThreadB :"+runThreadB.getState());

        Thread startThreadA = new Thread(() -> doWork("start-thread-A"), "start-thread-A");
        Thread startThreadB = new Thread(() -> doWork("start-thread-B"), "start-thread-B");

        // Phan 2: goi start().
        // Luc nay JVM tao thread moi va len lich cho chung.
        // Thu tu in log co the thay doi moi lan chay.
        LessonSupport.log("Phan 2: goi start(), du kien hai thread chay xen ke.");
        startThreadA.start();
        startThreadB.start();

        // join() giup main cho cac thread con xong roi moi ket thuc.
        startThreadA.join();
        startThreadB.join();

        LessonSupport.log("=== KET THUC LESSON 01 ===");
    }

    private static void doWork(String label) {
        LessonSupport.log("Bat dau cong viec " + label);
        LessonSupport.sleepSilently(1000);
        LessonSupport.log("Ket thuc cong viec " + label);
    }
}
