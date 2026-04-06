package com.example.threadpractice.lesson;

import com.example.threadpractice.model.LessonSupport;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Semaphore;

public class Lesson08Synchronizers {

    public static void main(String[] args) throws InterruptedException {
        LessonSupport.log("=== LESSON 08: CountDownLatch va Semaphore ===");
        countDownLatchDemo();
        semaphoreDemo();
        LessonSupport.log("=== KET THUC LESSON 08 ===");
    }

    private static void countDownLatchDemo() throws InterruptedException {
        LessonSupport.log("Phan 1: CountDownLatch.");
        CountDownLatch latch = new CountDownLatch(3);

        for (int i = 1; i <= 3; i++) {
            int workerId = i;
            new Thread(() -> {
                LessonSupport.log("Worker " + workerId + " dang xu ly.");
                LessonSupport.sleepSilently(500L * workerId);
                LessonSupport.log("Worker " + workerId + " da xong, goi countDown().");
                latch.countDown();
            }, "latch-" + i).start();
        }

        LessonSupport.log("Main await() cho toi khi count ve 0.");
        latch.await();
        LessonSupport.log("Tat ca worker o phan CountDownLatch da xong.");
    }

    private static void semaphoreDemo() throws InterruptedException {
        LessonSupport.log("Phan 2: Semaphore.");
        Semaphore semaphore = new Semaphore(2);
        CountDownLatch doneSignal = new CountDownLatch(5);

        for (int i = 1; i <= 5; i++) {
            int workerId = i;
            new Thread(() -> {
                try {
                    LessonSupport.log("Worker " + workerId + " dang doi permit.");
                    semaphore.acquire();
                    LessonSupport.log("Worker " + workerId + " da vao critical section.");
                    LessonSupport.sleepSilently(1200);
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    LessonSupport.log("Worker " + workerId + " bi interrupt.");
                } finally {
                    semaphore.release();
                    LessonSupport.log("Worker " + workerId + " da roi critical section.");
                    doneSignal.countDown();
                }
            }, "semaphore-" + i).start();
        }

        doneSignal.await();
        LessonSupport.log("Tat ca worker o phan Semaphore da xong.");
    }
}
