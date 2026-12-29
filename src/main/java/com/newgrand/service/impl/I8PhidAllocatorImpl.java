package com.newgrand.service.impl;

import com.newgrand.service.I8PhidAllocator;
import com.newgrand.utils.uuid.NewPhidUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class I8PhidAllocatorImpl implements I8PhidAllocator {

    @Override
    public String allocateOne(String tableName) {
        String phid = NewPhidUtils.getPhid();
        log.debug("[phid] 雪花 table={}, phid={}", tableName, phid);
        return phid;
    }
}