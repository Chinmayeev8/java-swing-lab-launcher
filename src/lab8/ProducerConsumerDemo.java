package lab8;

import static common.LabForm.*;
import java.util.LinkedList;
import java.util.Scanner;

/**
 * Lab 8: Producer-Consumer synchronization using wait() / notifyAll().
 */
class Buffer {
    private final LinkedList<Integer> items = new LinkedList<>();
    private final int capacity;

    Buffer(int capacity) {
        this.capacity = capacity;
    }

    synchronized void put(int value) throws InterruptedException {
        while (items.size() == capacity) {
            System.out.println("   Buffer FULL  -> Producer waiting...");
            wait();
        }
        items.add(value);
        System.out.println("[Producer] Produced item: " + value + "   Buffer = " + items);
        notifyAll();
    }

    synchronized int get() throws InterruptedException {
        while (items.isEmpty()) {
            System.out.println("   Buffer EMPTY -> Consumer waiting...");
            wait();
        }
        int value = items.removeFirst();
        System.out.println("[Consumer] Consumed item: " + value + "   Buffer = " + items);
        notifyAll();
        return value;
    }
}

public class ProducerConsumerDemo {
    public static void run() throws InterruptedException {
        Scanner sc = form("Lab 8 - Producer-Consumer",
                "Buffer capacity:=3",
                "Items to produce:=8",
                "Producer delay (ms):=200",
                "Consumer delay (ms):=500");
        final int capacity = readInt(sc);
        final int total = readInt(sc);
        final int producerDelay = readInt(sc);
        final int consumerDelay = readInt(sc);
        if (capacity <= 0 || total <= 0 || producerDelay < 0 || consumerDelay < 0) {
            System.out.println("Invalid values: capacity and items must be positive, delays >= 0.");
            return;
        }
        Buffer buffer = new Buffer(capacity);

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= total; i++) {
                    buffer.put(i);
                    Thread.sleep(producerDelay);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Producer");

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 1; i <= total; i++) {
                    buffer.get();
                    Thread.sleep(consumerDelay);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }, "Consumer");

        System.out.println("Buffer capacity = " + capacity + ", items to produce = " + total + "\n");
        producer.start();
        consumer.start();
        joinAll(producer, consumer);
        System.out.println("\nProducer-Consumer execution finished.");
    }
}

