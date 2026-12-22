package com.java.multithreading.reentrantLock;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class SynchronizedDemo {
    private static final Object lock=new Object();

    public static void main(String[] args) {
        Runnable task = ()->{
            synchronized (lock){
                for(int i=1;i<=3;i++){
                    System.out.println(Thread.currentThread().getName()+" "+i);
                }
            }
        };

        //try with resource dont need to manually close
            try(ExecutorService executor= Executors.newFixedThreadPool(4)){
                executor.submit(task);
                executor.submit(task);
                executor.submit(task);
                executor.submit(task);
            }
        }
    }
