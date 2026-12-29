package com.newgrand.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newgrand.config.SrtCgiProperties;
import com.newgrand.domain.model.Fg3Enterprise;
import com.newgrand.domain.model.Fg3User;
import com.newgrand.domain.model.FgFcur;
import com.newgrand.domain.model.FgOrglist;
import com.newgrand.domain.model.HrEpmMain;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.model.Pcm3CntD;
import com.newgrand.domain.model.Pcm3CntM;
import com.newgrand.domain.model.Pcm3CntPtypeparam;
import com.newgrand.mapper.ContractPushSupportMapper;
import com.newgrand.mapper.Fg3EnterpriseMapper;
import com.newgrand.mapper.Fg3OrglistMapper;
import com.newgrand.mapper.Fg3UserMapper;
import com.newgrand.mapper.FgFcurMapper;
import com.newgrand.mapper.HrEpmMainMapper;
import com.newgrand.mapper.Pcm3CntDMapper;
import com.newgrand.mapper.Pcm3CntMMapper;
import com.newgrand.mapper.Pcm3CntPtypeparamMapper;
import com.newgrand.service.JgContractTypeResolver;
import com.newgrand.service.JgMainContractPushService;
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
public class JgMainContractPushServiceImpl implements JgMainContractPushService {

    private static final String SOURCE_SYSTEM = "yttjht";
    private static final String APP_STATUS_APPROVED = "1";
    private static final String KEY_PROJECT_USER_ZDXM = "8";
    private static final String DEFAULT_SEAL_INTERFACE_ORG_CODE = "13004129";
    private static final int DEFAULT_SEAL_PLAN_COUNT = 3;
    private static final String DEFAULT_CONTRACT_DES = "备注";
    /** p_form_bs_date_s：合同类型交工编码映射（u_bz ↔ cnt_type → u_name 作 typeDataCode） */
    private static final String CONTRACT_TYPE_FORM_PPHID = "2700000000000025";

    private final Pcm3CntMMapper pcm3CntMMapper;
    private final Pcm3CntDMapper pcm3CntDMapper;
    private final Pcm3CntPtypeparamMapper pcm3CntPtypeparamMapper;
    private final Fg3OrglistMapper fg3OrglistMapper;
    private final Fg3EnterpriseMapper fg3EnterpriseMapper;
    private final Fg3UserMapper fg3UserMapper;
    private final HrEpmMainMapper hrEpmMainMapper;
    private final FgFcurMapper fgFcurMapper;
    private final ContractPushSupportMapper contractPushSupportMapper;
    private final SrtCgiApiClient srtCgiApiClient;
    private final SrtCgiProperties srtCgiProperties;
    private final JgContractTypeResolver jgContractTypeResolver;

    @Value("${i8.contract-attachment-file-base-url}")
    private String contractAttachmentFileBaseUrl;

