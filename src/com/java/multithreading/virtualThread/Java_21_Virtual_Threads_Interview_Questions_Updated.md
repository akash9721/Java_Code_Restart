# Java 21 Virtual Threads -- Top 12 Interview Questions with Detailed Answers

> **Revision notes:** Questions are arranged in interview sequence, from
> thread fundamentals to JVM internals, Carrier Threads,
> Mounting/Unmounting, Parking, Pinning, and Spring Boot use cases.

The answers are written in interview explanation style, with bullet
points, examples, execution flows, and a quick revision section.

------------------------------------------------------------------------

## Q1. What is a Thread in Java, and how does it work internally?

### Answer

-   A Thread is the smallest unit of execution within a process.
-   Java supports multithreading, which allows multiple tasks to execute
    concurrently within the same application.
-   When we create a Java thread, the JVM manages it and coordinates
    with the Operating System for execution.
-   In traditional Java threading, a Java Platform Thread is backed by a
    native OS thread.

### Understand the architecture

1.  **JVM:** Creates and manages Java threads.
2.  **Operating System:** Schedules native OS threads.
3.  **CPU:** Executes the instructions on available CPU cores.

### Example

``` java
public class ThreadDemo {

    public static void main(String[] args) {

        Thread t1 = new Thread(() -> {
            System.out.println("Thread 1 running");
        });

        Thread t2 = new Thread(() -> {
            System.out.println("Thread 2 running");
        });

        t1.start();
        t2.start();
    }
}
```

### What happens internally?

-   JVM creates two Platform Threads.
-   Each Platform Thread is associated with a native OS thread.
-   OS schedules these threads on available CPU cores.
-   Both threads execute concurrently.
-   The output order is not guaranteed because thread scheduling is
    controlled by the OS.

------------------------------------------------------------------------

## Q2. What are Platform Threads, and what problems do they have?

### Answer

-   Platform Threads are traditional Java threads.
-   Each Platform Thread is backed by an OS thread.
-   The OS is responsible for scheduling these native threads.
-   Each OS thread requires native resources, including a native stack.

### Problems with Platform Threads

1.  **Memory consumption:** Each OS thread requires native memory for
    its stack and other resources.
2.  **Thread creation overhead:** Creating a large number of OS threads
    is relatively expensive.
3.  **Context switching:** The OS needs to switch between threads, which
    introduces scheduling overhead.
4.  **Scalability:** Managing thousands of simultaneously blocked
    threads can become expensive.
5.  **Resource limitations:** The application and OS cannot create an
    unlimited number of native threads.

### Example

Suppose a Spring Boot application receives 10,000 concurrent requests.

If every request needs a separate Platform Thread, the application may
need to manage 10,000 native threads.

This can create memory and scheduling overhead.

**Conclusion:** Platform Threads work well for many applications, but
they become expensive when handling a very large number of concurrent
blocking tasks.

------------------------------------------------------------------------

## Q3. What is a Virtual Thread in Java 21, and why was it introduced?

> **Important interview question**

### Answer

-   Virtual Threads were introduced as a standard feature in Java 21
    under Project Loom.
-   They are lightweight threads managed by the JVM.
-   Unlike Platform Threads, Virtual Threads do not have a dedicated OS
    thread for their entire lifetime.
-   They execute on Platform Threads called Carrier Threads.
-   JVM schedules a large number of Virtual Threads onto a relatively
    small number of Carrier Threads.

### Why were they introduced?

The main objective was to improve application scalability, especially
for I/O-bound applications.

For example, suppose 10,000 users access your Spring Boot application
simultaneously. Every request calls an external REST API, and the
external API takes 3 seconds to respond.

**With traditional Platform Threads:**

-   Each blocked request occupies a Platform Thread.
-   That OS thread remains unavailable to other tasks.

**With Virtual Threads:**

-   A Virtual Thread can be parked when it encounters a supported
    blocking operation.
-   It can release its Carrier Thread.
-   The Carrier Thread can execute another Virtual Thread.

### Benefits

-   Lightweight thread creation.
-   Better scalability for blocking workloads.
-   Efficient utilization of OS threads.
-   Simpler thread-per-task programming model.

