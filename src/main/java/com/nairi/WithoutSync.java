package com.nairi;


import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.CountDownLatch;

public class WithoutSync {
    public static void main(String[] args) {
        Path out = Path.of("target", "counter-without-sync.txt");
        var counter = new int[]{0};
        int incrementsPerThread = 10_000;

        CountDownLatch latch = new CountDownLatch(2);

        Runnable task = () -> {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(out.toFile(), true))) {
                for (int k = 0; k < incrementsPerThread; k++) {

                    int v = counter[0];
                    v = v + 1;
                    counter[0] = v;

                    bw.write(Thread.currentThread().getName() + " -> " + v);
                    bw.newLine();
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

        // Expected wrong result: counter[0] < 2 * incrementsPerThread due to lost updates
        System.out.println("Final (racy) counter value: " + counter[0]);
        System.out.println("Expected (if correct): " + (2 * incrementsPerThread));
        System.out.println("Output file: " + out.toAbsolutePath());
    }
}