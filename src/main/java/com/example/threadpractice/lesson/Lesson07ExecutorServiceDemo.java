package com.example.threadpractice.lesson;

import com.example.threadpractice.model.LessonSupport;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

public class Lesson07ExecutorServiceDemo {

    public static void main(String[] args) throws InterruptedException, ExecutionException {
        LessonSupport.log("=== LESSON 07: ExecutorService ===");

        // Fixed thread pool = tai su dung mot so luong thread co dinh.
        // Day la cach phu hop hon viec tao qua nhieu Thread thu cong.
        ExecutorService executorService = Executors.newFixedThreadPool(3);

        List<Callable<String>> tasks = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            int taskId = i;
            tasks.add(() -> {
                LessonSupport.log("Bat dau task " + taskId);
                LessonSupport.sleepSilently(1000);
                return "Ket qua cua task " + taskId;
            });
        }

        List<Future<String>> futures = executorService.invokeAll(tasks);

        for (Future<String> future : futures) {
            // future.get() se cho cho toi khi task tuong ung co ket qua.
            LessonSupport.log(future.get());
        }

        executorService.shutdown();

        if (!executorService.awaitTermination(5, TimeUnit.SECONDS)) {
            LessonSupport.log("Pool chua dung kip, goi shutdownNow().");
            executorService.shutdownNow();
        }

        LessonSupport.log("=== KET THUC LESSON 07 ===");
    }
}
