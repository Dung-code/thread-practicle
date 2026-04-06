package com.example.threadpractice.service;

import com.example.threadpractice.model.Counter;
import lombok.extern.slf4j.Slf4j;

@Slf4j
public class ThreadStateService {
    public static void main(String[] args) throws InterruptedException {
        // Bai hoc quan trong nhat khi hoc Thread:
        // - new Thread(...) chi moi TAO DOI TUONG Thread.
        // - thread.start() moi thuc su yeu cau JVM tao luong thuc thi moi.
        // - thread.run() chi la mot method binh thuong, chay tren thread hien tai.
        Thread t1 = new Thread(() -> Counter.work("thread 1"), "worker-1");
        Thread t2 = new Thread(() -> Counter.work("thread 2"), "worker-2");

        log.info("main bat dau tren thread {}", Thread.currentThread().getName());

        // Thu nghiem 1:
        // Neu goi run() thi tat ca van chay tren main thread.
        // Khi thread 2 sleep 3 giay, main bi dung lai.
        // Sau do thread 1 moi duoc chay.
        t2.run();
        t1.run();

        // Thu nghiem 2:
        // Comment 2 dong run() ben tren va mo 4 dong ben duoi de thay su khac biet.
        // t1.start();
        // t2.start();
        // t1.join();
        // t2.join();

        log.info("main ket thuc tren thread {}", Thread.currentThread().getName());
    }
}
