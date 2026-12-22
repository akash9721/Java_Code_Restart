package com.java.multithreading.thread;

import java.util.concurrent.locks.ReentrantLock;

class Task1 implements Runnable{
	private static final ReentrantLock lock=new ReentrantLock();
	private final Object lock1=new Object();
	
	@Override
	public void run() {
//		lock.lock();
//		try {
//			for(int i=0;i<=5;i++) {
//				System.out.println(Thread.currentThread().getName()+" "+i);
//			}
//		}
//		finally {
//			lock.unlock();
//		}

		synchronized (lock1){
			for(int i=1;i<=5;i++){
				System.out.println(Thread.currentThread().getName()+" "+i);
			}
		}
		
	}
	
}
public class ReentrantLockDemo {
	public static void main(String[] args) {

		Task1 task=new Task1();
		Thread th1=new Thread(task);
		Thread th2=new Thread(task);
		th1.start();
		th2.start();
		
//		ExecutorService executor=Executors.newFixedThreadPool(2);
//		executor.execute(new Task1());
//		executor.execute(new Task1());
	}
}
