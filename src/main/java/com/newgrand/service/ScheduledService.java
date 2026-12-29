package com.newgrand.service;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ScheduledService {

    final ReceiveService receiveService;

    /**
     * 查询合同开票金更新到合同（全量）
     */
    @Async("asyncServiceExecutor")
    @Scheduled(cron = "${task.cron}")
    public void getSupply(){
        receiveService.getSupply();
    }

    @Async("asyncServiceExecutor")
    @Scheduled(cron = "${task.cron}")
    public void getCustomer(){
        receiveService.getCustomer();
    }


}
