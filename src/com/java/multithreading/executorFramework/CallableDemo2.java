package com.java.multithreading.executorFramework;

import java.util.concurrent.*;

public class CallableDemo2 {

    public static void main(String[] args) throws ExecutionException, InterruptedException {

        try(ExecutorService executor= Executors.newFixedThreadPool(1)) {
            Callable<Integer> calculateArea=()->{
                int length=10;
                int width=20;
                if(width<0){
                    throw new IllegalArgumentException("length can't be negative");
                }
                return length*width;

            };

            Future<Integer> res = executor.submit(calculateArea);
            System.out.println(res.get());
        }
    }
}
