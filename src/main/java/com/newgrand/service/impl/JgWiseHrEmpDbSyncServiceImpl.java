package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.newgrand.config.JgWiseHrProperties;
import com.newgrand.domain.dto.JgWiseHrSyncItemResult;
import com.newgrand.domain.dto.JgWiseHrSyncResult;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.service.JgWiseHrClient;
import com.newgrand.service.JgWiseHrEmpDbSyncService;
import com.newgrand.service.JgWiseHrEmpDbWriter;
import com.newgrand.utils.i8util.I8ResultUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class JgWiseHrEmpDbSyncServiceImpl implements JgWiseHrEmpDbSyncService {

    private final JgWiseHrProperties properties;
    private final JgWiseHrClient jgWiseHrClient;
    private final JgWiseHrEmpDbWriter empDbWriter;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public I8ReturnModel syncFromJgToDatabase() {
        log.info("[交工人员库同步] 开始（身份证查重：存在则更新交工映射字段，不存在则直插 8 表）pageSize={}, maxPages={}",
                properties.getPageSize(), properties.getMaxPages());
        JgWiseHrSyncResult summary = new JgWiseHrSyncResult();
        int pageNumber = 0;
        int pageSize = resolvePageSize();
        int maxPages = properties.getMaxPages();
        try {
            while (true) {
                if (maxPages > 0 && summary.getPagesProcessed() >= maxPages) {
                    break;
                }
                log.info("[交工人员库同步] 拉取分页 pageNumber={}, pageSize={}", pageNumber, pageSize);
                JSONArray data = jgWiseHrClient.fetchPersonInfoPage(pageNumber, pageSize);
                summary.setPagesProcessed(summary.getPagesProcessed() + 1);
                log.info("[交工人员库同步] 分页返回 pageNumber={}, rows={}", pageNumber, data.size());
                if (data.isEmpty()) {
                    log.info("[交工人员库同步] 分页无数据，结束 pageNumber={}", pageNumber);
                    break;
                }
                for (int i = 0; i < data.size(); i++) {
                    processPerson(data.getJSONObject(i), summary);
                }
                summary.setTotalFetched(summary.getTotalFetched() + data.size());
                if (data.size() < pageSize) {
                    break;
                }
                pageNumber++;
            }
        } catch (RuntimeException e) {
            log.error("[交工人员库同步] 中断", e);
            return I8ResultUtil.error("交工人员库同步中断：" + e.getMessage());
        }
        String msg = String.format(
                "同步完成：拉取 %d 人，成功 %d（新增 %d，更新 %d），跳过 %d，失败 %d，共 %d 页",
                summary.getTotalFetched(), summary.getSuccessCount(),
                summary.getInsertCount(), summary.getUpdateCount(),
                summary.getSkipCount(), summary.getFailCount(), summary.getPagesProcessed());
        log.info("[交工人员库同步] {}", msg);
        return I8ResultUtil.success(msg, summary);
    }

    private int resolvePageSize() {
        return properties.getPageSize() > 0 ? properties.getPageSize() : 10;
    }

    private void processPerson(JSONObject person, JgWiseHrSyncResult summary) {
        String jtUserId = StringUtils.trimToEmpty(person.getString("jtUserId"));
        String personName = StringUtils.trimToEmpty(person.getString("personName"));
        String cardNo = StringUtils.trimToEmpty(person.getString("credentialsID"));
        log.info("[交工人员库同步] 处理开始 jtUserId={}, personName={}, cardno={}", jtUserId, personName, cardNo);
        JgWiseHrSyncItemResult item = new JgWiseHrSyncItemResult();
        item.setJtUserId(jtUserId);
        item.setPersonName(personName);
        if (StringUtils.isBlank(cardNo)) {
            item.setStatus("SKIP");
            item.setMessage("身份证号为空");
            log.warn("[交工人员库同步] SKIP jtUserId={}, personName={}, reason=身份证号为空", jtUserId, personName);
            summary.setSkipCount(summary.getSkipCount() + 1);
            summary.getItems().add(item);
            return;
        }
        if (StringUtils.isBlank(jtUserId)) {
            item.setStatus("SKIP");
            item.setMessage("jtUserId 为空，无法拉子接口写库");
            log.warn("[交工人员库同步] SKIP cardno={}, personName={}, reason=jtUserId 为空", cardNo, personName);
            summary.setSkipCount(summary.getSkipCount() + 1);
            summary.getItems().add(item);
            return;
        }
        String existingPhid = findPhidByCardNo(cardNo);
        try {
            String mainPhid;
            if (StringUtils.isNotBlank(existingPhid)) {
                mainPhid = empDbWriter.updateExistingEmployee(existingPhid, person, jtUserId);
                item.setStatus("SUCCESS");
                item.setOperation("UPDATE");
                item.setMessage("已更新（仅交工映射字段）");
                summary.setUpdateCount(summary.getUpdateCount() + 1);
                log.info("[交工人员库同步] UPDATE cardno={}, mainPhid={}, jtUserId={}", cardNo, mainPhid, jtUserId);
            } else {
                mainPhid = empDbWriter.writeNewEmployee(person, jtUserId);
                item.setStatus("SUCCESS");
                item.setOperation("INSERT");
                item.setMessage("已新增");
                summary.setInsertCount(summary.getInsertCount() + 1);
                log.info("[交工人员库同步] INSERT cardno={}, mainPhid={}, jtUserId={}", cardNo, mainPhid, jtUserId);
            }
            item.setI8Phid(mainPhid);
            summary.setSuccessCount(summary.getSuccessCount() + 1);
        } catch (RuntimeException e) {
            log.error("[交工人员库同步] 写库失败 cardno={}, jtUserId={}", cardNo, jtUserId, e);
            item.setStatus("FAIL");
            item.setMessage(e.getMessage());
            summary.setFailCount(summary.getFailCount() + 1);
        }
        summary.getItems().add(item);
    }

    private String findPhidByCardNo(String cardNo) {
        List<String> phids = jdbcTemplate.queryForList(
                "select phid from hr_epm_main where cardno = ? limit 1",
                String.class,
                cardNo.trim());
        return phids.isEmpty() || phids.get(0) == null ? "" : phids.get(0).trim();
    }
}