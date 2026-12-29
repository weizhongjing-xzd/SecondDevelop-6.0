package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.newgrand.config.JgWiseHrProperties;
import com.newgrand.service.FgSimpleDataResolver;
import com.newgrand.service.I8PhidAllocator;
import com.newgrand.service.JgWiseHrClient;
import com.newgrand.service.JgWiseHrEmpDbWriter;
import com.newgrand.service.NationPhidResolver;
import com.newgrand.util.HrEpmJdbcInsertHelper;
import com.newgrand.util.HrEpmJdbcUpdateHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class JgWiseHrEmpDbWriterImpl implements JgWiseHrEmpDbWriter {

    private static final String T_MAIN = "hr_epm_main";
    private static final String T_BASE = "hr_epm_base";
    private static final String T_LINK = "hr_epm_link";
    private static final String T_WORK = "hr_epm_work";
    private static final String T_EDU = "hr_epm_edu";
    private static final String T_USER_THREE = "hr3_epm_userthree";
    private static final String T_USER_FOUR = "hr3_epm_userfour";
    private static final String T_PARTY = "hr_epm_party_relation";

    /**
     * TODO(交工提供 findAllPolitical 可用路径后改为 true)：现网该接口 404，暂不拉取、不写 hr_epm_party_relation。
     */
    private static final boolean SYNC_POLITICAL_FROM_JG = false;

    private final JgWiseHrProperties properties;
    private final JgWiseHrClient jgWiseHrClient;
    private final JdbcTemplate jdbcTemplate;
    private final FgSimpleDataResolver fgSimpleDataResolver;
    private final NationPhidResolver nationPhidResolver;
    private final I8PhidAllocator phidAllocator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String writeNewEmployee(JSONObject person, String jtUserId) {
        String personName = str(person, "personName");
        String cardNo = str(person, "credentialsID");
        log.info("[交工人员写库] 开始 jtUserId={}, personName={}, cardno={}", jtUserId, personName, cardNo);
        String mainPhid = phidAllocator.allocateOne(T_MAIN);
        log.info("[交工人员写库] main phid={} jtUserId={}", mainPhid, jtUserId);
        insertMain(mainPhid, person);
        insertBase(mainPhid, person);
        insertLink(mainPhid, person);
        insertWorkRows(mainPhid, jtUserId);
        insertEduRows(mainPhid, jtUserId);
        insertUserThreeRows(mainPhid, jtUserId);
        insertUserFourRows(mainPhid, jtUserId);
        insertPartyRows(mainPhid, jtUserId);
        log.info("[交工人员写库] 完成 jtUserId={}, mainPhid={}", jtUserId, mainPhid);
        return mainPhid;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public String updateExistingEmployee(String mainPhid, JSONObject person, String jtUserId) {
        String personName = str(person, "personName");
        String cardNo = str(person, "credentialsID");
        log.info("[交工人员写库] 更新开始 mainPhid={}, jtUserId={}, personName={}, cardno={}",
                mainPhid, jtUserId, personName, cardNo);
        HrEpmJdbcUpdateHelper.update(jdbcTemplate, T_MAIN, "phid", mainPhid, mainMappedColumns(person, false));
        syncBaseRow(mainPhid, person);
        syncLinkRow(mainPhid, person);
        deleteChildRowsByPphid(mainPhid);
        insertWorkRows(mainPhid, jtUserId);
        insertEduRows(mainPhid, jtUserId);
        insertUserThreeRows(mainPhid, jtUserId);
        insertUserFourRows(mainPhid, jtUserId);
        insertPartyRows(mainPhid, jtUserId);
        log.info("[交工人员写库] 更新完成 jtUserId={}, mainPhid={}", jtUserId, mainPhid);
        return mainPhid;
    }

    /**
     * @param includeBillNo 新增时为 true（bill_no ← jtUserId）；更新时为 false，保留 i8 原 bill_no
     */
    private Map<String, Object> mainMappedColumns(JSONObject p, boolean includeBillNo) {
        Map<String, Object> cols = new LinkedHashMap<>();
        if (includeBillNo) {
            put(cols, "bill_no", str(p, "jtUserId"));
        }
        put(cols, "user_jgbm", str(p, "jtUserId"));
        put(cols, "bill_name", str(p, "personName"));
        put(cols, "remark", str(p, "remark"));
        put(cols, "evername", str(p, "nameUsed1"));
        put(cols, "cardno", str(p, "credentialsID"));
        put(cols, "sexno", mapSex(str(p, "genderText")));
        put(cols, "cardtype", fgSimpleDataResolver.resolvePhidOrEmpty("certtype", str(p, "validCredentialsTypeText")));
        return cols;
    }

    private Map<String, Object> baseMappedColumns(JSONObject p) {
        Map<String, Object> cols = new LinkedHashMap<>();
        put(cols, "birthday", formatDate(p.get("birthday")));
        put(cols, "political", fgSimpleDataResolver.resolvePhidOrEmpty("political", str(p, "politicalAffiliationText")));
        put(cols, "folk", fgSimpleDataResolver.resolvePhidOrEmpty("folk", str(p, "ethnicGroupText")));
        put(cols, "chealth", fgSimpleDataResolver.resolvePhidOrEmpty("healthtype", str(p, "healthName")));
        put(cols, "regiplace", str(p, "registeredResidencePlaceText"));
        put(cols, "rprtype", fgSimpleDataResolver.resolvePhidOrEmpty("rprtype", str(p, "registeredResidentTypeText")));
        put(cols, "nation", nationPhidResolver.resolvePhidOrEmpty(str(p, "nationalityText")));
        return cols;
    }

    private Map<String, Object> linkMappedColumns(JSONObject p) {
        Map<String, Object> cols = new LinkedHashMap<>();
        put(cols, "nativeplace", str(p, "nativePlaceText"));
        put(cols, "nowplace", str(p, "homeAddress"));
        put(cols, "mobile1", str(p, "mobilePhone"));
        return cols;
    }

    private void insertMain(String mainPhid, JSONObject p) {
        Map<String, Object> cols = new LinkedHashMap<>();
        cols.put("phid", mainPhid);
        cols.putAll(mainMappedColumns(p, true));
        HrEpmJdbcInsertHelper.insert(jdbcTemplate, T_MAIN, cols);
    }

    private void insertBase(String mainPhid, JSONObject p) {
        String phid = phidAllocator.allocateOne(T_BASE);
        Map<String, Object> cols = new LinkedHashMap<>();
        cols.put("phid", phid);
        cols.put("pphid", mainPhid);
        cols.putAll(baseMappedColumns(p));
        HrEpmJdbcInsertHelper.insert(jdbcTemplate, T_BASE, cols);
    }

    private void insertLink(String mainPhid, JSONObject p) {
        String phid = phidAllocator.allocateOne(T_LINK);
        Map<String, Object> cols = new LinkedHashMap<>();
        cols.put("phid", phid);
        cols.put("pphid", mainPhid);
        cols.putAll(linkMappedColumns(p));
        HrEpmJdbcInsertHelper.insert(jdbcTemplate, T_LINK, cols);
    }

    private void syncBaseRow(String mainPhid, JSONObject p) {
        String rowPhid = findChildPhidByPphid(T_BASE, mainPhid);
        if (StringUtils.isBlank(rowPhid)) {
            insertBase(mainPhid, p);
            return;
        }
        HrEpmJdbcUpdateHelper.update(jdbcTemplate, T_BASE, "phid", rowPhid, baseMappedColumns(p));
    }

    private void syncLinkRow(String mainPhid, JSONObject p) {
        String rowPhid = findChildPhidByPphid(T_LINK, mainPhid);
        if (StringUtils.isBlank(rowPhid)) {
            insertLink(mainPhid, p);
            return;
        }
        HrEpmJdbcUpdateHelper.update(jdbcTemplate, T_LINK, "phid", rowPhid, linkMappedColumns(p));
    }

    private String findChildPhidByPphid(String table, String pphid) {
        List<String> phids = jdbcTemplate.queryForList(
                "select phid from " + table + " where pphid = ? limit 1",
                String.class,
                pphid);
        return phids.isEmpty() || phids.get(0) == null ? "" : phids.get(0).trim();
    }

    private void deleteChildRowsByPphid(String mainPhid) {
        jdbcTemplate.update("delete from " + T_WORK + " where pphid = ?", mainPhid);
        jdbcTemplate.update("delete from " + T_EDU + " where pphid = ?", mainPhid);
        jdbcTemplate.update("delete from " + T_USER_THREE + " where pphid = ?", mainPhid);
        jdbcTemplate.update("delete from " + T_USER_FOUR + " where pphid = ?", mainPhid);
        if (SYNC_POLITICAL_FROM_JG) {
            jdbcTemplate.update("delete from " + T_PARTY + " where pphid = ?", mainPhid);
        }
    }

    private void insertWorkRows(String mainPhid, String jtUserId) {
        JSONArray rows = jgWiseHrClient.fetchAllByJtUserId(properties.getFindAllWorkExperiencePath(), jtUserId);
        log.info("[交工人员写库] 工作经历 mainPhid={}, jtUserId={}, rows={}", mainPhid, jtUserId, rows.size());
        for (int i = 0; i < rows.size(); i++) {
            insertWorkRow(mainPhid, rows.getJSONObject(i));
        }
    }

    private void insertWorkRow(String mainPhid, JSONObject r) {
        String phid = phidAllocator.allocateOne(T_WORK);
        Map<String, Object> cols = new LinkedHashMap<>();
        cols.put("phid", phid);
        cols.put("pphid", mainPhid);
        put(cols, "bdt", formatDate(r.get("startDate")));
        put(cols, "corpname", str(r, "orgName"));
        put(cols, "indept", str(r, "deptName"));
        put(cols, "inposition", str(r, "postName"));
        put(cols, "edt", formatDate(r.get("changeDate")));
        put(cols, "memo", str(r, "remark"));
        insertChildIfAny(T_WORK, cols);
    }

    private void insertEduRows(String mainPhid, String jtUserId) {
        JSONArray rows = jgWiseHrClient.fetchAllByJtUserId(properties.getFindAllEducationalPath(), jtUserId);
        log.info("[交工人员写库] 学历 mainPhid={}, jtUserId={}, rows={}", mainPhid, jtUserId, rows.size());
        for (int i = 0; i < rows.size(); i++) {
            JSONObject r = rows.getJSONObject(i);
            String phid = phidAllocator.allocateOne(T_EDU);
            Map<String, Object> cols = new LinkedHashMap<>();
            cols.put("phid", phid);
            cols.put("pphid", mainPhid);
            put(cols, "bdt", formatDate(r.get("admissionTime")));
            put(cols, "eduorg", str(r, "graduationCollege"));
            put(cols, "edugrade", resolveDictPhid("degree", str(r, "educationalBackgroundText")));
            put(cols, "edusystem", fgSimpleDataResolver.resolvePhidOrEmpty("edusystem", str(r, "schoolSystemText")));
            put(cols, "edt", formatDate(r.get("graduationTime")));
            put(cols, "spec", str(r, "professionName"));
            put(cols, "degree", resolveDictPhid("degree", str(r, "educationalLevelText")));
            put(cols, "ifhightestdegree", mapHighestFlag(str(r, "whetherHighestEducationalText")));
            insertChildIfAny(T_EDU, cols);
        }
    }

    private void insertUserThreeRows(String mainPhid, String jtUserId) {
        JSONArray rows = jgWiseHrClient.fetchAllByJtUserId(properties.getFindAllProfessionalPath(), jtUserId);
        log.info("[交工人员写库] 专业技术资格 mainPhid={}, jtUserId={}, rows={}", mainPhid, jtUserId, rows.size());
        for (int i = 0; i < rows.size(); i++) {
            JSONObject r = rows.getJSONObject(i);
            String phid = phidAllocator.allocateOne(T_USER_THREE);
            Map<String, Object> cols = new LinkedHashMap<>();
            cols.put("phid", phid);
            cols.put("pphid", mainPhid);
            put(cols, "user_0002", str(r, "professionalQualificationMajorText"));
            put(cols, "user_0003", str(r, "levelOfProfessionalPositionText"));
            put(cols, "user_0004", str(r, "certificateCode"));
            put(cols, "user_0005", str(r, "evaluationUnitName"));
            put(cols, "user_0006", str(r, "whetherHighestPositionText"));
            put(cols, "user_0007", str(r, "note"));
            put(cols, "user_0008", str(r, "professionalQualificationTitleText"));
            put(cols, "user_0009", str(r, "professionalQualificationTypeText"));
            put(cols, "user_0010", str(r, "professionalPositionText"));
            put(cols, "user_0011", formatDate(r.get("qualifyingTime")));
            insertChildIfAny(T_USER_THREE, cols);
        }
    }

    private void insertUserFourRows(String mainPhid, String jtUserId) {
        JSONArray rows = jgWiseHrClient.fetchAllByJtUserId(properties.getFindAllSkillLevelPath(), jtUserId);
        log.info("[交工人员写库] 技能等级 mainPhid={}, jtUserId={}, rows={}", mainPhid, jtUserId, rows.size());
        for (int i = 0; i < rows.size(); i++) {
            JSONObject r = rows.getJSONObject(i);
            String phid = phidAllocator.allocateOne(T_USER_FOUR);
            Map<String, Object> cols = new LinkedHashMap<>();
            cols.put("phid", phid);
            cols.put("pphid", mainPhid);
            put(cols, "user_0002", str(r, "certificateCode"));
            put(cols, "user_0003", str(r, "occupationNameText"));
            put(cols, "user_0004", formatDate(r.get("timeOfQualification")));
            put(cols, "user_0005", str(r, "note"));
            put(cols, "user_0006", str(r, "levelOfSkillQualificationText"));
            put(cols, "user_0007", str(r, "identificationAgencyNameText"));
            insertChildIfAny(T_USER_FOUR, cols);
        }
    }

    private void insertPartyRows(String mainPhid, String jtUserId) {
        if (!SYNC_POLITICAL_FROM_JG) {
            log.info("[交工人员写库] 政治面貌 findAllPolitical 暂未对接(接口404)，跳过 hr_epm_party_relation mainPhid={}, jtUserId={}",
                    mainPhid, jtUserId);
            return;
        }
        JSONArray rows = jgWiseHrClient.fetchAllByJtUserId(properties.getFindAllPoliticalPath(), jtUserId);
        log.info("[交工人员写库] 党派关系 mainPhid={}, jtUserId={}, rows={}", mainPhid, jtUserId, rows.size());
        for (int i = 0; i < rows.size(); i++) {
            JSONObject r = rows.getJSONObject(i);
            String phid = phidAllocator.allocateOne(T_PARTY);
            Map<String, Object> cols = new LinkedHashMap<>();
            cols.put("phid", phid);
            cols.put("pphid", mainPhid);
            put(cols, "politics_status", fgSimpleDataResolver.resolvePhidOrEmpty("political", str(r, "politicalAffiliationText")));
            put(cols, "join_organization_dt", formatDate(r.get("participateDate")));
            insertChildIfAny(T_PARTY, cols);
        }
    }

    private void insertChildIfAny(String table, Map<String, Object> cols) {
        if (cols.size() <= 2) {
            return;
        }
        HrEpmJdbcInsertHelper.insert(jdbcTemplate, table, cols);
    }

    private static void put(Map<String, Object> cols, String key, String value) {
        if (StringUtils.isNotBlank(value)) {
            cols.put(key, value);
        }
    }

    private static String str(JSONObject o, String key) {
        if (o == null) {
            return "";
        }
        return StringUtils.trimToEmpty(o.getString(key));
    }

    /** i8 hr_epm_main.sexno：男=1，女=2 */
    private static String mapSex(String genderText) {
        if (genderText.contains("女")) {
            return "2";
        }
        if (genderText.contains("男")) {
            return "1";
        }
        return "";
    }

    /** 交工占位文案不写库；其余按 fg_simple_data 解析 phid */
    private String resolveDictPhid(String cType, String text) {
        if (isNonDictLabel(text)) {
            return "";
        }
        return fgSimpleDataResolver.resolvePhidOrEmpty(cType, text);
    }

    private static boolean isNonDictLabel(String text) {
        if (StringUtils.isBlank(text)) {
            return true;
        }
        String t = text.trim();
        return "无".equals(t) || "暂无".equals(t) || "/".equals(t) || "-".equals(t) || "—".equals(t);
    }

    private static String mapHighestFlag(String text) {
        if (StringUtils.isBlank(text)) {
            return "";
        }
        if (text.contains("是") || text.contains("最高") || "1".equals(text.trim())) {
            return "1";
        }
        return "";
    }

    private static String formatDate(Object value) {
        if (value == null) {
            return "";
        }
        if (value instanceof Date) {
            return new SimpleDateFormat("yyyy-MM-dd").format((Date) value);
        }
        String s = String.valueOf(value).trim();
        return s.length() >= 10 ? s.substring(0, 10) : s;
    }
}