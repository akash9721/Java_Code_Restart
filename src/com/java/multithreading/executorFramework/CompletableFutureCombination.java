package com.java.multithreading.executorFramework;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

public class CompletableFutureCombination {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        CompletableFuture<Double> fetchPrice = CompletableFuture.supplyAsync(() -> 100.0);
        CompletableFuture<Double> fetchDiscount = CompletableFuture.supplyAsync(() -> 15.0);

        CompletableFuture<Void> finalResult=fetchPrice.thenCombine(fetchDiscount,(price,discount)->price-discount)
                .thenAccept(result-> System.out.println("Final Calculated Price: $"+result));

    }
}
