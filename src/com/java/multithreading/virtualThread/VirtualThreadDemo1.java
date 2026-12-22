package com.java.multithreading.virtualThread;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class VirtualThreadDemo1 {

    public static void usingFirstMethod(){
        Thread vt = Thread.startVirtualThread(() -> {
            System.out.println("Hello virtual thread");
        });
        try {
            vt.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

    }

    public static void usingSecondMethod(){
        Thread vt= Thread.ofVirtual()
                .name("virtual-thread-1")
                .start(()->{
                    System.out.println(Thread.currentThread());
                });
        try {
            vt.join();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }
    }

    public static void usingThirdMethod() {
        try(ExecutorService executor = Executors.newVirtualThreadPerTaskExecutor()){
                for(int i=1;i<=5;i++){
                    int taskId=i;
                    executor.submit(()->{
                        System.out.println("Task "+taskId+" running on "+Thread.currentThread());
                    });
                }
        }
    }
    public static void main(String[] args) {

        System.out.println("++++++++++++++++++++");
        usingFirstMethod();

        System.out.println("++++++++++++++++++++");
        usingSecondMethod();

        System.out.println("++++++++++++++++++++");
        usingThirdMethod();

    }
}