------------------------------------------------------------------------

## Q4. Why are Virtual Threads considered lightweight? Where are they stored: Heap or Stack?

### Answer

Virtual Threads are lightweight mainly because they don't require a
dedicated OS thread and native thread stack for every Java thread.

### Platform Thread

-   Java Thread object is stored in JVM heap.
-   It is backed by a native OS thread.
-   Its execution stack is a native thread stack.
-   OS resources are required for every Platform Thread.

### Virtual Thread

-   Virtual Thread is represented by a Java object in the JVM heap.
-   Its continuation and stack-frame state are stored in heap-managed
    stack chunks.
-   Stack chunks can grow and shrink as required.
-   It doesn't require a dedicated native OS thread.

  Memory/resource       Platform Thread   Virtual Thread
  --------------------- ----------------- ---------------------------
  Thread object         Heap              Heap
  Execution stack       Native stack      Heap-managed stack chunks
  Dedicated OS thread   Yes               No
  Carrier required      No                Yes, for execution

### Does a Virtual Thread use the Carrier Thread's stack?

-   A Virtual Thread does not permanently use the Carrier Thread's
    stack.
-   While mounted, its code executes on the carrier's native OS thread.
-   JVM manages the continuation and transfers the virtual thread's
    execution state between the carrier stack and heap-managed stack
    chunks.
-   When unmounted, its suspended execution state is retained in
    heap-managed stack chunks.

**Interview conclusion:**

"Virtual Threads are lightweight because their execution state is
managed by the JVM using heap-managed stack chunks, and they share a
relatively small number of underlying OS threads through Carrier
Threads."

------------------------------------------------------------------------

## Q5. What is a Carrier Thread, and how does it work?

### Answer

-   A Carrier Thread is a Platform Thread that executes a Virtual
    Thread.
-   It is backed by a native OS thread.
-   JVM scheduler decides which Virtual Thread should execute on an
    available Carrier Thread.
-   Multiple Virtual Threads can use the same Carrier Thread at
    different times.
-   One Carrier Thread executes one mounted Virtual Thread at a time.

### Example

Suppose:

-   1,000 Virtual Threads.
-   4 Carrier Threads.
-   4 underlying OS threads.

Conceptually:

``` text
JVM

VT1     VT2     VT3     VT4
 |       |       |       |
Carrier 1  Carrier 2  Carrier 3  Carrier 4
             |
       4 OS Threads
             |
            CPU
```

-   VT1 can execute on Carrier 1.
-   VT2 can execute on Carrier 2.
-   VT3 can execute on Carrier 3.
-   VT4 can execute on Carrier 4.

When VT1 blocks and unmounts, Carrier 1 can execute another Virtual
Thread, such as VT5.

**Important:** Virtual Threads are not permanently tied to one Carrier
Thread. They can resume on a different Carrier Thread.

------------------------------------------------------------------------

## Q6. What are Mounting and Unmounting in Virtual Threads?

> **Very important**

### Answer

Mounting and Unmounting are JVM scheduling concepts.

### 1. Mounting

-   Mounting means assigning a Virtual Thread to a Carrier Thread for
    execution.
-   When a Virtual Thread becomes runnable, JVM scheduler selects an
    available Carrier Thread.
-   The Virtual Thread gets mounted on that Carrier Thread.
-   Its Java code starts or resumes execution.

### 2. Unmounting

-   Unmounting means detaching a Virtual Thread from its Carrier Thread.
-   It generally happens when the Virtual Thread encounters a supported
    blocking operation.
-   Its execution is suspended.
-   The Carrier Thread becomes available to execute another Virtual
    Thread.

### Example

``` java
Thread.startVirtualThread(() -> {

    System.out.println("Task started");

    // Virtual Thread can park here
    Thread.sleep(5000);

    System.out.println("Task completed");

});
```

### Internal execution flow

