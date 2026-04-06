package com.example.threadpractice.model;

import lombok.Synchronized;

public class Counter {

    public static void work(String name){
        try{
            System.out.println("Thread "+name +"in progress in 3s");
            Thread.sleep(3000);
        }catch (Exception e){
            e.printStackTrace();
        }
    }
}
