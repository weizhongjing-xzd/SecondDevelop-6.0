package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.JSON;
import com.newgrand.domain.dto.HrEmpReceiveRequest;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.service.FgOrglistResolver;
import com.newgrand.service.Hr3EpmTypeResolver;
import com.newgrand.service.HrEmpRecordService;
import com.newgrand.utils.i8Helper.GetI8TokenAndSaveData;
import com.newgrand.utils.i8util.I8ResultUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StreamUtils;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class HrEmpRecordServiceImpl implements HrEmpRecordService {

    private static final String TEMPLATE_PATH = "i8/emp-save-form-template.json";

    private final GetI8TokenAndSaveData getI8TokenAndSaveData;
    private final Hr3EpmTypeResolver hr3EpmTypeResolver;
    private final FgOrglistResolver fgOrglistResolver;

    @Value("${i8.url}")
    private String i8Url;

    @Value("${i8.hr.save-emp-path:/HR6/Emp/HrEpmRecord/saveEmpRecord}")
    private String saveEmpPath;

    @Override
    public I8ReturnModel saveEmpFromExternal(HrEmpReceiveRequest request) {
        try {
            String empTypePhid = hr3EpmTypeResolver.resolvePhidByCode(request.getEmpType());
            String cBooPhid = fgOrglistResolver.resolvePhidByOcode(request.getCBoo(), "编制组织");
            String deptPhid = fgOrglistResolver.resolvePhidByOcode(request.getDept(), "编制部门");
            JSONObject form = buildSaveForm(request, empTypePhid, cBooPhid, deptPhid);
            String saveUrl = trimTrailingSlash(i8Url) + saveEmpPath;
            log.info("调用 i8 员工保存: {}, billNo={}", saveUrl, request.getBillNo());
            String result = getI8TokenAndSaveData.SavePost(saveUrl, form);
            log.info("i8 员工保存返回 billNo={}: {}", request.getBillNo(), result);
            if (StringUtils.isBlank(result)) {
                return I8ResultUtil.error("i8 保存无返回，请检查地址与接口账号");
            }
            return I8ResultUtil.getI8BXReturn(result, "i8 员工保存失败：");
        } catch (RuntimeException e) {
            log.error("员工保存失败 billNo={}", request.getBillNo(), e);
            return I8ResultUtil.error(e.getMessage());
        } catch (Exception e) {
            log.error("员工保存异常 billNo={}", request.getBillNo(), e);
            return I8ResultUtil.error("员工保存异常：" + e.getMessage());
        }
    }

    private JSONObject buildSaveForm(HrEmpReceiveRequest req, String empTypePhid, String cBooPhid, String deptPhid) throws Exception {
        JSONObject template = loadTemplate();
        template.put("BasicInfoData", buildBasicInfoData(template.getString("BasicInfoData"), req, empTypePhid, cBooPhid, deptPhid));
        template.put("LinkInfoData", buildLinkInfoData(template.getString("LinkInfoData"), req.getMobile1()));
        template.put("FinanceInfoData", buildFinanceInfoData(template.getString("FinanceInfoData"), cBooPhid, deptPhid));
        template.put("TimeGroupData", buildTimeGroupData(template.getString("TimeGroupData")));
        template.put("editApproveBusyKey", UUID.randomUUID().toString());
        template.put("editApproveBusyKeyNoChange", UUID.randomUUID().toString());
        return template;
    }

    private String buildBasicInfoData(String templateJson, HrEmpReceiveRequest req, String empTypePhid,
                                    String cBooPhid, String deptPhid) {
        JSONObject root = JSON.parseObject(templateJson);
        JSONObject newRow = root.getJSONObject("form").getJSONObject("newRow");
        newRow.put("BillNo", req.getBillNo());
        newRow.put("CName", req.getCName());
        newRow.put("SexNo", req.getSexNo());
        newRow.put("MyAge", req.getMyAge());
        newRow.put("EmpType", empTypePhid);
        newRow.put("CardType", req.getCardType());
        newRow.put("CardNo", req.getCardNo());
        newRow.put("Birthday", req.getBirthday());
        newRow.put("EmpStatus", req.getEmpStatus());
        newRow.put("CBoo", cBooPhid);
        newRow.put("Dept", deptPhid);
        newRow.put("user_zw", req.getUserZw());
        newRow.put("user_cj", req.getUserCj());
        newRow.put("user_zygw", req.getUserZygw());
        newRow.put("CDt", req.getCDt());
        newRow.put("PhId", "");
        newRow.put("Nation", "1");
        newRow.put("Issecuser", "1");
        newRow.put("SyNetCall", "1");
        newRow.put("FreeShow", "1");
        newRow.put("Isstatus", "01");
        newRow.put("Corpls", "0");
        newRow.put("IsWeChat", "0");
        newRow.put("IsOperator", "0");
        newRow.put("IsBuyOperator", "0");
        newRow.put("IsDingDing", "0");
        newRow.put("IsAliTrip", "0");
        newRow.put("IsDisability", "0");
        newRow.put("IsMartyrs", "0");
        newRow.put("IsLonelyOld", "0");
        newRow.put("PetName", "");
        newRow.put("ShortName", "");
        newRow.put("Py", "");
        newRow.put("BoPoMoFo", "");
        newRow.put("OCode", req.getCBoo());
        newRow.put("DeptCode", req.getDept());
        newRow.put("Seq", "");
        return root.toJSONString();
    }

    private String buildLinkInfoData(String templateJson, String mobile1) {
        JSONObject root = JSON.parseObject(templateJson);
        JSONObject newRow = root.getJSONObject("form").getJSONObject("newRow");
        newRow.put("Mobile1", mobile1);
        newRow.put("Hidemobile", "0");
        newRow.put("PhId", "");
        return root.toJSONString();
    }

    private String buildFinanceInfoData(String templateJson, String cBoo, String dept) {
        JSONObject root = JSON.parseObject(templateJson);
        JSONObject newRow = root.getJSONObject("form").getJSONObject("newRow");
        newRow.put("PayOrg", cBoo);
        newRow.put("BearOrg", cBoo);
        newRow.put("BearDept", dept);
        newRow.put("PhidFinanceOrg", cBoo);
        newRow.put("PhidTaxOrg", cBoo);
        newRow.put("PhidPayOrg", cBoo);
        newRow.put("PrPayOrg", cBoo);
        newRow.put("PayOrgType", 0);
        newRow.put("IsPay", "0");
        newRow.put("Intax", "0");
        newRow.put("Socialsecurity", "0");
        newRow.put("Infund", "0");
        newRow.put("IsAnnuity", "0");
        newRow.put("PayState", "0");
        newRow.put("Inpiece", "0");
        newRow.put("Inhour", "0");
        newRow.put("Isforeign", "0");
        newRow.put("ConfirmDeduct", "0");
        newRow.put("PhId", "");
        return root.toJSONString();
    }

    private String buildTimeGroupData(String templateJson) {
        JSONObject root = JSON.parseObject(templateJson);
        JSONObject newRow = root.getJSONObject("form").getJSONObject("newRow");
        newRow.put("IsTimeGroup", "0");
        newRow.put("TimeGroupPhid", "");
        newRow.put("PhidRole", "");
        newRow.put("PhId", "");
        return root.toJSONString();
    }

    private JSONObject loadTemplate() throws Exception {
        ClassPathResource resource = new ClassPathResource(TEMPLATE_PATH);
        try (InputStream in = resource.getInputStream()) {
            String json = StreamUtils.copyToString(in, StandardCharsets.UTF_8);
            return JSON.parseObject(json);
        }
    }

    private static String trimTrailingSlash(String url) {
        if (url == null) {
            return "";
        }
        return url.endsWith("/") ? url.substring(0, url.length() - 1) : url;
    }
}