package com.example.demo.util;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeoutException;
import java.util.concurrent.TimeUnit;

/**
 * Helper class to demonstrate Structured Concurrency pattern
 * Since StructuredTaskScope is sealed in Java 25, we use a simpler approach
 * with virtual threads to demonstrate the concept
 */
public class ShutdownOnFailureScope implements AutoCloseable {
    
    private final ExecutorService executor;
    private RuntimeException firstException;
    private final java.util.List<CompletableFuture<?>> tasks = new java.util.ArrayList<>();
    
    public ShutdownOnFailureScope() {
        // Use virtual threads (available in Java 21+)
        this.executor = Executors.newVirtualThreadPerTaskExecutor();
    }
    
    public <T> Future<T> fork(java.util.concurrent.Callable<T> task) {
        CompletableFuture<T> future = CompletableFuture.supplyAsync(() -> {
            try {
                return task.call();
            } catch (Exception e) {
                synchronized (this) {
                    if (firstException == null && e instanceof RuntimeException) {
                        firstException = (RuntimeException) e;
                    }
                }
                throw new RuntimeException(e);
            }
        }, executor);
        
        synchronized (tasks) {
            tasks.add(future);
        }
        
        return new FutureAdapter<>(future);
    }
    
    public void join() throws InterruptedException {
        // Wait for all forked tasks to complete
        CompletableFuture<?>[] taskArray;
        synchronized (tasks) {
            taskArray = tasks.toArray(new CompletableFuture[0]);
        }
        
        try {
            CompletableFuture.allOf(taskArray).join();
        } catch (Exception e) {
            // Exceptions are already captured in firstException
        }
        
        // Shutdown executor
        executor.shutdown();
        if (!executor.awaitTermination(1, TimeUnit.SECONDS)) {
            executor.shutdownNow();
        }
    }
    
    public void throwIfFailed() throws RuntimeException {
        if (firstException != null) {
            throw firstException;
        }
    }
    
    @Override
    public void close() {
        executor.shutdown();
    }
    
    // Simple Future adapter
    private static class FutureAdapter<T> implements Future<T> {
        private final CompletableFuture<T> cf;
        
        FutureAdapter(CompletableFuture<T> cf) {
            this.cf = cf;
        }
        
        @Override
        public T resultNow() {
            try {
                return cf.getNow(null);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        }
        
        @Override
        public boolean cancel(boolean mayInterruptIfRunning) {
            return cf.cancel(mayInterruptIfRunning);
        }
        
        @Override
        public boolean isCancelled() {
            return cf.isCancelled();
        }
        
        @Override
        public boolean isDone() {
            return cf.isDone();
        }
        
        @Override
        public T get() throws InterruptedException, ExecutionException {
            return cf.get();
        }
        
        @Override
        public T get(long timeout, TimeUnit unit) 
                throws InterruptedException, ExecutionException, TimeoutException {
            return cf.get(timeout, unit);
        }
    }
}