    @Override
    public I8ReturnModel pushToJg(String contractPhid) {
        log.info("[交工主合同推送] 开始 phid={}", contractPhid);
        if (StringUtils.isBlank(contractPhid)) {
            return I8ResultUtil.error("合同 phid 不能为空");
        }
        Pcm3CntM contract = pcm3CntMMapper.selectById(contractPhid.trim());
        if (contract == null) {
            log.warn("[交工主合同推送] 合同不存在 phid={}", contractPhid);
            return I8ResultUtil.error("未找到合同：" + contractPhid);
        }
        log.info("[交工主合同推送] 加载合同 phid={}, billNo={}, billName={}, appStatus={}, userZdxm={}, billType={}",
                contract.getPhid(), contract.getBillNo(), contract.getBillName(),
                contract.getAppStatus(), contract.getUserZdxm(), contract.getBillType());
        String preCheck = validatePushPrecondition(contract);
        if (preCheck != null) {
            log.warn("[交工主合同推送] 前置校验未通过 phid={}, billNo={}, reason={}",
                    contract.getPhid(), contract.getBillNo(), preCheck);
            return I8ResultUtil.error(preCheck);
        }
        try {
            log.info("[交工主合同推送] 开始组装报文 phid={}, billNo={}（组包中会先调 CGI 1.1 合同类型）",
                    contract.getPhid(), contract.getBillNo());
            JSONObject payload = buildPayload(contract);
            // TODO(联调临时) 映射完成后删除本行及 ContractPushJgTestStub
            ContractPushJgTestStub.applyMainContract(payload);
            log.info("[交工主合同推送] 报文组装完成 phid={}, billNo={}", contract.getPhid(), contract.getBillNo());
            logPayloadSummary(contract.getPhid(), payload);
            String json = payload.toJSONString();
            log.info("[交工主合同推送] 调用 CGI 1.3 path={}, payloadBytes={}",
                    srtCgiProperties.getMainContractPushJgPath(), json.length());
            String raw = srtCgiApiClient.postJson(srtCgiProperties.getMainContractPushJgPath(), json);
            I8ReturnModel jgResult = parseMainContractJgResponse(raw, contractPhid);
            if (!Boolean.TRUE.equals(jgResult.getIsOk())) {
                return jgResult;
            }
            backfillUserJghth(contractPhid, extractJgContractCode(jgResult.getData()));
            String jgContractId = extractJgContractId(jgResult.getData());
            if (StringUtils.isBlank(jgContractId)) {
                log.warn("[交投主合同推送] 交工已成功但未返回 jgContractId，无法调用 1.4 phid={}", contractPhid);
                return I8ResultUtil.error("交工推送成功但未返回 jgContractId，无法推交投");
            }
            return pushMainContractToJt(contractPhid, jgContractId, jgResult.getData());
        } catch (RuntimeException e) {
            log.error("[交工主合同推送] 失败 phid={}, billNo={}", contractPhid, contract.getBillNo(), e);
            return I8ResultUtil.error(e.getMessage());
        }
    }

    private I8ReturnModel pushMainContractToJt(String contractPhid, String jgContractId, Object jgData) {
        JSONObject body = new JSONObject(true);
        body.put("sourceSystem", SOURCE_SYSTEM);
        body.put("contractId", jgContractId);
        String jtJson = body.toJSONString();
        log.info("[交投主合同推送] 调用 CGI 1.4 path={}, contractId={}, phid={}",
                srtCgiProperties.getMainContractPushJtPath(), jgContractId, contractPhid);
        String raw = srtCgiApiClient.postJson(srtCgiProperties.getMainContractPushJtPath(), jtJson);
        return parseMainContractJtResponse(raw, contractPhid, jgData);
    }

    private String validatePushPrecondition(Pcm3CntM contract) {
        if (!APP_STATUS_APPROVED.equals(StringUtils.trimToEmpty(contract.getAppStatus()))) {
            return "不满足推送条件：app_status 须为 1，当前为 " + contract.getAppStatus();
        }
        if (!KEY_PROJECT_USER_ZDXM.equals(StringUtils.trimToEmpty(contract.getUserZdxm()))) {
            return "不满足推送条件：user_zdxm 须为 8（重点项目），当前为 " + contract.getUserZdxm();
        }
        if (StringUtils.isNotBlank(StringUtils.trimToEmpty(contract.getUserJghth()))) {
            return "不满足推送条件：user_jghth 已有交工合同编码（已推送过），当前为 " + contract.getUserJghth();
        }
        return null;
    }

