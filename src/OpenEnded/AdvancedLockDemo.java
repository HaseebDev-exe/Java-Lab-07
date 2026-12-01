package OpenEnded;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.locks.Condition;
import java.util.concurrent.locks.ReentrantLock;

class LockBuffer {
    private int data;
    private boolean hasData = false;
    private final ReentrantLock lock = new ReentrantLock();
    private final Condition condition = lock.newCondition();
    private final DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm:ss.SSS");

    // Synchronized so two threads don't write to the file at the exact same instant
    public synchronized void log(String message) {
        String entry = "[" + LocalTime.now().format(timeFmt) + "] " + message;
        System.out.println(entry);
        try (PrintWriter out = new PrintWriter(new FileWriter("thread_log.txt", true))) {
            out.println(entry);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public void produce(int value) throws InterruptedException {
        lock.lock();
        try {
            while (hasData) {
                log("Producer -> WAIT (buffer full)");
                condition.await();
            }
            data = value;
            hasData = true;
            log("Producer -> Produced " + data + " & NOTIFY Consumer");
            condition.signal();
        } finally {
            lock.unlock();
        }
    }

    public void consume() throws InterruptedException {
        lock.lock();
        try {
            while (!hasData) {
                log("Consumer -> WAIT (buffer empty)");
                condition.await();
            }
            log("Consumer -> Consumed " + data + " & NOTIFY Producer");
            hasData = false;
            condition.signal();
        } finally {
            lock.unlock();
        }
    }
}

public class AdvancedLockDemo {
    public static void main(String[] args) {
        LockBuffer buffer = new LockBuffer();

        Thread producer = new Thread(() -> {
            buffer.log("Producer -> START");
            try {
                for (int i = 1; i <= 3; i++) buffer.produce(i);
            } catch (InterruptedException e) { e.printStackTrace(); }
            buffer.log("Producer -> STOP");
        });

        Thread consumer = new Thread(() -> {
            buffer.log("Consumer -> START");
            try {
                for (int i = 1; i <= 3; i++) buffer.consume();
            } catch (InterruptedException e) { e.printStackTrace(); }
            buffer.log("Consumer -> STOP");
        });

        producer.start();
        consumer.start();
    }
}