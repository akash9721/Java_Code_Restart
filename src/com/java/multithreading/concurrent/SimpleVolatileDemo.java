package com.java.multithreading.concurrent;

public class SimpleVolatileDemo {

    private static volatile boolean GreenSignal=false;
    public static void main(String[] args) throws InterruptedException {

        Thread th = new Thread(()->{
            System.out.println(Thread.currentThread().getName()+" signal is Red");
            System.out.println(Thread.currentThread().getName()+" waiting for green signal");
            while(!SimpleVolatileDemo.GreenSignal){

            }
            System.out.println(Thread.currentThread().getName()+" Green light detected! I can go!");
        });

        th.start();

        Thread.sleep(8000);

        System.out.println(Thread.currentThread().getName()+" Flipping the switch to Green...");
        SimpleVolatileDemo.GreenSignal=true;

        th.join();
    }
}