1.  JVM creates the Virtual Thread.
2.  JVM scheduler assigns it to a Carrier Thread.
3.  Virtual Thread gets mounted.
4.  It starts executing Java code.
5.  It reaches `Thread.sleep(5000)`.
6.  Virtual Thread gets parked.
7.  It gets unmounted from the Carrier Thread.
8.  Carrier Thread becomes available.
9.  After 5 seconds, Virtual Thread becomes runnable.
10. JVM schedules it again.
11. It gets mounted on an available Carrier Thread.
12. Execution continues from the statement after `Thread.sleep()`.

**Remember:**

-   Mounting = Virtual Thread gets a Carrier Thread for execution.
-   Unmounting = Virtual Thread releases its Carrier Thread.

------------------------------------------------------------------------

## Q7. What happens when a Virtual Thread encounters a blocking operation? What is Parking?

### Answer

-   Parking means temporarily suspending a Virtual Thread.
-   It happens when the thread needs to wait for an operation to
    complete.
-   For supported blocking operations, JVM can park and unmount the
    Virtual Thread.
-   The Carrier Thread becomes available to execute another Virtual
    Thread.

### Examples of blocking operations

-   `Thread.sleep()`
-   Blocking socket I/O supported by the JDK.
-   JDBC database operations using supported blocking I/O paths.
-   Reading or writing files.
-   Waiting for certain synchronization or task-completion events.

### Example

``` java
public class ParkingDemo {

    public static void main(String[] args) {

        Thread.startVirtualThread(() -> {

            System.out.println("Step 1: Started");

            try {

                // Virtual Thread gets parked
                Thread.sleep(3000);

            } catch (InterruptedException e) {

                Thread.currentThread().interrupt();

            }

            // Executes after waking up
            System.out.println("Step 2: Resumed");

        });
    }
}
```

### Expected output

``` text
Step 1: Started

// Virtual Thread is sleeping for 3 seconds

Step 2: Resumed
```

### Internal execution

``` text
Virtual Thread starts
       |
       v
Gets mounted on Carrier Thread
       |
       v
Thread.sleep(3000)
       |
       v
Virtual Thread gets parked
       |
       v
Unmounted from Carrier Thread
       |
       v
Carrier Thread executes another task
       |
       v
3 seconds completed
       |
       v
Virtual Thread becomes runnable
       |
       v
Gets mounted again
       |
       v
Execution resumes
```

**Important:** Parking a Virtual Thread does not mean the entire
application or JVM stops. Other threads continue executing.

Also, not every blocking operation guarantees unmounting. Pinning and
library implementation details matter.

------------------------------------------------------------------------

## Q8. What happens when no Carrier Thread is available?

### Answer

-   JVM uses a scheduler to assign Virtual Threads to Carrier Threads.
-   If all Carrier Threads are busy, other runnable Virtual Threads wait
    in the scheduler's queue.
-   When a Carrier Thread becomes available, JVM can schedule another
    Virtual Thread on it.
-   If an executing Virtual Thread parks and unmounts, its Carrier
    Thread can execute another task.

### Example

Suppose:

-   2 Carrier Threads.
-   5 Virtual Threads.

  Carrier Thread   Current task
  ---------------- --------------
  Carrier 1        VT1
  Carrier 2        VT2

The remaining VT3, VT4 and VT5 are waiting for execution.

When VT1 encounters a supported blocking operation:

-   VT1 gets parked and unmounted.
-   Carrier 1 becomes free.
-   VT3 can now execute on Carrier 1.

### Does JVM create more Carrier Threads?

-   The default scheduler uses a ForkJoinPool.
-   It can compensate for certain blocking situations.
-   However, carrier threads are not unlimited.
-   Scheduler parallelism and maximum pool size can be configured.

**Interview conclusion:**

"If no Carrier Thread is available, runnable Virtual Threads wait in the
scheduler queue. Once a Carrier Thread becomes available, the JVM
schedules the next Virtual Thread."

------------------------------------------------------------------------

## Q9. What is Pinning in Virtual Threads? Can a Virtual Thread always unmount?

### Answer

No. A Virtual Thread cannot always unmount from its Carrier Thread.

This situation is called Pinning.

Pinning means a Virtual Thread remains attached to its Carrier Thread
during an operation that prevents normal unmounting.

