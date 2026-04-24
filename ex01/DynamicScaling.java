public class DynamicScaling {

    static class MathTask implements Runnable {
        private final int threadId;
        private final int totalThreads;

        MathTask(int threadId, int totalThreads) {
            this.threadId = threadId;
            this.totalThreads = totalThreads;
        }

        @Override
        public void run() {
            final long ITERATIONS = 10_000_000L;
            long result = 0;
            for (long i = threadId; i < ITERATIONS; i += totalThreads) {
                result += (i * i * i) + (i * threadId);
            }
            if (result == Long.MIN_VALUE) System.out.println("(never)");
        }
    }

    static long benchmark(int count) throws InterruptedException {
        Thread[] threads = new Thread[count];
        for (int i = 0; i < count; i++) {
            threads[i] = new Thread(new MathTask(i, count));
        }
        long start = System.currentTimeMillis();
        for (Thread t : threads) t.start();
        for (Thread t : threads) t.join();
        return System.currentTimeMillis() - start;
    }

    public static void main(String[] args) throws InterruptedException {
        int cores = Runtime.getRuntime().availableProcessors();

        System.out.println("Dynamic Scaling & Hardware Awareness");
        System.out.printf("  Logical processors detected : %d%n%n", cores);

        System.out.println("▶  Phase 1 - Single thread (baseline)");
        long singleTime = benchmark(1);
        System.out.printf("   Time: %d ms%n%n", singleTime);

        System.out.printf("▶  Phase 2 - %d threads (all logical cores)%n", cores);
        long multiTime = benchmark(cores);
        System.out.printf("   Time: %d ms%n%n", multiTime);

        double speedup = (double) singleTime / multiTime;
        double efficiency = (speedup / cores) * 100.0;

        System.out.println("  RESULTS SUMMARY");
        System.out.printf("  Single-thread  : %6d ms%n", singleTime);
        System.out.printf("  Multi-thread   : %6d ms  (%d cores)%n", multiTime, cores);
        System.out.printf("  Speedup        : %.2fx%n", speedup);
        System.out.printf("  Parallel eff.  : %.1f%%%n", efficiency);

        if (speedup >= 1.5) {
            System.out.println("  Multi-threading delivered a meaningful speedup!");
        } else {
            System.out.println("  Speedup is modest.");
        }
    }
}