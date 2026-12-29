package com.newgrand.service.impl;

import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.service.JgWiseHrEmpDbSyncService;
import com.newgrand.service.JgWiseHrEmpSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class JgWiseHrEmpSyncServiceImpl implements JgWiseHrEmpSyncService {

    private final JgWiseHrEmpDbSyncService jgWiseHrEmpDbSyncService;

    @Override
    public I8ReturnModel syncPersonBasicInfoFromJg() {
        return jgWiseHrEmpDbSyncService.syncFromJgToDatabase();
    }
}