    private JSONObject buildPayload(Pcm3CntM c) {
        JSONObject root = new JSONObject(true);
        root.put("sourceSystem", SOURCE_SYSTEM);
        String typeDataCode = resolveTypeDataCode(c);
        String typeGroupCode = jgContractTypeResolver.resolveGroupCodeByTypeDataCode(typeDataCode);
        root.put("typeGroupCode", typeGroupCode);
        root.put("typeDataCode", typeDataCode);
        root.put("jtContractCode", "");
        putOperator(root, c);
        root.put("contractName", str(c.getBillName()));
        root.put("sourceSystemContractCode", str(c.getBillNo()));
        root.put("bidSource", "");
        root.put("bidCode", "");
        root.put("contractStatus", 30);
        root.put("majorFlag", false);
        root.put("moneyFlow", resolveMoneyFlow(c.getBillType()));
        root.put("urgencyDegree", "slow");
        root.put("contractNature", "contractNature01");
        root.put("relatedTransactionFlag", false);
        root.put("digitalProjectFlag", "2".equals(StringUtils.trimToEmpty(c.getUserSz())));
        root.put("digitalProjectYear", null);
        root.put("digitalProjectCode", "");
        root.put("costProjectNotApplicableFlag", true);
        root.put("costProjectCode", "");
        root.put("costUnitCode", "");
        root.put("operatorTime", formatDate(c.getSigndt()));
        root.put("paymentPeriodDays", null);
        root.put("contractDes", resolveContractDes(c.getRemarks()));
        root.put("partyList", buildPartyList(c));
        root.put("sealPlanList", buildSealPlanList(c));
        root.put("priceTax", buildPriceTax(c));
        List<Pcm3CntD> details = loadDetails(c.getPhid());
        if (!details.isEmpty()) {
            root.put("priceTaxRecordList", buildPriceTaxRecordList(details));
        }
        root.put("performBondList", new JSONArray());
        root.put("fileList", buildFileList(c));
        root.put("performPlanList", buildPerformPlanList(c));
        String signDt = formatDate(c.getSigndt());
        root.put("beginPerformDate", signDt);
        root.put("endPerformDate", resolvePerformPlanDateFromSignDt(c.getSigndt()));
        root.put("signDate", signDt);
        root.put("effectDate", signDt);
        root.put("bidName", "");
        root.put("jtContractId", "");
        root.put("sourceSystemContractId", str(c.getPhid()));
        root.put("digitalProjectName", "");
        root.put("costProjectName", "");
        root.put("costUnitName", "");
        root.put("delFlag", 0);
        root.put("digitalSubProjectCode", "");
        root.put("digitalSubProjectName", "");
        return root;
    }

    private void putOperator(JSONObject root, Pcm3CntM c) {
        String operatorCode = "";
        String operatorName = "";
        if (StringUtils.isNotBlank(c.getCreator())) {
            Fg3User user = fg3UserMapper.selectById(c.getCreator());
            if (user != null && StringUtils.isNotBlank(user.getHrid())) {
                HrEpmMain epm = hrEpmMainMapper.selectById(user.getHrid());
                if (epm != null) {
                    operatorCode = str(epm.getUser_jgbm());
                    operatorName = str(epm.getBill_name());
                }
            }
        }
        root.put("operatorCode", operatorCode);
        root.put("operatorOrgCode", resolveSealInterfaceOrgCode(c.getPhidDept()));
        root.put("operatorName", operatorName);
    }

    private JSONArray buildPartyList(Pcm3CntM c) {
        JSONArray list = new JSONArray();
        boolean income = isIncomeBillType(c.getBillType());
        if (income) {
            list.add(buildPartyFromEnterpriseOrg(c.getPhidSupplyEnt(), true, "yi"));
            list.add(buildPartyFromEtonCustomer(c.getPhidCustomerEnt(), false, "jia"));
        } else {
            // 支出合同（bill_type 非 1、3）：第一条为我方，第二条相对方 ourSideFlag=false
            list.add(buildPartyFromEnterpriseOrg(c.getPhidCustomerEnt(), true, "jia"));
            list.add(buildPartyFromEtonSupply(c.getPhidSupplyEnt(), false, "yi"));
        }
        return list;
    }

    private JSONObject buildPartyFromEnterpriseOrg(String entPhid, boolean ourSide, String partyIdentity) {
        JSONObject p = new JSONObject(true);
        p.put("ourSideFlag", ourSide);
        p.put("partyIdentity", partyIdentity);
        if (StringUtils.isBlank(entPhid)) {
            p.put("partyCode", "");
            p.put("partyName", "");
            return p;
        }
        Fg3Enterprise ent = fg3EnterpriseMapper.selectById(entPhid);
        if (ent == null || StringUtils.isBlank(ent.getFromorgId())) {
            p.put("partyCode", "");
            p.put("partyName", "");
            return p;
        }
        FgOrglist org = fg3OrglistMapper.selectById(ent.getFromorgId());
        p.put("partyCode", org != null ? str(org.getUser_jgorgid()) : "");
        p.put("partyName", org != null ? str(org.getOname()) : "");
        return p;
    }

