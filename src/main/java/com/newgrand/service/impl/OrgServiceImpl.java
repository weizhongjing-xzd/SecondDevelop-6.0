package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.newgrand.domain.dto.OrgSyncRequest;
import com.newgrand.domain.model.FgOrgrelatitem;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.po.FgOrglist;
import com.newgrand.service.OrgService;
import com.newgrand.service.mp.FgOrglistService;
import com.newgrand.service.mp.FgOrgrelatitemService;
import com.newgrand.utils.i8util.BoPoMoFoUtil;
import com.newgrand.utils.i8util.I8Converter;
import com.newgrand.utils.i8util.I8Request;
import com.newgrand.utils.i8util.I8ResultUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class OrgServiceImpl implements OrgService {

    private final UipLog uipLog;
    private final I8Request i8Request;
    private final FgOrglistService fgOrglistService;
    private final FgOrgrelatitemService fgOrgrelatitemService;
    private final BoPoMoFoUtil boPoMoFoUtil;

    private static final String organizationFormData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"OCode\":\"test250409\",\"OName\":\"测试组织250409\",\"Bopomofo\":\"CSZZ250409\",\"CodeValue\":\"\",\"OrgType\":\"Y\",\"IsActive\":\"1\",\"CloseOrgDt\":\"\",\"EbDt\":\"\",\"EeDt\":\"\",\"GfiYear\":\"\",\"GfiCboo\":\"\",\"RelatGfiCboo\":\"\",\"OrgOwner\":\"\",\"Financer\":\"\",\"Accounter\":\"\",\"IsInner\":1,\"AdminOrg\":0,\"OMemo\":\"\",\"attrcode14\":\"14\",\"attrcode18\":\"18\",\"attrcode23\":\"23\",\"attrcode30\":\"30\",\"attrcode45\":\"45\",\"attrcode46\":\"46\",\"OrgNatura\":\"\",\"FinanceCheck\":\"\",\"CheckDept\":\"\",\"RelProject\":\"\",\"BelongDept\":\"\",\"WeChatId\":\"\",\"IsColleague\":\"1\",\"PhId\":\"\",\"OrgIndex\":\"\",\"OrgLabel\":\"\",\"IsWeChat\":\"0\",\"IsNfcShow\":\"0\",\"IsEnd\":\"0\",\"PersonFlg\":4,\"UnisocialCredit\":\"test123456\",\"OrgCodeCert\":\"\",\"RegDt\":\"\",\"RegMoney\":0,\"Person\":\"\",\"RegionId\":\"\",\"EnterNatureId\":\"\",\"TradeTypeId\":\"1\",\"OTax\":\"\",\"TaxPayerType\":\"\",\"OAddr\":\"\",\"FcNatural\":1,\"OZip\":\"\",\"ParentCompId\":\"\",\"OTel\":\"\",\"OFax\":\"\",\"NationId\":\"\",\"ProvinceId\":\"\",\"CityId\":\"\",\"OCfo\":\"\",\"key\":\"\"}}}";
    private static final String enterpriseFormData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"PersonFlg\":4,\"UnisocialCredit\":\"test123456\",\"OrgCodeCert\":\"\",\"RegDt\":\"\",\"RegMoney\":0,\"Person\":\"\",\"RegionId\":\"\",\"EnterNatureId\":\"\",\"TradeTypeId\":\"1\",\"OTax\":\"\",\"TaxPayerType\":\"\",\"OAddr\":\"\",\"FcNatural\":1,\"OZip\":\"\",\"ParentCompId\":\"\",\"OTel\":\"\",\"OFax\":\"\",\"PhId\":\"\",\"NationId\":\"\",\"ProvinceId\":\"\",\"CityId\":\"\",\"OCfo\":\"\",\"key\":\"\"}}}";
    private static final String deptOrganizationFormData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"OCode\":\"A001001.01\",\"OName\":\"集团行政管理中心\",\"Bopomofo\":\"JTXZGLZX,JTHZGLZX\",\"CodeValue\":\"\",\"OrgType\":\"N\",\"IsActive\":\"1\",\"CloseOrgDt\":\"\",\"EbDt\":\"\",\"EeDt\":\"\",\"GfiYear\":\"\",\"GfiCboo\":\"347181029000001\",\"RelatGfiCboo\":\"347211216000001,347181029000001\",\"OrgOwner\":\"0\",\"Financer\":\"0\",\"Accounter\":\"0\",\"AdminOrg\":0,\"OMemo\":\"\",\"OrgNatura\":\"1316\",\"FinanceCheck\":0,\"CheckDept\":\"347181107000019\",\"RelProject\":\"0\",\"BelongDept\":0,\"WeChatId\":24,\"IsWeChat\":\"1\",\"IsColleague\":\"1\",\"IsInner\":0,\"PhId\":\"347181107000019\",\"OrgIndex\":\"\",\"OrgLabel\":\"\",\"IsNfcShow\":\"0\",\"IsEnd\":\"0\",\"attrcode46\":\"0\",\"ParentOrgId\":347181107000018,\"EmpCode\":\"347181121000103\",\"OTax\":\"\",\"DeptAttr\":\"\",\"key\":\"347181107000019\"}}}";
    private static final String deptEnterpriseformData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"PersonFlg\":\"\",\"UnisocialCredit\":\"\",\"OrgCodeCert\":\"\",\"RegDt\":\"\",\"RegMoney\":\"\",\"Person\":\"\",\"RegionId\":\"\",\"EnterNatureId\":\"\",\"TradeTypeId\":0,\"OTax\":\"\",\"TaxPayerType\":\"\",\"OAddr\":\"\",\"FcNatural\":0,\"OZip\":\"\",\"ParentCompId\":\"\",\"OTel\":\"\",\"OFax\":\"\",\"PhId\":\"347181107000019\",\"NationId\":\"\",\"ProvinceId\":\"\",\"CityId\":\"\",\"OCfo\":\"\",\"key\":\"347181107000019\"}}}";
    private static final String RelatlgPhid = "144210408000001"; //TODO 需要查询fg_orgrelat来确定具体的组织树类别Phid
    private static final String Relat14Phid = "315230213000001";
    private static final String Relat18Phid = "144210408000002";
    private static final String Relat23Phid = "144210408000003";
    private static final String Relat45Phid = "144210408000005";
    private static final String Relat46Phid = "144210408000006";
    private static final String Relat30Phid = "144210408000004";
    private static final String orgrelatformData = "{\"form\":{\"key\":\"PhId\",\"modifiedRow\":{\"RelatId\":\"lg\",\"RelatName\":\"\",\"EbDt\":\"\",\"EeDt\":\"\",\"Descript\":\"\",\"AttrCode\":\"lg\",\"ShowModel\":\"Y\",\"ShowCode\":\"Y\",\"PhId\":\"347181029000001\",\"key\":\"347181029000001\"}}}";
    private static final String nodedata = "[{\"row\":{\"PhId\":\"\",\"RelatId\":\"\",\"OCode\":\"test250409\",\"ParentOrg\":\"A000\",\"RelaIndex\":\"181029000001-113000000000158-\",\"index\":26,\"OrderType\":\"Y\",\"OrgId\":\"113000000000158\",\"ParentOrgId\":\"181029000001\",\"NgRecordVer\":0,\"OName\":\"测试组织250409\",\"text\":\"(test250409)测试组织250409\",\"IfCorp\":\"\",\"Selected\":\"\",\"DeptBelongOrg\":\"\",\"IsEnd\":\"0\",\"OrgType\":\"Y\",\"BelongCuid\":\"0\",\"HashRight\":\"1\",\"SystemOrgtype\":\"ORG\",\"parentId\":\"181029000001\",\"depth\":2,\"expanded\":false,\"expandable\":true,\"checked\":null,\"leaf\":true,\"cls\":\"\",\"iconCls\":\"no-icon\",\"icon\":\"\",\"root\":false,\"isLast\":true,\"isFirst\":false,\"allowDrop\":true,\"allowDrag\":true,\"loaded\":false,\"loading\":false,\"href\":\"\",\"hrefTarget\":\"\",\"qtip\":\"\",\"qtitle\":\"\",\"qshowDelay\":0,\"children\":null,\"key\":null}}]";


    @Override
    public I8ReturnModel saveOrgOrDept(OrgSyncRequest data) {
        I8ReturnModel saveResult = "Y".equals(data.getOrgType()) ? saveOrg(data) : saveDept(data);
        if (!saveResult.getIsOk()) {
            return saveResult;
        }
        return saveOrgRelatList(data);
    }

    public I8ReturnModel saveOrg(OrgSyncRequest data) {
        log.info("同步组织入参: {}", JSONObject.toJSONString(data));
        //uipLog.info("saveOrg", "同步组织入参", JSONObject.toJSONString(data));
        try {
            LambdaQueryWrapper<FgOrglist> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FgOrglist::getOcode, data.getOCode());
            List<FgOrglist> list = fgOrglistService.list(queryWrapper);
            if (list.isEmpty()) {
                List<NameValuePair> urlParameters = new ArrayList<>();
                HashMap<String, Object> mapInfo = new HashMap<>();
                mapInfo.put("OCode", data.getOCode());
                mapInfo.put("OName", data.getOName());
                mapInfo.put("Bopomofo", boPoMoFoUtil.getChineseInitials(data.getOName()));
                mapInfo.put("OrgType", data.getOrgType());
                mapInfo.put("UnisocialCredit", data.getUnisocialCredit());

                //TODO 需要确定parentOrg是否为ocode,视具体情况决定如何匹配我方数据库
                String parentOrg = data.getParentOrg();
                LambdaQueryWrapper<FgOrglist> queryWrapper1 = new LambdaQueryWrapper<>();
                queryWrapper1.eq(FgOrglist::getOcode, parentOrg);
                List<FgOrglist> list1 = fgOrglistService.list(queryWrapper1);
                FgOrglist fgOrglist = list1.get(0);
                mapInfo.put("ParentOrgId", fgOrglist.getPhid());

                String organizationFormDataStr = I8Converter.SetField(organizationFormData, mapInfo);

                HashMap<String, Object> mapInfo2 = new HashMap<>();
                mapInfo2.put("UnisocialCredit", data.getUnisocialCredit());

                String enterpriseFormDataStr = I8Converter.SetField(enterpriseFormData, mapInfo2);

                urlParameters.add(new BasicNameValuePair("organizationformData", organizationFormDataStr));
                urlParameters.add(new BasicNameValuePair("enterpriseformData", enterpriseFormDataStr));
                urlParameters.add(new BasicNameValuePair("orgattrgridData", "14,18,23,30,45,46,"));
                urlParameters.add(new BasicNameValuePair("orgType", "Y"));
                urlParameters.add(new BasicNameValuePair("attachGuid", ""));
                urlParameters.add(new BasicNameValuePair("moduleRightDt", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("ng3_logid", "347181108000008"));

                I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/DMC/Org/Organization/save", urlParameters);
                if (i8ReturnModel.getIsOk()) {
                    return I8ResultUtil.success("组织新增成功");
                }
            } else {
                LambdaUpdateWrapper<FgOrglist> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(FgOrglist::getOcode, data.getOCode())
                        .set(FgOrglist::getOname, data.getOName());
                if (fgOrglistService.update(updateWrapper)) {
                    return I8ResultUtil.success("组织更新成功");
                }
            }
            return I8ResultUtil.error(data.getOCode() + "--" + data.getOName() + ", 该组织同步失败");
        } catch (Exception e) {
            return I8ResultUtil.error(e.getMessage());
        }
    }

    public I8ReturnModel saveDept(OrgSyncRequest data) {
        log.info("同步部门入参: {}", JSONObject.toJSONString(data));
        //uipLog.info("saveDept", "同步部门入参", JSONObject.toJSONString(data));
        try {
            LambdaQueryWrapper<FgOrglist> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FgOrglist::getOcode, data.getOCode());
            List<FgOrglist> list = fgOrglistService.list(queryWrapper);
            if (list.isEmpty()) {
                List<NameValuePair> urlParameters = new ArrayList<>();
                HashMap<String, Object> mapInfo = new HashMap<>();
                mapInfo.put("OCode", data.getOCode());
                mapInfo.put("OName", data.getOName());
                mapInfo.put("Bopomofo", boPoMoFoUtil.getChineseInitials(data.getOName()));
                mapInfo.put("OrgType", data.getOrgType());
                mapInfo.put("GfiCboo", "");
                mapInfo.put("RelatGfiCboo", "");
                mapInfo.put("OrgNatura", "");
                mapInfo.put("CheckDept", "");

                //TODO 需要确定parentOrg是否为ocode,视具体情况决定如何匹配我方数据库
                String parentOrg = data.getParentOrg();
                LambdaQueryWrapper<FgOrglist> queryWrapper1 = new LambdaQueryWrapper<>();
                queryWrapper1.eq(FgOrglist::getOcode, parentOrg);
                List<FgOrglist> list1 = fgOrglistService.list(queryWrapper1);
                FgOrglist fgOrglist = list1.get(0);
                mapInfo.put("ParentOrgId", fgOrglist.getPhid());
                mapInfo.put("EmpCode", "");

                String deptOrganizationFormDataStr = I8Converter.SetField(deptOrganizationFormData, mapInfo);

                urlParameters.add(new BasicNameValuePair("organizationformData", deptOrganizationFormDataStr));
                urlParameters.add(new BasicNameValuePair("enterpriseformData", deptEnterpriseformData));
                urlParameters.add(new BasicNameValuePair("orgattrgridData", ""));
                urlParameters.add(new BasicNameValuePair("orgType", "N"));
                urlParameters.add(new BasicNameValuePair("attachGuid", ""));
                urlParameters.add(new BasicNameValuePair("moduleRightDt", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("ng3_logid", "347181108000008"));

                I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/DMC/Org/Organization/save", urlParameters);
                if (i8ReturnModel.getIsOk()) {
                    return I8ResultUtil.success("部门新增成功");
                }
            } else {
                LambdaUpdateWrapper<FgOrglist> updateWrapper = new LambdaUpdateWrapper<>();
                updateWrapper.eq(FgOrglist::getOcode, data.getOCode())
                        .set(FgOrglist::getOname, data.getOName());
                if (fgOrglistService.update(updateWrapper)) {
                    return I8ResultUtil.success("部门更新成功");
                }
            }
            return I8ResultUtil.error(data.getOCode() + "--" + data.getOName() + ", 该部门同步失败");
        } catch (Exception e) {
            return I8ResultUtil.error("部门同步失败 : " + e.getMessage());
        }
    }

    public I8ReturnModel saveOrgRelatList(OrgSyncRequest data) {
        try {
            if ("N".equals(data.getOrgType())) {
                updateOrgRelatListToI8(data, "lg", "lg", RelatlgPhid, "系统组织树");
                updateOrgRelatListToI8(data, "18", "18", Relat18Phid, "人力资源组织树");
                return I8ResultUtil.success("组织树建立成功");
            }
            updateOrgRelatListToI8(data, "lg", "lg", RelatlgPhid, "系统组织树");
            updateOrgRelatListToI8(data, "14", "14", Relat14Phid, "财务组织树");
            updateOrgRelatListToI8(data, "18", "18", Relat18Phid, "人力资源组织树");
            updateOrgRelatListToI8(data, "23", "23", Relat23Phid, "项目管理组织树");
            updateOrgRelatListToI8(data, "30", "30", Relat30Phid, "预算组织树");
            updateOrgRelatListToI8(data, "45", "45", Relat45Phid, "预算组织树?");
            updateOrgRelatListToI8(data, "46", "46", Relat46Phid, "结算组织树?");
            return I8ResultUtil.success("组织树建立成功");
        } catch (Exception e) {
            return I8ResultUtil.error(e.getMessage());
        }
    }

    public void updateOrgRelatListToI8(OrgSyncRequest data, String relatId, String attrCode, String relatPhid, String relatName) {
        /*uipLog.info("saveOrgTree", "保存组织树入参", "data : " + JSONObject.toJSONString(data) +
                ", relatId : " + relatId + ", attrCode : " + attrCode + ", relatPhid : " + relatPhid +
                ", relatName : " + relatName);*/
        log.info("保存组织树入参 : {}", "data : " + JSONObject.toJSONString(data) +
                ", relatId : " + relatId + ", attrCode : " + attrCode + ", relatPhid : " + relatPhid +
                ", relatName : " + relatName);
        try {
            LambdaQueryWrapper<FgOrgrelatitem> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(FgOrgrelatitem::getOcode, data.getParentOrg())
                    .eq(FgOrgrelatitem::getRelatid, relatId);
            List<FgOrgrelatitem> list = fgOrgrelatitemService.list(queryWrapper);
            if (list.isEmpty()) {
                throw new RuntimeException("上级组织-" + data.getParentOrg() + "，不在-" + relatName + "组织树上");
            }

            LambdaQueryWrapper<FgOrgrelatitem> queryWrapper1 = new LambdaQueryWrapper<>();
            queryWrapper1.eq(FgOrgrelatitem::getOcode, data.getOCode())
                    .eq(FgOrgrelatitem::getRelatid, relatId);
            List<FgOrgrelatitem> list1 = fgOrgrelatitemService.list(queryWrapper1);
            if (!list1.isEmpty()) {
                /*uipLog.info("saveOrgTree", "组织树已存在", relatName +
                        "组织树已存在：{" + data.getOCode() + "}组织，不支持修改");*/
                log.info("组织树已存在: {}", relatName +
                        "组织树已存在：{" + data.getOCode() + "}组织，不支持修改");
                return;
            }

            HashMap<String, Object> map = new HashMap<>();
            map.put("RelatId", relatId);
            map.put("AttrCode", relatId);
            map.put("PhId", relatPhid);//fg_orgrelat 表的phid
            map.put("key", relatPhid);//fg_orgrelat 表的phid
            map.put("ShowModel", data.getOrgType());
            String orgrelatformDataStr = I8Converter.SetField(orgrelatformData, map);

            ArrayList<HashMap<String, Object>> nodedataDictList = new ArrayList<>();
            //TODO 根组织的phid需要视情况而定进行改变
            String relatindex = "614210413000001-";

            LambdaQueryWrapper<FgOrglist> queryWrapper2 = new LambdaQueryWrapper<>();
            queryWrapper2.eq(FgOrglist::getOcode, data.getOCode());
            List<FgOrglist> list2 = fgOrglistService.list(queryWrapper2);
            FgOrglist org = list2.get(0);

            String RelaIndex = relatindex + org.getPhid() + "-";
            Integer depth = RelaIndex.split("-").length;

            HashMap<String, Object> nodedataDict = new HashMap<>();
            nodedataDict.put("OCode", org.getOcode());//组织编码
            nodedataDict.put("OName", org.getOname());//组织名称
            nodedataDict.put("text", "(" + org.getOcode() + ")" + org.getOname());//(组织编码)组织名称

            LambdaQueryWrapper<FgOrglist> queryWrapper3 = new LambdaQueryWrapper<>();
            queryWrapper3.eq(FgOrglist::getPhid, org.getParentOrgid());
            List<FgOrglist> list3 = fgOrglistService.list(queryWrapper3);
            FgOrglist parentOrg = list3.get(0);

            nodedataDict.put("ParentOrg", parentOrg.getOcode());//父级组织编码
            nodedataDict.put("RelaIndex", RelaIndex);
            nodedataDict.put("index", 0);
            nodedataDict.put("OrderType", org.getIfcorp());
            nodedataDict.put("OrgType", org.getIfcorp());
            nodedataDict.put("OrgId", org.getPhid());//组织phid
            nodedataDict.put("ParentOrgId", parentOrg.getPhid());//父级组织phid
            nodedataDict.put("parentId", parentOrg.getPhid());//父级组织phid
            nodedataDict.put("BelongCuid", "");//所属单元
            nodedataDict.put("depth", depth);
            nodedataDict.put("SystemOrgType", "Y".equals(org.getOrgtype()) ? "ORG" : "DEPT");//单元CU,组织ORG,部门DEPT
            nodedataDictList.add(nodedataDict);
            String nodedataStr = I8Converter.SetTableRow(nodedata, nodedataDictList);

            List<NameValuePair> params = new ArrayList<>();
            params.add(new BasicNameValuePair("orgrelatfromData", orgrelatformDataStr));
            params.add(new BasicNameValuePair("nodedata", nodedataStr));
            params.add(new BasicNameValuePair("accper", ""));
            params.add(new BasicNameValuePair("uyear", ""));
            params.add(new BasicNameValuePair("ng3_logid", "315211026000006"));
            params.add(new BasicNameValuePair("value", "1"));

            I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/DMC/Org/OrgRelat/save", params);
            if (!i8ReturnModel.getIsOk()) {
                throw new RuntimeException(i8ReturnModel.getMessage());
            }
            //uipLog.info("saveOrgTree", "建树成功", JSONObject.toJSONString(data) + "--" + relatId);
            log.info("建树成功: {}", JSONObject.toJSONString(data) + "--" + relatId);
        } catch (Exception e) {
            throw new RuntimeException("保存组织树失败: " + e.getMessage());
        }
    }
}
