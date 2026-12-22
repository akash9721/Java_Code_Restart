package com.java.multithreading.executorFramework;

import java.util.concurrent.CompletableFuture;

public class CompletableFutureChainingDemo {
    public static void main(String[] args) {
        CompletableFuture<Void> completableFuture =
                CompletableFuture.supplyAsync(()->10)
                        .thenApply(data->data+10)
                        .thenAccept(output-> System.out.println(output));

        CompletableFuture<Void> completableFuture1 =
                CompletableFuture.supplyAsync(()->10)
                        .thenApply(data->data+10)
                        .thenApply(midOutput->midOutput*2)
                        .thenAccept(output-> System.out.println(output))
                        .thenRun(()-> System.out.println("Done"));
    }
}