    private JSONObject buildPartyFromEtonCustomer(String entPhid, boolean ourSide, String partyIdentity) {
        JSONObject p = new JSONObject(true);
        p.put("ourSideFlag", ourSide);
        p.put("partyIdentity", partyIdentity);
        if (StringUtils.isBlank(entPhid)) {
            p.put("partyCode", "");
            p.put("partyName", "");
            return p;
        }
        Map<String, Object> row = contractPushSupportMapper.selectEtonCustomerByEnterprisePhid(entPhid);
        p.put("partyCode", row != null ? str(row.get("number")) : "");
        p.put("partyName", row != null ? str(row.get("name")) : "");
        return p;
    }

    private JSONObject buildPartyFromEtonSupply(String entPhid, boolean ourSide, String partyIdentity) {
        JSONObject p = new JSONObject(true);
        p.put("ourSideFlag", ourSide);
        p.put("partyIdentity", partyIdentity);
        if (StringUtils.isBlank(entPhid)) {
            p.put("partyCode", "");
            p.put("partyName", "");
            return p;
        }
        Map<String, Object> row = contractPushSupportMapper.selectEtonSupplyByEnterprisePhid(entPhid);
        p.put("partyCode", row != null ? str(row.get("number")) : "");
        p.put("partyName", row != null ? str(row.get("name")) : "");
        return p;
    }

    private JSONArray buildSealPlanList(Pcm3CntM c) {
        JSONArray list = new JSONArray();
        JSONObject seal = new JSONObject(true);
        String orgCode = resolveSealInterfaceOrgCode(c.getPhidOrg());
        String orgName = resolveOrgName(c.getPhidOrg());
        int sealPlanCount = resolveSealPlanCount(c.getUserFs());
        seal.put("planInterfaceOrgCode", orgCode);
        seal.put("planSealType", "jituanlSeal");
        seal.put("planCount", sealPlanCount);
        seal.put("planInterfaceOrgName", orgName);
        seal.put("actualInterfaceOrgCode", orgCode);
        seal.put("actualSealType", "jituanlSeal");
        seal.put("actualCount", sealPlanCount);
        seal.put("sealCount", 1);
        seal.put("sealDate", formatDate(c.getBillDt()));
        seal.put("actualInterfaceOrgName", orgName);
        seal.put("remark", str(c.getRemarks()));
        list.add(seal);
        return list;
    }

    private JSONObject buildPriceTax(Pcm3CntM c) {
        JSONObject tax = new JSONObject(true);
        tax.put("amountIncludingTax", decimal(c.getCntSumVatFc()));
        tax.put("amountExcludingTax", decimal(c.getCntSumFc()));
        tax.put("taxAmount", decimal(c.getCntTaxAmtFc()));
        tax.put("currencyType", resolveCurrencyCode(c.getPhidFcur()));
        tax.put("taxComputeType", resolveTaxComputeType(c.getPhidPc()));
        tax.put("invoiceType", resolveInvoiceType(c.getUserFplx()));
        tax.put("settlementType", resolveSettlementType(c.getUserJsfs()));
        tax.put("exchangeRate", decimal(c.getExchRate()));
        return tax;
    }

    private JSONArray buildPriceTaxRecordList(List<Pcm3CntD> details) {
        JSONArray arr = new JSONArray();
        for (Pcm3CntD d : details) {
            JSONObject row = new JSONObject(true);
            row.put("taxRate", toTaxRateInt(d.getTaxrate()));
            row.put("amountIncludingTax", decimal(d.getAmtVatFc()));
            row.put("amountExcludingTax", decimal(d.getAmtFc()));
            row.put("taxAmount", decimal(d.getTaxamt()));
            arr.add(row);
        }
        return arr;
    }

