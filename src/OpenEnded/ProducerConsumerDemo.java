package OpenEnded;

class SharedBuffer {
    private int data;
    private boolean hasData = false;

    // Synchronized method ensures only one thread accesses the buffer at a time
    public synchronized void produce(int value) throws InterruptedException {
        while (hasData) {
            wait(); // Wait until consumer consumes the existing data
        }
        data = value;
        hasData = true;
        System.out.println("Produced: " + data);
        notify(); // Wake up the waiting consumer thread
    }

    public synchronized void consume() throws InterruptedException {
        while (!hasData) {
            wait(); // Wait until producer produces new data
        }
        System.out.println("Consumed: " + data);
        hasData = false;
        notify(); // Wake up the waiting producer thread
    }
}

public class ProducerConsumerDemo {
    public static void main(String[] args) {
        SharedBuffer buffer = new SharedBuffer();

        // Producer Thread
        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    buffer.produce(i);
                    Thread.sleep(300);
                }
            } catch (InterruptedException e) { e.printStackTrace(); }
        });

        // Consumer Thread
        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    buffer.consume();
                    Thread.sleep(300);
                }
            } catch (InterruptedException e) { e.printStackTrace(); }
        });

        producer.start();
        consumer.start();
    }
}