### Important Java 21 pinning scenarios

1.  Blocking while holding a monitor acquired through a `synchronized`
    block or method.
2.  Blocking inside certain native or foreign function calls.

### Example

``` java
public class PinningDemo {

    public static void main(String[] args) {

        Thread.startVirtualThread(() -> {

            synchronized (PinningDemo.class) {

                try {

                    // Can cause pinning in Java 21
                    Thread.sleep(5000);

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                }

            }

        });

    }
}
```

### What happens?

-   Virtual Thread gets mounted on Carrier Thread.
-   It enters the synchronized block.
-   It acquires the monitor lock.
-   It calls `Thread.sleep(5000)`.
-   In Java 21, it can remain pinned to the Carrier Thread.
-   Carrier Thread remains occupied during this wait.

### Why is it a problem?

-   Carrier Thread cannot be freely reused.
-   Other Virtual Threads may need to wait.
-   High pinning frequency can reduce scalability.

### How can we avoid it?

-   Avoid long blocking operations inside synchronized blocks.
-   Keep synchronized sections short.
-   Consider `ReentrantLock` where appropriate.
-   Use Java 21's JFR events to identify pinning.

**Version note:** Java 24 changed monitor-related pinning behavior, so
this Java 21 explanation is version-specific.

------------------------------------------------------------------------

## Q10. What is the difference between I/O-bound and CPU-bound operations? Why are Virtual Threads recommended for I/O-bound tasks?

### Answer

This is one of the most common questions.

### I/O-bound operations

I/O-bound tasks spend more time waiting for external resources than
executing CPU instructions.

Examples:

-   REST API calls.
-   Database queries.
-   File reading and writing.
-   Network communication.
-   Microservice-to-microservice communication.

### Why Virtual Threads help

Suppose your application calls an external API that takes 5 seconds to
respond.

**With Platform Threads:**

-   The Platform Thread remains occupied while waiting.
-   Its OS thread cannot be used by another Java task.

**With Virtual Threads:**

-   Virtual Thread can park.
-   It can unmount from its Carrier Thread.
-   Carrier Thread can execute another Virtual Thread.

### CPU-bound operations

CPU-bound tasks spend most of their time executing CPU instructions.

Examples:

-   Image processing.
-   Video encoding.
-   Mathematical calculations.
-   Complex algorithms.
-   Large computational loops.

### Why Virtual Threads don't help much

-   CPU is continuously busy executing instructions.
-   There is no significant blocking period.
-   Virtual Thread cannot release the Carrier Thread merely because it
    is performing calculations.
-   CPU capacity is still restricted by available cores.

  Parameter                I/O-bound                CPU-bound
  ------------------------ ------------------------ ------------------
  Main activity            Waiting                  Processing
  CPU usage                Often low during waits   High
  Virtual Thread benefit   High for concurrency     Limited
  Example                  REST API call            Image processing

**Interview conclusion:**

"Virtual Threads are designed primarily for I/O-bound workloads because
they allow the JVM to release Carrier Threads while a task waits. They
do not increase CPU processing power, so they don't make CPU-bound
operations faster."

------------------------------------------------------------------------

## Q11. How can we create Virtual Threads in Java 21? Explain with code.

### Answer

Java 21 provides multiple ways to create Virtual Threads.

### Method 1: `Thread.startVirtualThread()`

``` java
Thread.startVirtualThread(() -> {

    System.out.println("Running Virtual Thread");

});
```

-   Directly creates and starts a Virtual Thread.
-   Suitable for simple tasks.

### Method 2: `Thread.ofVirtual()`

``` java
Thread thread = Thread.ofVirtual()
        .name("my-thread")
        .start(() -> {

            System.out.println(
                Thread.currentThread().getName()
            );

        });
```

-   Creates a Virtual Thread builder.
-   Allows setting a thread name.
-   Starts the thread using `start()`.

### Method 3: ExecutorService

