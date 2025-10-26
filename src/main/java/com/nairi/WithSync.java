package com.nairi;


import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class WithSync {
    private static final Object lock = new Object();

    public static void main(String[] args) {
        Path out = Path.of("target", "counter-with-sync.txt");
        AtomicInteger counter = new AtomicInteger(0);
        int incrementsPerThread = 10_000;

        CountDownLatch latch = new CountDownLatch(2);

        Runnable task = () -> {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(out.toFile(), true))) {
                for (int k = 0; k < incrementsPerThread; k++) {
                    int v;
                    synchronized (lock) {
                        v = counter.incrementAndGet();
                        bw.write(Thread.currentThread().getName() + " -> " + v);
                        bw.newLine();
                    }
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            } finally {
                latch.countDown();
            }
        };

        Thread t1 = new Thread(task, "T1");
        Thread t2 = new Thread(task, "T2");

        t1.start();
        t2.start();

        try {
            latch.await();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("Final (synchronized) counter value: " + counter.get());
        System.out.println("Expected: " + (2 * incrementsPerThread));
        System.out.println("Output file: " + out.toAbsolutePath());
    }
}
