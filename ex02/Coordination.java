public class Coordination {

    static class SharedResource {
        private int value;
        private boolean bChanged = false;

        public synchronized void set(int newValue) {
            value = newValue;
            bChanged = true;
            System.out.println("[Producer] Set value to: " + value);
            notify();
        }

        public synchronized int get() {
            while (!bChanged) {
                try {
                    System.out.println("[Consumer] Nothing ready — waiting...");
                    wait();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            }
            bChanged = false;
            System.out.println("[Consumer] Got value: " + value);
            return value;
        }
    }

    public static void main(String[] args) {
        SharedResource resource = new SharedResource();

        Thread consumer = new Thread(() -> {
            for (int i = 0; i < 5; i++) {
                resource.get();
            }
        });

        Thread producer = new Thread(() -> {
            for (int i = 1; i <= 5; i++) {
                try {
                    Thread.sleep(500);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
                resource.set(i * 10);
            }
        });

        consumer.start();
        producer.start();

        try {
            consumer.join();
            producer.join();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        System.out.println("\nAll values produced and consumed successfully.");
    }
}