package com.example.threadpractice.lesson;

import com.example.threadpractice.model.LessonSupport;

import java.util.concurrent.locks.LockSupport;

public class Lesson09ParkWaitYield {

    public static void main(String[] args) throws InterruptedException {
        LessonSupport.log("=== LESSON 09: park(), wait(), yield() ===");

//        waitReleasesMonitor();
//        parkDoesNotReleaseMonitor();
        yieldIsOnlyAHint();

        LessonSupport.log("=== KET THUC LESSON 09 ===");
    }

    private static void waitReleasesMonitor() throws InterruptedException {
        LessonSupport.log("Phan 1: wait() nha monitor lock.");

        Object monitor = new Object();

        Thread waitingThread = new Thread(() -> {
            synchronized (monitor) {
                LessonSupport.log("wait-thread da vao synchronized va se goi wait().");

                try {
                    // wait() yeu cau thread dang giu monitor cua object.
                    // Khi wait() duoc goi:
                    // 1. thread chuyen sang waiting/timed waiting
                    // 2. monitor lock duoc NHA ra
                    // Vi vay thread khac co the vao synchronized(monitor).
                    monitor.wait(1500);
                    LessonSupport.log("wait-thread thuc day va lay lai monitor lock.");
                } catch (InterruptedException exception) {
                    Thread.currentThread().interrupt();
                    LessonSupport.log("wait-thread bi interrupt.");
                }
            }
        }, "wait-thread");

        Thread competitor = new Thread(() -> {
            LessonSupport.sleepSilently(300);
            synchronized (monitor) {
                LessonSupport.log("competitor vao duoc monitor trong luc wait-thread dang wait().");
                monitor.notifyAll();
                LessonSupport.log("competitor goi notifyAll() roi roi monitor.");
            }
        }, "wait-competitor");

        waitingThread.start();
        competitor.start();
        waitingThread.join();
        competitor.join();
    }

    private static void parkDoesNotReleaseMonitor() throws InterruptedException {
        LessonSupport.log("Phan 2: park() KHONG nha monitor lock.");

        Object monitor = new Object();

        Thread parkedThread = new Thread(() -> {
            synchronized (monitor) {
                LessonSupport.log("park-thread dang giu monitor va se park 1.5 giay.");

                // park() / parkNanos() dung co che permit cua LockSupport.
                // Khac voi wait():
                // - khong can synchronized
                // - khong tu dong nha monitor lock dang giu
                LockSupport.parkNanos(1_500_000_000L);

                LessonSupport.log("park-thread tiep tuc va van dang nam trong synchronized.");
            }
        }, "park-thread");

        Thread competitor = new Thread(() -> {
            LessonSupport.sleepSilently(300);
            LessonSupport.log("park-competitor muon vao monitor, nhung se bi chan toi khi park-thread ra ngoai.");

            synchronized (monitor) {
                LessonSupport.log("park-competitor chi vao duoc monitor sau khi park-thread thoat synchronized.");
            }
        }, "park-competitor");

        parkedThread.start();
        competitor.start();
        parkedThread.join();
        competitor.join();
    }

    private static void yieldIsOnlyAHint() throws InterruptedException {
        LessonSupport.log("Phan 3: yield() chi la goi y cho scheduler.");

        Thread politeThread = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                LessonSupport.log("polite-thread buoc " + i + ", goi yield().");

                // yield() khong bao dam thread khac se chay ngay.
                // No khong block theo mot thoi gian cu the.
                // No cung khong nha lock.
                // Day chi la mot hint:
                // "Neu hop ly thi cho thread khac cung muc uu tien chay."
                Thread.yield();
            }
        }, "polite-thread");

        Thread normalThread = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                LessonSupport.log("normal-thread buoc " + i);
            }
        }, "normal-thread");

        politeThread.start();
        normalThread.start();
        politeThread.join();
        normalThread.join();

        LessonSupport.log("Quan sat: thu tu log co the thay doi moi lan chay, yield() khong tao cam ket scheduling.");
    }
}
