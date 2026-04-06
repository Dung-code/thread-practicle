package com.example.threadpractice.lesson;

import com.example.threadpractice.model.LessonSupport;

public class Lesson05WaitNotify {

    public static void main(String[] args) throws InterruptedException {
        LessonSupport.log("=== LESSON 05: wait() / notifyAll() ===");

        SingleItemBuffer buffer = new SingleItemBuffer();

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                buffer.put(i);
                LessonSupport.sleepSilently(500);
            }
        }, "producer");

        Thread consumer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                int value = buffer.take();
                LessonSupport.log("Consumer nhan gia tri " + value);
                LessonSupport.sleepSilently(800);
            }
        }, "consumer");

        producer.start();
        consumer.start();

        producer.join();
        consumer.join();

        LessonSupport.log("=== KET THUC LESSON 05 ===");
    }

    static class SingleItemBuffer {
        private Integer value;

        public synchronized void put(int newValue) {
            // Dung while thay vi if.
            // Khi thread thuc day, no can kiem tra lai dieu kien mot lan nua.
            while (value != null) {
                LessonSupport.log("Buffer day, producer phai cho.");
                waitSilently();
            }

            value = newValue;
            LessonSupport.log("Producer dat gia tri " + newValue + " vao buffer.");

            // notifyAll() danh thuc tat ca thread dang cho tren monitor nay.
            // Trong bai hoc, consumer se duoc danh thuc.
            notifyAll();
        }

        public synchronized int take() {
            while (value == null) {
                LessonSupport.log("Buffer rong, consumer phai cho.");
                waitSilently();
            }

            int result = value;
            value = null;
            LessonSupport.log("Consumer lay gia tri " + result + " khoi buffer.");
            notifyAll();
            return result;
        }

        private void waitSilently() {
            try {
                wait();
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                LessonSupport.log("Thread bi interrupt trong luc wait().");
            }
        }
    }
}
