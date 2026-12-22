package com.java.multithreading.concurrent;
import java.util.concurrent.atomic.AtomicInteger;
public class AtomicIntegerDemo {

    private static final AtomicInteger counter=new AtomicInteger(0);
    public static void main(String[] args) throws InterruptedException {
        Thread threadA=new Thread(()->{
            for(int i=1;i<=1000;i++){
                counter.incrementAndGet();
            }
        });

        Thread threadB=new Thread(()->{
            for(int i=1;i<=1000;i++){
                counter.incrementAndGet();
            }
        });

        threadA.start();
        threadB.start();

        threadA.join();
        threadB.join();

        System.out.println("final output : "+counter.get());

    }
}
