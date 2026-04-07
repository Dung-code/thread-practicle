package com.example.threadpractice.lesson;

public class ThreadCourseGuide {

    public static void main(String[] args) {
        System.out.println("""
                Thread course guide:
                1. Lesson01RunVsStart       -> Nen tang: run() vs start()
                2. Lesson02JoinAndSleep     -> join(), sleep(), lock
                3. Lesson03RaceCondition    -> race condition, synchronized, AtomicInteger
                4. Lesson04VolatileStop     -> visibility voi volatile
                5. Lesson05WaitNotify       -> giao tiep giua thread
                6. Lesson06DeadlockDemo     -> deadlock va lock ordering
                7. Lesson07ExecutorServiceDemo -> thread pool va Future
                8. Lesson08Synchronizers    -> CountDownLatch va Semaphore
                9. Lesson09ParkWaitYield    -> park(), wait(), yield() nang cao

                Cach hoc:
                - Chay tung bai mot.
                - Doc comment truoc khi chay.
                - Du doan output truoc.
                - Chay lai nhieu lan, nhat la bai race condition.
                """);
    }
}