    private JSONArray buildFileList(Pcm3CntM c) {
        JSONArray list = new JSONArray();
        Map<String, Object> att = contractPushSupportMapper.selectLatestPdfAttachment(c.getPhid());
        if (att == null || att.isEmpty()) {
            list.add(emptyFileItem());
            return list;
        }
        String[] types = {"contracttext", "contractbasis", "contracttextscan"};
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

    private JSONObject buildFileItem(Pcm3CntM c, Map<String, Object> att, String contractFileType) {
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

    private JSONArray buildPerformPlanList(Pcm3CntM c) {
        JSONArray list = new JSONArray();
        String planDate = resolvePerformPlanDateFromSignDt(c.getSigndt());
        List<Pcm3CntPtypeparam> rows = pcm3CntPtypeparamMapper.selectList(
                new LambdaQueryWrapper<Pcm3CntPtypeparam>().eq(Pcm3CntPtypeparam::getPhidCnt, c.getPhid()));
        if (rows == null || rows.isEmpty()) {
            list.add(emptyPerformPlanItem(c.getPhid(), planDate));
            return list;
        }
        for (Pcm3CntPtypeparam row : rows) {
            list.add(buildPerformPlanItem(c.getPhid(), row, planDate));
        }
        return list;
    }

    private JSONObject emptyPerformPlanItem(String contractPhid, String planDate) {
        JSONObject p = new JSONObject(true);
        p.put("baseName", "");
        p.put("planDate", planDate);
        p.put("moneyType", "");
        p.put("amountProp", null);
        p.put("moneyAmount", null);
        p.put("moneyCondition", "");
        p.put("sourceSystemId", contractPhid);
        return p;
    }

    private JSONObject buildPerformPlanItem(String contractPhid, Pcm3CntPtypeparam row, String planDate) {
        JSONObject p = new JSONObject(true);
        String name = str(row.getName());
        p.put("baseName", name);
        p.put("planDate", planDate);
        p.put("moneyType", resolveMoneyType(name));
        p.put("amountProp", amountPropAsPercentInteger(row.getBalPercent()));
        p.put("moneyAmount", decimal(row.getBalAmtFc()));
        p.put("moneyCondition", name + amountPropAsPercentInteger(row.getBalPercent()));
        p.put("sourceSystemId", contractPhid);
        return p;
    }

    private List<Pcm3CntD> loadDetails(String phid) {
        return pcm3CntDMapper.selectList(new LambdaQueryWrapper<Pcm3CntD>().eq(Pcm3CntD::getPphid, phid));
    }

    /**
     * typeDataCode：pcm3_cnt_m.cnt_type = p_form_bs_date_s.u_bz，且 pphid 固定，取 u_name。
     */
    private String resolveTypeDataCode(Pcm3CntM c) {
        String cntType = StringUtils.trimToEmpty(c.getCntType());
        if (StringUtils.isBlank(cntType)) {
            throw new RuntimeException("无法解析 typeDataCode：合同 cnt_type 为空，phid=" + c.getPhid());
        }
        String uName = contractPushSupportMapper.selectTypeDataUNameByCntType(CONTRACT_TYPE_FORM_PPHID, cntType);
        String typeDataCode = StringUtils.trimToEmpty(uName);
        if (StringUtils.isBlank(typeDataCode) || "0".equals(typeDataCode)) {
            throw new RuntimeException("无法解析 typeDataCode：p_form_bs_date_s 无匹配或 u_name 为空/0，phid="
                    + c.getPhid() + ", cnt_type=" + cntType + ", pphid=" + CONTRACT_TYPE_FORM_PPHID);
        }
        log.info("[交工主合同推送] typeDataCode={}，来源 cnt_type={}, p_form_bs_date_s.pphid={}",
                typeDataCode, cntType, CONTRACT_TYPE_FORM_PPHID);
        return typeDataCode;
    }

    private String resolveJgOrgCode(String orgPhid) {
        if (StringUtils.isBlank(orgPhid)) {
            return "";
        }
        FgOrglist org = fg3OrglistMapper.selectById(orgPhid);
        return org != null ? str(org.getUser_jgorgid()) : "";
    }

    /** 用印机构编码：phid_org → user_jgorgid，为空则默认 13004129 */
    private String resolveSealInterfaceOrgCode(String orgPhid) {
        String code = resolveJgOrgCode(orgPhid);
        return StringUtils.isNotBlank(code) ? code.trim() : DEFAULT_SEAL_INTERFACE_ORG_CODE;
    }

    /** planCount / actualCount：pcm3_cnt_m.user_fs，为空或非法则默认 3 */
    private static int resolveSealPlanCount(String userFs) {
        Integer n = parseIntegerOrNull(userFs);
        return n != null ? n : DEFAULT_SEAL_PLAN_COUNT;
    }

    private static String resolveContractDes(String remarks) {
        return StringUtils.isNotBlank(remarks) ? remarks.trim() : DEFAULT_CONTRACT_DES;
    }

    /** planDate：pcm3_cnt_m.signdt 加一年，格式 yyyy-MM-dd */
    private static String resolvePerformPlanDateFromSignDt(Date signdt) {
        if (signdt == null) {
            return "";
        }
        return formatDate(DateUtil.plusYears(signdt, 1));
    }

    private String resolveOrgName(String orgPhid) {
        if (StringUtils.isBlank(orgPhid)) {
            return "";
        }
        FgOrglist org = fg3OrglistMapper.selectById(orgPhid);
        return org != null ? str(org.getOname()) : "";
    }

    private String resolveMoneyFlow(String billType) {
        return isIncomeBillType(billType) ? "receivables" : "payment";
    }

    private boolean isIncomeBillType(String billType) {
        String t = StringUtils.trimToEmpty(billType);
        return "1".equals(t) || "3".equals(t);
    }

    private String resolveCurrencyCode(String phidFcur) {
        if (StringUtils.isBlank(phidFcur)) {
            return "";
        }
        FgFcur fcur = fgFcurMapper.selectById(phidFcur);
        return fcur != null ? str(fcur.getFc_code()) : "";
    }

    private String resolveTaxComputeType(String phidPc) {
        if (StringUtils.isBlank(phidPc)) {
            return "";
        }
        String imposetype = contractPushSupportMapper.selectProjectImposetype(phidPc);
        if (StringUtils.isBlank(imposetype)) {
            return "";
        }
        if ("1".equals(imposetype.trim())) {
            return "taxType01";
        }
        if ("2".equals(imposetype.trim())) {
            return "taxType02";
        }
        return "";
    }

    private String resolveInvoiceType(String userFplx) {
        String v = StringUtils.trimToEmpty(userFplx);
        if ("1".equals(v)) {
            return "invoiceType02";
        }
        if ("2".equals(v)) {
            return "invoiceType01";
        }
        return "";
    }

    private String resolveSettlementType(String userJsfs) {
        if (StringUtils.isNotBlank(userJsfs)) {
            return userJsfs.trim();
        }
        return "payType50";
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

    private I8ReturnModel parseMainContractJgResponse(String raw, String contractPhid) {
        JSONObject root = JSON.parseObject(raw);
        if (SrtCgiResponseParser.isEnvelopeFailure(root)
                || SrtCgiResponseParser.isBusinessFailure(root)) {
            log.warn("[交工主合同推送] CGI 1.3 业务失败 phid={}, code={}, ok={}, msg={}",
                    contractPhid, SrtCgiResponseParser.resolveCode(root),
                    root != null ? root.getBoolean("ok") : null, SrtCgiResponseParser.message(root));
            I8ReturnModel err = I8ResultUtil.error("交工推送失败：" + SrtCgiResponseParser.message(root));
            err.setIsOk(false);
            err.setErrorCode("F");
            return err;
        }
        Object data = root.get("data");
        log.info("[交工主合同推送] 成功 phid={}, jgData={}", contractPhid, data);
        I8ReturnModel model = new I8ReturnModel();
        model.setMessage("交工推送成功");
        model.setPhid(contractPhid);
        model.setData(data);
        return model;
    }

    private I8ReturnModel parseMainContractJtResponse(String raw, String contractPhid, Object jgData) {
        JSONObject root = JSON.parseObject(raw);
        if (SrtCgiResponseParser.isEnvelopeFailure(root)
                || SrtCgiResponseParser.isBusinessFailure(root)) {
            log.warn("[交投主合同推送] CGI 1.4 业务失败 phid={}, code={}, ok={}, msg={}",
                    contractPhid, SrtCgiResponseParser.resolveCode(root),
                    root != null ? root.getBoolean("ok") : null, SrtCgiResponseParser.message(root));
            I8ReturnModel err = I8ResultUtil.error("交工推送成功，交投推送失败：" + SrtCgiResponseParser.message(root));
            err.setIsOk(false);
            err.setErrorCode("F");
            JSONObject partial = new JSONObject(true);
            partial.put("jg", jgData);
            err.setData(partial);
            err.setPhid(contractPhid);
            return err;
        }
        Object jtData = root.get("data");
        log.info("[交投主合同推送] 成功 phid={}, jtData={}", contractPhid, jtData);
        backfillUserJthth(contractPhid, extractJtContractCode(jtData));
        JSONObject combined = new JSONObject(true);
        combined.put("jg", jgData);
        combined.put("jt", jtData);
        I8ReturnModel model = new I8ReturnModel();
        model.setMessage("交工、交投推送成功");
        model.setPhid(contractPhid);
        model.setData(combined);
        return model;
    }

    private static String extractJgContractId(Object data) {
        return extractStringFieldFromData(data, "jgContractId");
    }

    private static String extractJgContractCode(Object data) {
        return extractStringFieldFromData(data, "jgContractCode");
    }

    private static String extractJtContractCode(Object data) {
        return extractStringFieldFromData(data, "jtContractCode");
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

    private void backfillUserJghth(String contractPhid, String jgContractCode) {
        String code = StringUtils.trimToEmpty(jgContractCode);
        if (StringUtils.isBlank(code)) {
            log.warn("[交工主合同推送] 未回填 user_jghth：返回无 jgContractCode，phid={}", contractPhid);
            return;
        }
        Pcm3CntM row = new Pcm3CntM();
        row.setPhid(contractPhid);
        row.setUserJghth(code);
        pcm3CntMMapper.updateById(row);
        log.info("[交工主合同推送] 已回填 user_jghth={}，phid={}", code, contractPhid);
    }

    private void backfillUserJthth(String contractPhid, String jtContractCode) {
        String code = StringUtils.trimToEmpty(jtContractCode);
        if (StringUtils.isBlank(code)) {
            log.warn("[交投主合同推送] 未回填 user_jthth：返回无 jtContractCode，phid={}", contractPhid);
            return;
        }
        Pcm3CntM row = new Pcm3CntM();
        row.setPhid(contractPhid);
        row.setUserJthth(code);
        pcm3CntMMapper.updateById(row);
        log.info("[交投主合同推送] 已回填 user_jthth={}，phid={}", code, contractPhid);
    }

    private void logPayloadSummary(String phid, JSONObject payload) {
        JSONArray partyList = payload.getJSONArray("partyList");
        JSONArray fileList = payload.getJSONArray("fileList");
        JSONArray performPlanList = payload.getJSONArray("performPlanList");
        JSONArray priceTaxRecordList = payload.getJSONArray("priceTaxRecordList");
        JSONObject priceTax = payload.getJSONObject("priceTax");
        String firstFileName = "";
        if (fileList != null && !fileList.isEmpty()) {
            JSONObject f = fileList.getJSONObject(0);
            if (f != null) {
                firstFileName = str(f.getString("fileName"));
            }
        }
        log.info("[交工主合同推送] 报文摘要 phid={}, sourceSystemContractCode={}, typeGroupCode={}, typeDataCode={}, "
                        + "operatorCode={}, operatorOrgCode={}, moneyFlow={}, partyListSize={}, fileListSize={}, "
                        + "firstFileName={}, performPlanListSize={}, priceTaxRecordListSize={}, "
                        + "amountIncludingTax={}",
                phid,
                payload.getString("sourceSystemContractCode"),
                payload.getString("typeGroupCode"),
                payload.getString("typeDataCode"),
                payload.getString("operatorCode"),
                payload.getString("operatorOrgCode"),
                payload.getString("moneyFlow"),
                partyList != null ? partyList.size() : 0,
                fileList != null ? fileList.size() : 0,
                firstFileName,
                performPlanList != null ? performPlanList.size() : 0,
                priceTaxRecordList != null ? priceTaxRecordList.size() : 0,
                priceTax != null ? priceTax.get("amountIncludingTax") : null);
        if (log.isDebugEnabled()) {
            log.debug("[交工主合同推送] 完整报文 phid={}, payload={}", phid, payload.toJSONString());
        }
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o);
    }

    private static BigDecimal decimal(BigDecimal v) {
        return v == null ? BigDecimal.ZERO : v;
    }

    /** 库内比例（如 0.8）→ 交工 amountProp 整数（80） */
    private static Integer amountPropAsPercentInteger(BigDecimal fraction) {
        if (fraction == null) {
            return 0;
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

    private static Integer toTaxRateInt(BigDecimal rate) {
        if (rate == null) {
            return null;
        }
        return rate.intValue();
    }

    private static String formatDate(Date date) {
        if (date == null) {
            return "";
        }
        return new SimpleDateFormat("yyyy-MM-dd").format(date);
    }

}