package transaction;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class PerformanceTest {
    public static void main(String[] args) throws Exception {
        Database db = new Database();
        int numThreads = 10;
        int opsPerThread = 1000;
        
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger failCount = new AtomicInteger(0);
        
        long startTime = System.currentTimeMillis();
        
        CountDownLatch latch = new CountDownLatch(numThreads);
        for (int i = 0; i < numThreads; i++) {
            final int threadId = i;
            executor.submit(() -> {
                try {
                    for (int j = 0; j < opsPerThread; j++) {
                        Transaction txn = db.beginTransaction();
                        try {
                            String key = "key_" + (threadId * opsPerThread + j);
                            db.put(txn, key, "value_" + j);
                            
                            if (j % 10 == 0) {
                                Object val = db.get(txn, key);
                            }
                            
                            if (db.commit(txn)) {
                                successCount.incrementAndGet();
                            } else {
                                failCount.incrementAndGet();
                            }
                        } catch (Exception e) {
                            db.abort(txn);
                            failCount.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        System.out.println("Performance Test Results:");
        System.out.println("Threads: " + numThreads);
        System.out.println("Operations per thread: " + opsPerThread);
        System.out.println("Total operations: " + (numThreads * opsPerThread));
        System.out.println("Successful: " + successCount.get());
        System.out.println("Failed: " + failCount.get());
        System.out.println("Duration: " + duration + " ms");
        System.out.println("Throughput: " + (successCount.get() * 1000.0 / duration) + " txn/sec");
    }
}
