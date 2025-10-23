package main.java.api.binance;

import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import java.util.concurrent.Callable;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;

public class RateLimitedTaskScheduler {

    private final ThreadPoolExecutor executor;
    private final ExecutorService resultExecutor;

    public RateLimitedTaskScheduler(int maxTasksPerSecond) {
        int corePoolSize = 1;
        int maxPoolSize = 1;
        long keepAliveTime = 0L;
        TimeUnit unit = TimeUnit.MILLISECONDS;

        this.executor = new ThreadPoolExecutor(
                corePoolSize,
                maxPoolSize,
                keepAliveTime,
                unit,
                new LinkedBlockingQueue<>());

        this.resultExecutor = Executors.newFixedThreadPool(4);
        
        // Периодическая подача задач с задержкой (лимит в 1 сек / maxTasksPerSecond)
        long delay = 1000L / maxTasksPerSecond;

        Runnable throttler = () -> {
            while (true) {
                try {
                    Thread.sleep(delay);
                    Runnable task = executor.getQueue().poll();
                    if (task != null) {
                        executor.execute(task);
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    break;
                }
            }
        };
        new Thread(throttler).start();
    }

    // Асинхронная отправка (fire and forget)
    public void submit(Runnable task) {
        executor.getQueue().offer(task);
    }

    // Отправка с получением результата
    public <T> T submitAndGet(Callable<T> task) {
        Future<T> future = resultExecutor.submit(task); // ✅ исполняется независимо от дозатора
        try {
            return future.get();
        } catch (InterruptedException | ExecutionException e) {
            throw new RuntimeException("Ошибка при выполнении задачи", e);
        }
    }
}

