package util;

import java.io.BufferedWriter;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public final class AsyncFileLogger {
    private static final BlockingQueue<String> LOG_QUEUE = new LinkedBlockingQueue<>();
    private static volatile boolean workerStarted = false;

    private AsyncFileLogger() {
    }

    public static void start() {
        if (workerStarted) {
            return;
        }

        synchronized (AsyncFileLogger.class) {
            if (workerStarted) {
                return;
            }

            Thread worker = new Thread(() -> {
                while (true) {
                    try {
                        String line = LOG_QUEUE.take();
                        appendToFile(line);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    } catch (Exception e) {
                        System.out.println("Logger error: " + e.getMessage());
                    }
                }
            }, "transaction-file-logger");

            worker.setDaemon(true);
            worker.start();
            workerStarted = true;
        }
    }

    public static void log(String message) {
        String line = LocalDateTime.now() + " | " + message;
        LOG_QUEUE.offer(line);
    }

    private static void appendToFile(String line) throws IOException {
        String filePath = ConfigLoader.get("transaction.log.file");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(filePath, true))) {
            writer.write(line);
            writer.newLine();
        }
    }
}
