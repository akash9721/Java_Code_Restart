/*

Future Interface Methods for Interviews
isDone(): A non-blocking check that instantly returns true if a task has finished, failed, or been cancelled, and false if it is still running.
get(): A blocking call that halts the current thread completely until the background task finishes and returns its final result.
get(timeout, unit): A time-bounded blocking call that waits only for a specified duration before throwing a TimeoutException to keep your system from freezing indefinitely.
cancel(mayInterruptIfRunning): Aborts a pending or active task early to save CPU cycles; passing true forcefully interrupts active execution, while false lets active work finish but discards the result.
isCancelled(): A status check that returns true only if the task was explicitly aborted via the cancel() method before it could complete normally.

*/


package com.java.multithreading.executorFramework;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class EasyFutureDemo {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        try(ExecutorService executor = Executors.newFixedThreadPool(1)){
            Future<String> cakeReceipt = executor.submit(() -> {
                Thread.sleep(100);
                return "Delecious chocklate cake";
            });

            System.out.println("Is cake baked? "+cakeReceipt.isDone());

            System.out.println("Waiting at the bakery counter...");
            String s = cakeReceipt.get();
            System.out.println("Received "+s);

            System.out.println("Is cake baked now? "+cakeReceipt.isDone());

        }
    }
}
