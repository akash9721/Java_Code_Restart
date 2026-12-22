package com.java.multithreading.executorFramework;

import java.util.concurrent.*;

public class CallableDemo {

    public static void main(String[] args) throws ExecutionException, InterruptedException {
        Callable<Integer> areaCalculator = ()->{
            int length=5;
            int width=5;
            if (length < 0){
                throw new IllegalArgumentException("length can't be negative");
            }
            return length*width;
        };

        try(ExecutorService executor = Executors.newFixedThreadPool(1)){
            Future<Integer> futureResult = executor.submit(areaCalculator);
            System.out.println(futureResult.isDone());
            System.out.println("Calculated are "+futureResult.get());
            System.out.println(futureResult.isDone());

        }
    }
}
