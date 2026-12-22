package com.java.multithreading.executorFramework;

import java.util.concurrent.CompletableFuture;

public class CompletableFutureExample {
    public static void main(String[] args) {
        // Starts an asynchronous pipeline on a background thread.

        CompletableFuture<Void> orderHistory = CompletableFuture.supplyAsync(()->{   //take supplier<T> takes no argument and produce output
                    // LOGIC: Simulates the initial step of starting an order.
                    System.out.println("Order initiated");
                    return "ORD190926"; // Passes this String to the next stage.
                })
                // LOGIC: Transforms the incoming order ID into a payment status string.
                .thenApply(orderId->{     //Function<T,R> take an input give an output
                    System.out.println("order confirmed");
                    return "with order ID "+orderId+" PAID"; // Passes status to the next stage.
                })
                // LOGIC: Consumes the final status string and prints it. Ends the return pipeline (Void).
                .thenAccept(status->{        //Consumer<T> take one input T give no output void
                    System.out.println("order placed "+status);
                });

        // LOGIC: Attaches a final side-effect action that runs automatically when 'orderHistory' completes.
        orderHistory.thenRun(()->{   //Runnable take no input gives no output void
            System.out.println("order placed successfully");
        });

        // FIX: Keeps the main thread alive long enough for background threads to print outputs
        orderHistory.join();
    }
}
