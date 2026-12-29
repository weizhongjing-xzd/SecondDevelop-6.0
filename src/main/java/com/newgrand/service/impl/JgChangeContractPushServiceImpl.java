package com.newgrand.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newgrand.config.SrtCgiProperties;
import com.newgrand.domain.model.Fg3User;
import com.newgrand.domain.model.FgFcur;
import com.newgrand.domain.model.FgOrglist;
import com.newgrand.domain.model.HrEpmMain;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.model.Pcm3CntChangeM;
import com.newgrand.domain.model.Pcm3CntM;
import com.newgrand.domain.model.Pcm3CntPtypeparam;
import com.newgrand.mapper.ContractPushSupportMapper;
import com.newgrand.mapper.Fg3OrglistMapper;
import com.newgrand.mapper.Fg3UserMapper;
import com.newgrand.mapper.FgFcurMapper;
import com.newgrand.mapper.HrEpmMainMapper;
import com.newgrand.mapper.Pcm3CntChangeMMapper;
import com.newgrand.mapper.Pcm3CntMMapper;
import com.newgrand.mapper.Pcm3CntPtypeparamMapper;
import com.newgrand.service.JgChangeContractPushService;
import com.newgrand.service.SrtCgiApiClient;
import com.newgrand.util.AttachmentSizeBytesParser;
import com.newgrand.util.ContractAttachmentPreviewUrlHelper;
import com.newgrand.util.ContractPushJgTestStub;
import com.newgrand.util.SrtCgiResponseParser;
import com.newgrand.utils.DateUtil;
import com.newgrand.utils.i8util.I8ResultUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class JgChangeContractPushServiceImpl implements JgChangeContractPushService {

    private static final String SOURCE_SYSTEM = "yttjht";
    private static final String APP_STATUS_APPROVED = "1";
    private static final String KEY_PROJECT_USER_ZDXM = "8";
    private static final String ASR_TABLE_CHANGE = "pcm3_cnt_change_m";
    private static final int DEFAULT_SEAL_PLAN_COUNT = 3;
    private static final String DEFAULT_CONTRACT_DES = "备注";

    private final Pcm3CntChangeMMapper pcm3CntChangeMMapper;
    private final Pcm3CntMMapper pcm3CntMMapper;
    private final Pcm3CntPtypeparamMapper pcm3CntPtypeparamMapper;
    private final Fg3OrglistMapper fg3OrglistMapper;
    private final Fg3UserMapper fg3UserMapper;
    private final HrEpmMainMapper hrEpmMainMapper;
    private final FgFcurMapper fgFcurMapper;
    private final ContractPushSupportMapper contractPushSupportMapper;
    private final SrtCgiApiClient srtCgiApiClient;
    private final SrtCgiProperties srtCgiProperties;

    @Value("${i8.contract-attachment-file-base-url}")
    private String contractAttachmentFileBaseUrl;

    @Override
    public I8ReturnModel pushToJg(String changePhid) {
        log.info("[交工变更合同推送] 开始 phid={}", changePhid);
        if (StringUtils.isBlank(changePhid)) {
            return I8ResultUtil.error("变更单 phid 不能为空");
        }
        Pcm3CntChangeM change = pcm3CntChangeMMapper.selectById(changePhid.trim());
        if (change == null) {
            log.warn("[交工变更合同推送] 变更单不存在 phid={}", changePhid);
            return I8ResultUtil.error("未找到变更单：" + changePhid);
        }
        log.info("[交工变更合同推送] 加载变更单 phid={}, billNo={}, phidCnt={}, appStatus={}, userZdxm={}",
                change.getPhid(), change.getBillNo(), change.getPhidCnt(),
                change.getAppStatus(), change.getUserZdxm());
        String preCheck = validatePushPrecondition(change);
        if (preCheck != null) {
            log.warn("[交工变更合同推送] 前置校验未通过 phid={}, billNo={}, reason={}",
                    change.getPhid(), change.getBillNo(), preCheck);
            return I8ResultUtil.error(preCheck);
        }
        try {
            log.info("[交工变更合同推送] 开始组装报文 phid={}, billNo={}", change.getPhid(), change.getBillNo());
            JSONObject payload = buildPayload(change);
            // TODO(联调临时) 映射完成后删除本行及 ContractPushJgTestStub
            ContractPushJgTestStub.applyChangeContract(payload);
            log.info("[交工变更合同推送] 报文组装完成 phid={}, billNo={}", change.getPhid(), change.getBillNo());
            logPayloadSummary(change.getPhid(), payload);
            String json = payload.toJSONString();
            log.info("[交工变更合同推送] 调用 CGI 1.6 path={}, payloadBytes={}",
                    srtCgiProperties.getChangeContractPushJgPath(), json.length());
            String raw = srtCgiApiClient.postJson(srtCgiProperties.getChangeContractPushJgPath(), json);
            I8ReturnModel jgResult = parseChangeContractJgResponse(raw, changePhid);
            if (!Boolean.TRUE.equals(jgResult.getIsOk())) {
                return jgResult;
            }
            String jgContractId = extractJgContractId(jgResult.getData());
            if (StringUtils.isBlank(jgContractId)) {
                log.warn("[交投变更合同推送] 交工已成功但未返回 jgContractId，无法调用 1.7 phid={}", changePhid);
                return I8ResultUtil.error("交工变更推送成功但未返回 jgContractId，无法推交投");
            }
            return pushChangeContractToJt(changePhid, jgContractId, jgResult.getData());
        } catch (RuntimeException e) {
            log.error("[交工变更合同推送] 失败 phid={}, billNo={}", changePhid, change.getBillNo(), e);
            return I8ResultUtil.error(e.getMessage());
        }
    }

    private String validatePushPrecondition(Pcm3CntChangeM change) {
        if (!APP_STATUS_APPROVED.equals(StringUtils.trimToEmpty(change.getAppStatus()))) {
            return "不满足推送条件：app_status 须为 1，当前为 " + change.getAppStatus();
        }
        String userZdxm = resolveUserZdxm(change);
        if (!KEY_PROJECT_USER_ZDXM.equals(userZdxm)) {
            return "不满足推送条件：user_zdxm 须为 8（重点项目），当前为 " + userZdxm;
        }
        if (StringUtils.isBlank(change.getPhidCnt())) {
            return "不满足推送条件：未关联原合同 phid_cnt";
        }
        return null;
    }

    private String resolveUserZdxm(Pcm3CntChangeM change) {
        if (StringUtils.isNotBlank(change.getUserZdxm())) {
            return StringUtils.trimToEmpty(change.getUserZdxm());
        }
        Pcm3CntM main = pcm3CntMMapper.selectById(change.getPhidCnt());
        if (main != null && StringUtils.isNotBlank(main.getUserZdxm())) {
            return StringUtils.trimToEmpty(main.getUserZdxm());
        }
        return "";
    }

    private JSONObject buildPayload(Pcm3CntChangeM c) {
        JSONObject root = new JSONObject(true);
        root.put("sourceSystem", SOURCE_SYSTEM);
        root.put("sealPlanList", buildSealPlanList(c));
        root.put("fileList", buildFileList(c));
        JSONArray performPlans = buildPerformPlanList(c);
        if (!performPlans.isEmpty()) {
            root.put("performPlanList", performPlans);
        }
        root.put("sourceSystemContractId", str(c.getPhidCnt()));
        root.put("sourceSystemChangeContractCode", str(c.getBillNo()));
        root.put("contractName", str(c.getBillName()));
        root.put("changeReason", "changeReason07");
        root.put("responsibilityAnalysis", "not involved");
        putOperator(root, c);
        root.put("changeExecuteType", "changeexecute02");
        root.put("contractStatus", 30);
        String billDt = formatDate(c.getBillDt());
        root.put("beginPerformDate", billDt);
        root.put("endPerformDate", billDt);
        root.put("operatorTime", billDt);
        String contractDes = resolveContractDes(c.getRemarks());
        root.put("contractDes", contractDes);
        root.put("otherContractDes", contractDes);
        root.put("priceTax", buildPriceTax(c));
        root.put("sourceSystemChangeContractId", str(c.getPhid()));
        root.put("signDate", billDt);
        root.put("delFlag", 0);
        return root;
    }

    private void putOperator(JSONObject root, Pcm3CntChangeM c) {
        String operatorCode = "";
        String operatorName = "";
        if (StringUtils.isNotBlank(c.getCreator())) {
            Fg3User user = fg3UserMapper.selectById(c.getCreator());
            if (user != null && StringUtils.isNotBlank(user.getHrid())) {
                HrEpmMain epm = hrEpmMainMapper.selectById(user.getHrid());
                if (epm != null) {
                    operatorCode = str(epm.getBill_no());
                    operatorName = str(epm.getBill_name());
                }
            }
        }
        root.put("operatorCode", operatorCode);
        root.put("operatorOrgCode", "");
        root.put("operatorName", operatorName);
    }

    private JSONArray buildSealPlanList(Pcm3CntChangeM c) {
        JSONArray list = new JSONArray();
        JSONObject seal = new JSONObject(true);
        String orgCode = resolveJgOrgCode(c.getPhidOrg());
        String orgName = resolveOrgName(c.getPhidOrg());
        seal.put("planInterfaceOrgCode", orgCode);
        seal.put("planSealType", "jituanlSeal");
        seal.put("planCount", DEFAULT_SEAL_PLAN_COUNT);
        seal.put("planInterfaceOrgName", orgName);
        seal.put("actualInterfaceOrgCode", orgCode);
        seal.put("actualSealType", "jituanlSeal");
        seal.put("actualCount", DEFAULT_SEAL_PLAN_COUNT);
        seal.put("sealCount", 1);
        seal.put("sealDate", formatDate(c.getBillDt()));
        seal.put("actualInterfaceOrgName", orgName);
        seal.put("remark", str(c.getRemarks()));
        list.add(seal);
        return list;
    }

    private JSONArray buildFileList(Pcm3CntChangeM c) {
        JSONArray list = new JSONArray();
        Map<String, Object> att = contractPushSupportMapper.selectLatestPdfAttachmentForChange(c.getPhid());
        if (att == null || att.isEmpty()) {
            list.add(emptyFileItem());
            return list;
        }
        String[] types = {"contracttext", "changeclosurescan", "changescan"};
        for (String type : types) {
            list.add(buildFileItem(c, att, type));
        }
        return list;
    }

    private JSONObject emptyFileItem() {
        JSONObject f = new JSONObject(true);
        f.put("attachBizType", 2);
        f.put("contractFileType", "");
        f.put("fileName", "");
        f.put("fileSize", 0);
        f.put("fileUrl", "");
        f.put("fileType", "");
        f.put("creatorName", "");
        f.put("createTime", "");
        return f;
    }

    private JSONObject buildFileItem(Pcm3CntChangeM c, Map<String, Object> att, String contractFileType) {
        JSONObject f = new JSONObject(true);
        String fileName = str(att.get("asr_name"));
        String asrFid = str(att.get("asr_fid"));
        f.put("attachBizType", 2);
        f.put("contractFileType", contractFileType);
        f.put("fileName", fileName);
        f.put("fileSize", AttachmentSizeBytesParser.parseAsrSizeBytes(att.get("asr_size"), 0));
        f.put("fileUrl", buildFileUrl(asrFid, fileName));
        f.put("fileType", ContractAttachmentPreviewUrlHelper.extensionFromFileName(fileName));
        f.put("creatorName", str(att.get("asr_fillname")));
        f.put("createTime", DateUtil.formatDateTimeForApi(att.get("asr_filldt")));
        return f;
    }

    private String buildFileUrl(String asrFid, String attachmentFileName) {
        return ContractAttachmentPreviewUrlHelper.buildFileUrl(
                contractAttachmentFileBaseUrl, asrFid, attachmentFileName);
    }

    private JSONArray buildPerformPlanList(Pcm3CntChangeM c) {
        JSONArray list = new JSONArray();
        if (StringUtils.isBlank(c.getPhidCnt())) {
            return list;
        }
        String planDate = resolvePerformPlanDateFromSignDt(c.getBillDt());
        List<Pcm3CntPtypeparam> rows = pcm3CntPtypeparamMapper.selectList(
                new LambdaQueryWrapper<Pcm3CntPtypeparam>().eq(Pcm3CntPtypeparam::getPhidCnt, c.getPhidCnt()));
        if (rows == null || rows.isEmpty()) {
            return list;
        }
        for (Pcm3CntPtypeparam row : rows) {
            list.add(buildPerformPlanItem(c.getPhidCnt(), row, planDate));
        }
        return list;
    }

    private JSONObject buildPerformPlanItem(String phidCnt, Pcm3CntPtypeparam row, String planDate) {
        JSONObject p = new JSONObject(true);
        String name = str(row.getNameNew());
        p.put("baseName", name);
        p.put("planDate", planDate);
        p.put("moneyType", resolveMoneyType(name));
        p.put("amountProp", amountPropAsPercentIntegerOrNull(row.getBalPercentNew()));
        p.put("moneyAmount", decimal(row.getBalAmtFcNew()));
        Integer percentInt = amountPropAsPercentIntegerOrNull(row.getBalPercentNew());
        p.put("moneyCondition", name + (percentInt != null ? percentInt : ""));
        p.put("sourceSystemId", phidCnt);
        return p;
    }

    private JSONObject buildPriceTax(Pcm3CntChangeM c) {
        JSONObject tax = new JSONObject(true);
        tax.put("priceChange", resolvePriceChange(c.getNewCntAmtVat(), c.getOriCntAmtVat()));
        tax.put("currencyType", resolveCurrencyCode(c.getPhidFcur()));
        tax.put("amountIncludingTax", decimalOrNull(c.getAmtVatFc()));
        tax.put("changeAmount", decimalOrNull(c.getAmtFc()));
        return tax;
    }

    private static String resolvePriceChange(BigDecimal newVat, BigDecimal oriVat) {
        BigDecimal n = newVat == null ? BigDecimal.ZERO : newVat;
        BigDecimal o = oriVat == null ? BigDecimal.ZERO : oriVat;
        int cmp = n.compareTo(o);
        if (cmp > 0) {
            return "increasePrice";
        }
        if (cmp < 0) {
            return "reductionPrice";
        }
        return "noPrice";
    }

    private String resolveJgOrgCode(String orgPhid) {
        if (StringUtils.isBlank(orgPhid)) {
            return "";
        }
        FgOrglist org = fg3OrglistMapper.selectById(orgPhid);
        return org != null ? str(org.getUser_jgorgid()) : "";
    }

    private String resolveOrgName(String orgPhid) {
        if (StringUtils.isBlank(orgPhid)) {
            return "";
        }
        FgOrglist org = fg3OrglistMapper.selectById(orgPhid);
        return org != null ? str(org.getOname()) : "";
    }

    private String resolveCurrencyCode(String phidFcur) {
        if (StringUtils.isBlank(phidFcur)) {
            return "";
        }
        FgFcur fcur = fgFcurMapper.selectById(phidFcur);
        return fcur != null ? str(fcur.getFc_code()) : "";
    }

    private String resolveMoneyType(String name) {
        if ("预付款".equals(name)) {
            return "paymentNature01";
        }
        if ("质保金".equals(name)) {
            return "paymentNature02";
        }
        if (StringUtils.isBlank(name)) {
            return "";
        }
        return "paymentNature03";
    }

    private I8ReturnModel pushChangeContractToJt(String changePhid, String jgContractId, Object jgData) {
        JSONObject body = new JSONObject(true);
        body.put("sourceSystem", SOURCE_SYSTEM);
        body.put("contractId", jgContractId);
        String jtJson = body.toJSONString();
        log.info("[交投变更合同推送] 调用 CGI 1.7 path={}, contractId={}, phid={}",
                srtCgiProperties.getChangeContractPushJtPath(), jgContractId, changePhid);
        String raw = srtCgiApiClient.postJson(srtCgiProperties.getChangeContractPushJtPath(), jtJson);
        return parseChangeContractJtResponse(raw, changePhid, jgData);
    }

    private I8ReturnModel parseChangeContractJgResponse(String raw, String changePhid) {
        JSONObject root = JSON.parseObject(raw);
        if (SrtCgiResponseParser.isEnvelopeFailure(root)
                || SrtCgiResponseParser.isBusinessFailure(root)) {
            log.warn("[交工变更合同推送] CGI 1.6 业务失败 phid={}, code={}, ok={}, msg={}",
                    changePhid, SrtCgiResponseParser.resolveCode(root),
                    root != null ? root.getBoolean("ok") : null, SrtCgiResponseParser.message(root));
            I8ReturnModel err = I8ResultUtil.error("交工变更推送失败：" + SrtCgiResponseParser.message(root));
            err.setIsOk(false);
            err.setErrorCode("F");
            return err;
        }
        Object data = root.get("data");
        log.info("[交工变更合同推送] 成功 phid={}, jgData={}", changePhid, data);
        I8ReturnModel model = new I8ReturnModel();
        model.setIsOk(true);
        model.setMessage("交工变更推送成功");
        model.setPhid(changePhid);
        model.setData(data);
        return model;
    }

    private I8ReturnModel parseChangeContractJtResponse(String raw, String changePhid, Object jgData) {
        JSONObject root = JSON.parseObject(raw);
        if (SrtCgiResponseParser.isEnvelopeFailure(root)
                || SrtCgiResponseParser.isBusinessFailure(root)) {
            log.warn("[交投变更合同推送] CGI 1.7 业务失败 phid={}, code={}, ok={}, msg={}",
                    changePhid, SrtCgiResponseParser.resolveCode(root),
                    root != null ? root.getBoolean("ok") : null, SrtCgiResponseParser.message(root));
            I8ReturnModel err = I8ResultUtil.error("交工变更推送成功，交投变更推送失败：" + SrtCgiResponseParser.message(root));
            err.setIsOk(false);
            err.setErrorCode("F");
            JSONObject partial = new JSONObject(true);
            partial.put("jg", jgData);
            err.setData(partial);
            err.setPhid(changePhid);
            return err;
        }
        Object jtData = root.get("data");
        log.info("[交投变更合同推送] 成功 phid={}, jtData={}", changePhid, jtData);
        JSONObject combined = new JSONObject(true);
        combined.put("jg", jgData);
        combined.put("jt", jtData);
        I8ReturnModel model = new I8ReturnModel();
        model.setIsOk(true);
        model.setMessage("交工、交投变更推送成功");
        model.setPhid(changePhid);
        model.setData(combined);
        return model;
    }

    private static String extractJgContractId(Object data) {
        return extractStringFieldFromData(data, "jgContractId");
    }

    private static String extractStringFieldFromData(Object data, String field) {
        if (data == null || StringUtils.isBlank(field)) {
            return "";
        }
        if (data instanceof JSONObject) {
            return StringUtils.trimToEmpty(((JSONObject) data).getString(field));
        }
        JSONObject asJson = JSON.parseObject(JSON.toJSONString(data));
        return asJson == null ? "" : StringUtils.trimToEmpty(asJson.getString(field));
    }

    private void logPayloadSummary(String phid, JSONObject payload) {
        JSONArray fileList = payload.getJSONArray("fileList");
        JSONArray performPlanList = payload.getJSONArray("performPlanList");
        JSONObject priceTax = payload.getJSONObject("priceTax");
        String firstFileName = "";
        if (fileList != null && !fileList.isEmpty()) {
            JSONObject f = fileList.getJSONObject(0);
            if (f != null) {
                firstFileName = str(f.getString("fileName"));
            }
        }
        log.info("[交工变更合同推送] 报文摘要 phid={}, sourceSystemChangeContractCode={}, sourceSystemContractId={}, "
                        + "operatorCode={}, fileListSize={}, firstFileName={}, performPlanListSize={}, "
                        + "priceChange={}, currencyType={}",
                phid,
                payload.getString("sourceSystemChangeContractCode"),
                payload.getString("sourceSystemContractId"),
                payload.getString("operatorCode"),
                fileList != null ? fileList.size() : 0,
                firstFileName,
                performPlanList != null ? performPlanList.size() : 0,
                priceTax != null ? priceTax.get("priceChange") : null,
                priceTax != null ? priceTax.get("currencyType") : null);
        if (log.isDebugEnabled()) {
            log.debug("[交工变更合同推送] 完整报文 phid={}, payload={}", phid, payload.toJSONString());
        }
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static BigDecimal decimal(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    private static BigDecimal decimalOrNull(BigDecimal v) {
        return v;
    }

    /** 库内比例（如 0.8）→ 交工 amountProp 整数（80）；空则 null */
    private static Integer amountPropAsPercentIntegerOrNull(BigDecimal fraction) {
        if (fraction == null) {
            return null;
        }
        return fraction.multiply(new BigDecimal("100"))
                .setScale(0, RoundingMode.HALF_UP)
                .intValue();
    }

    private static Integer parseIntegerOrNull(String v) {
        if (StringUtils.isBlank(v)) {
            return null;
        }
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** planDate：与主合同一致，签订日期加一年（变更单为 bill_dt，格式 yyyy-MM-dd） */
    private static String resolvePerformPlanDateFromSignDt(Date signDt) {
        if (signDt == null) {
            return "";
        }
        return formatDate(DateUtil.plusYears(signDt, 1));
    }

    private static String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

    private static String resolveContractDes(String remarks) {
        return StringUtils.isNotBlank(remarks) ? remarks.trim() : DEFAULT_CONTRACT_DES;
    }

}