``` java
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ExecutorDemo {

    public static void main(String[] args) {

        try (ExecutorService executor =
                Executors.newVirtualThreadPerTaskExecutor()) {

            for (int i = 1; i <= 5; i++) {

                int taskId = i;

                executor.submit(() -> {

                    System.out.println(
                        "Task " + taskId +
                        " running on " +
                        Thread.currentThread()
                    );

                });

            }

        }
    }
}
```

### What does `newVirtualThreadPerTaskExecutor()` do?

-   Creates an ExecutorService.
-   Each submitted task runs on a new Virtual Thread.
-   Virtual Threads are scheduled by the JVM.
-   The ExecutorService manages task submission and lifecycle.

**Important:** Do not use a traditional fixed-size thread pool to limit
the number of Virtual Threads unless you specifically need that design.
For limiting access to a database or another resource, use a Semaphore
or an appropriate connection pool.

------------------------------------------------------------------------

## Q12. How do you use Virtual Threads in Spring Boot? What are the real-world benefits and limitations?

> **Real-world scenario**

### Answer

Spring Boot 3.2+ supports Virtual Threads with Java 21.

We can enable them using:

``` properties
spring.threads.virtual.enabled=true
```

### Example

Suppose we have a Spring Boot application with an endpoint:

``` java
@RestController
public class UserController {

    @GetMapping("/user")
    public String getUser() throws InterruptedException {

        // Simulating database/API waiting
        Thread.sleep(3000);

        return "User details fetched";

    }

}
```

When Virtual Thread support is enabled, supported Spring Boot task
execution infrastructure can use Virtual Threads.

### What happens when 1,000 users call this endpoint?

1.  Each request can be handled by a Virtual Thread in a supported
    configuration.
2.  Each Virtual Thread starts executing.
3.  It reaches the blocking operation.
4.  Virtual Thread gets parked.
5.  Its Carrier Thread becomes available.
6.  Carrier Thread executes another Virtual Thread.
7.  Once the waiting period finishes, the original Virtual Thread
    becomes runnable.
8.  It resumes execution and returns the response.

### Real-world benefits

-   Better concurrency for blocking REST APIs.
-   Better utilization of OS threads.
-   Simplified concurrent programming.
-   Reduced need to tune large Platform Thread pools.

### Limitations

-   Virtual Threads do not make CPU-bound operations faster.
-   Database connection pools can still become bottlenecks.
-   External APIs may have rate limits.
-   Pinning can reduce scalability.
-   Memory and other resources are still finite.
-   Existing libraries may have blocking behavior that prevents
    unmounting.

**Important Spring Boot interview point:**

Enabling Virtual Threads does not mean the whole application becomes
asynchronous or non-blocking. Virtual Threads allow you to write
synchronous blocking code while using threads more efficiently.

------------------------------------------------------------------------

## Q13. Why can a Virtual Thread terminate without executing its task? Explain daemon behaviour, `join()`, and `ExecutorService` with an example.

> **Important practical interview question — based on a hands-on Java 21 experiment**

### Answer

This behaviour is related to the Virtual Thread lifecycle, daemon-thread behaviour, and the JVM shutdown mechanism.

### 1. Why can this happen?

- Virtual Threads are always daemon threads.
- Starting a Virtual Thread starts its execution asynchronously.
- The main thread does not automatically wait for a Virtual Thread to complete.
- The JVM may shut down when all live non-daemon threads have finished.
- Therefore, if `main()` finishes quickly, a Virtual Thread might not get enough time to execute or complete.
- Its output is consequently **not guaranteed** when the main thread does not wait for it.

### 2. What happens with `Thread.startVirtualThread()`?

```java
Thread.startVirtualThread(() -> {
    System.out.println("Hello Virtual Thread");
});
```

- The JVM creates and starts a Virtual Thread.
- The call returns without waiting for the task to finish.
- The main thread continues executing.
- If the main thread finishes and no other non-daemon threads remain, the JVM can shut down.
- The Virtual Thread may therefore be interrupted by JVM process termination before printing.

### 3. What happens with `Thread.ofVirtual()`?

```java
Thread vt = Thread.ofVirtual()
        .name("virtual-thread-1")
        .start(() -> {
            System.out.println(
                Thread.currentThread().getName()
            );
        });
```

