package com.java.multithreading.reentrantLock;

import java.util.concurrent.locks.ReentrantLock;

public class ReentrantLockDemo2 {

   private static final ReentrantLock LOCK=new ReentrantLock();
   private static int counter=0;

   public static void increment(){
       LOCK.lock();
       try {
           counter++;
       }
       finally {
           LOCK.unlock();
       }
   }
    public static void main(String[] args) throws InterruptedException {
        Thread t1=new Thread(()->{
            for(int i=0;i<10000;i++){
                increment();
            }
        });
        Thread t2=new Thread(()->{
            for(int i=0;i<10000;i++){
                increment();
            }
        });
        t1.start();
        t2.start();

        t1.join();
        t2.join();

        System.out.println("total count is "+counter);
    }
}
