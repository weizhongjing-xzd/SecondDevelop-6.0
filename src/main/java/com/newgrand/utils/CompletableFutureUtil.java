package com.newgrand.utils;

import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

@Service
public class CompletableFutureUtil {

    /**
     * 执行异步任务并返回结果
     */
    @Async("asyncServiceExecutor")
    public <T> CompletableFuture<T> supplyAsync(Supplier<T> supplier) {
        return CompletableFuture.completedFuture(supplier.get());
    }

    public <T> CompletableFuture<T> supply(Supplier<T> supplier) {
        return CompletableFuture.completedFuture(supplier.get());
    }


}