- `Thread.ofVirtual()` creates a Virtual Thread builder.
- `.name()` assigns a name to the thread.
- `.start()` creates and starts the Virtual Thread.
- It runs asynchronously; the main thread does not wait automatically.
- It has the same daemon-thread behaviour as `Thread.startVirtualThread()`.

### 4. How can we wait for a Virtual Thread using `join()`?

```java
Thread vt = Thread.startVirtualThread(() -> {
    System.out.println("Virtual Thread executing");
});

try {
    vt.join();
} catch (InterruptedException e) {
    Thread.currentThread().interrupt();
}
```

- `join()` makes the calling thread wait until the specified thread terminates.
- In this example, the main Platform Thread waits.
- The Virtual Thread can execute and complete.
- After it completes, the main thread resumes.
- `join()` does not change the Virtual Thread's daemon status.
- `join()` parks/waits the calling thread as needed; it does not mean the Virtual Thread is converted into a Platform Thread.

### 5. Why does `ExecutorService` behave differently?

```java
try (ExecutorService executor =
         Executors.newVirtualThreadPerTaskExecutor()) {

    for (int i = 1; i <= 5; i++) {
        int taskId = i;

        executor.submit(() -> {
            System.out.println("Task " + taskId);
        });
    }
}
```

- `newVirtualThreadPerTaskExecutor()` creates an `ExecutorService` that starts a new Virtual Thread for each submitted task.
- The tasks run concurrently; their output order is not guaranteed.
- `ExecutorService` implements `AutoCloseable`.
- When the try-with-resources block exits, Java automatically calls `executor.close()`.
- `close()` initiates an orderly shutdown and waits for submitted tasks to complete.
- Therefore, `main()` does not move past the try-with-resources block until those submitted tasks have completed, unless the waiting thread is interrupted.

**Important:** The executor does not make Virtual Threads non-daemon. Its lifecycle management waits for the submitted tasks.

### 6. Comparison of the three approaches

| Feature | `startVirtualThread()` | `Thread.ofVirtual()` | `ExecutorService` |
|---|---|---|---|
| Starts Virtual Threads | Yes | Yes, through `.start()` | Yes, one per submitted task |
| Runs asynchronously | Yes | Yes | Yes |
| Supports naming | Not directly in this call | Yes, through builder | Yes, through a custom `ThreadFactory` |
| Waits automatically | No | No | `close()` waits for submitted tasks |
| Virtual Threads are daemon | Yes | Yes | Yes |

### 7. Why can the output order change?

- Virtual Threads execute concurrently.
- The JVM scheduler decides when runnable Virtual Threads get execution time on Carrier Threads.
- Their timing can vary from run to run.
- Therefore, output order is not guaranteed.
- Use `join()`, `Future.get()`, or another coordination mechanism when the application requires a particular completion or ordering guarantee.

### 8. Important concepts to remember

- **Daemon Thread:** A thread that does not, by itself, keep the JVM alive.
- **Virtual Thread:** Always a daemon thread.
- **Platform Thread:** Non-daemon by default, but its daemon status can be changed before it is started.
- **`start()`:** Starts a thread; it does not wait for completion.
- **`join()`:** Makes the calling thread wait for a particular thread to terminate.
- **`ExecutorService`:** Manages task submission and execution.
- **`close()`:** Initiates orderly shutdown and waits for submitted tasks to complete.
- **JVM shutdown:** The JVM can begin shutdown when no live non-daemon threads remain, subject to other JVM shutdown conditions.

### 9. Execution flow

**Without `join()` or another waiting mechanism:**

```text
Main Thread starts
       |
       v
Starts Virtual Thread
       |
       +----------------------+
       |                      |
       v                      v
Main continues          Virtual Thread is
and may finish          scheduled to execute
       |                      |
       v                      v
No live non-daemon      Task may execute,
threads remain          but JVM may shut down
       |                before it completes
       v
JVM may shut down
```

**With `join()`:**

```text
Main Thread starts Virtual Thread
       |
       v
Main calls vt.join()
       |
       v
Main waits for VT to terminate
       |
       v
Virtual Thread executes and completes
       |
       v
join() returns
       |
       v
Main Thread continues
```

**With try-with-resources and `ExecutorService`:**

```text
Create ExecutorService
       |
       v
Submit tasks
       |
       v
Try block exits
       |
       v
executor.close() is called
       |
       v
Executor waits for submitted tasks
       |
       v
Tasks complete
       |
       v
Main Thread continues
```

### 10. Interview-ready explanation

"I experimented with all three ways of creating Virtual Threads in Java 21. Initially, I noticed that sometimes my application terminated without printing the output from `startVirtualThread()` and `Thread.ofVirtual()`.

I understood that Virtual Threads are daemon threads, and starting them does not make the main thread wait for their completion. If the main thread finishes and no live non-daemon threads remain, the JVM can shut down before those tasks complete.

I resolved this for individual threads by using `join()`, which makes the calling thread wait for a particular Virtual Thread. I also tested `newVirtualThreadPerTaskExecutor()`. Because `ExecutorService` is used with try-with-resources, its `close()` method waits for submitted tasks to finish.

This experiment helped me understand the difference between asynchronous execution, thread coordination, executor lifecycle management, and JVM shutdown behaviour."

### 11. Quick follow-up questions

**Q. Are Virtual Threads daemon threads?**

- Yes. Virtual Threads are always daemon threads.

**Q. Does the JVM wait for Virtual Threads when `main()` finishes?**

- Not merely because Virtual Threads are still running. The JVM does not keep running solely for daemon threads.

**Q. Does `join()` make a Virtual Thread non-daemon?**

- No. It only makes the calling thread wait for the target thread to terminate.

**Q. Does `join()` block the Carrier Thread?**

- No. In this example, the main Platform Thread is the caller that waits. `join()` does not require the Virtual Thread's Carrier Thread to remain occupied.

**Q. Why does `ExecutorService.close()` wait?**

- It performs an orderly shutdown and waits for submitted tasks to complete.

**Q. Is the output order guaranteed when five Virtual Threads are submitted?**

- No. They run concurrently, so the order can vary.

---

# Final quick revision sheet

Use this table to revise all 12 questions before your interview.

  Concept           One-line explanation
  ----------------- ------------------------------------------------
  Thread            Unit of execution
  Platform Thread   Java thread backed by OS thread
  Virtual Thread    Lightweight JVM-managed thread
  Carrier Thread    Platform Thread executing a Virtual Thread
  Mounting          Assigning VT to carrier for execution
  Unmounting        Releasing carrier from VT
  Parking           Temporarily suspending VT
  Resuming          Continuing execution after waiting
  Pinning           VT cannot unmount from carrier
  Heap              Stores VT object and heap-managed stack chunks
  Scheduler         Schedules VT onto carrier
  I/O-bound         Best use case for Virtual Threads
  CPU-bound         Limited benefit from Virtual Threads

------------------------------------------------------------------------

# Bonus: 5 tricky follow-up questions interviewers may ask

## 1. Can two Virtual Threads execute simultaneously on the same Carrier Thread?

**Answer:**

No. One Carrier Thread executes one mounted Virtual Thread at a time.
Multiple Virtual Threads can take turns using that Carrier Thread.

## 2. Can a Virtual Thread resume on a different Carrier Thread?

**Answer:**

Yes. After unmounting, it can be scheduled on a different Carrier Thread
when it becomes runnable again.

## 3. Does `Thread.sleep()` block the Carrier Thread?

**Answer:**

Normally, when called by an unpinned Virtual Thread, `Thread.sleep()`
parks the Virtual Thread and releases its Carrier Thread.

## 4. Does creating 1 lakh Virtual Threads mean 1 lakh OS threads are created?

**Answer:**

No. Virtual Threads share a much smaller number of Carrier Threads,
which are backed by OS threads.

## 5. Do Virtual Threads replace CompletableFuture and reactive programming?

**Answer:**

Not completely. They offer a simpler thread-per-task model for many
blocking workloads, but reactive programming and CompletableFuture
remain useful for other requirements and composition patterns.
