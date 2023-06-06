package com.newgrand.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
import com.newgrand.utils.i8util.EntityConverter;
import com.newgrand.utils.i8util.HttpHelper;
import com.newgrand.utils.i8util.I8Request;
import com.newgrand.utils.i8util.StringHelper;
import org.apache.http.Header;
import org.apache.http.NameValuePair;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Async;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Author: zhanglixin
 * @Data: 2022/9/12 14:40
 * @Description: 组织数据保存
 */
@Service
public class OrgService {

    @Autowired
    private UIPCommonMapper uipCommonMapper;
    @Autowired
    private I8Request i8Request;

    @Autowired
    private EntityConverter entityConverter;


    @Autowired
    private UipLog uipLog;

    @Autowired
    private FgOrglistMapper fgOrglistMapper;

    @Autowired
    private FgOrgrelatitemMapper fgOrgrelatitemMapper;

    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;


    //同步组织信息
    private static final String enterpriseformData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"UnisocialCredit\":\"\",\"RegDt\":\"\",\"RegMoney\":\"\",\"Person\":\"\",\"RegionId\":\"\",\"EnterNatureId\":\"\",\"TradeTypeId\":\"5\",\"OTax\":\"\",\"TaxPayerType\":\"\",\"OAddr\":\"\",\"OZip\":\"\",\"ParentCompId\":\"\",\"OCfo\":\"\",\"FcNatural\":1,\"OTel\":\"\",\"OFax\":\"\",\"PhId\":\"\",\"NationId\":\"\",\"ProvinceId\":\"\",\"CityId\":\"\",\"key\":\"\"}}}";
    private static final String organizationformData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"OCode\":\"\",\"OName\":\"\",\"Bopomofo\":\"\",\"CodeValue\":\"\",\"OrgType\":\"Y\",\"IsActive\":\"1\",\"CloseOrgDt\":\"\",\"EbDt\":\"\",\"EeDt\":\"\",\"GfiYear\":\"\",\"GfiCboo\":\"\",\"OrgOwner\":\"\",\"IsInner\":1,\"OMemo\":\"\",\"OrgNatura\":\"\",\"BeloCuid\":\"\",\"RelProject\":\"\",\"BelongDept\":\"\",\"WeChatId\":\"\",\"IsColleague\":\"1\",\"user_mdmcode\":\"\",\"user_sap\":\"\",\"user_nc\":\"\",\"PhId\":\"\",\"OrgIndex\":\"\",\"OrgLabel\":\"\",\"SystemOrgType\":\"ORG\",\"DataFlag\":\"1\",\"attrcode14\":\"\",\"attrcode18\":\"\",\"attrcode23\":\"\",\"attrcode30\":\"\",\"attrcode45\":\"\",\"attrcode46\":\"\",\"attrcode47\":\"\",\"IsWeChat\":\"\",\"IsNfcShow\":\"\",\"IsEnd\":\"\",\"IsGroup\":\"\",\"UnisocialCredit\":\"\",\"RegDt\":\"\",\"RegMoney\":\"\",\"Person\":\"\",\"RegionId\":\"\",\"EnterNatureId\":\"\",\"TradeTypeId\":\"\",\"OTax\":\"\",\"TaxPayerType\":\"\",\"OAddr\":\"\",\"OZip\":\"\",\"ParentCompId\":\"\",\"OCfo\":\"\",\"FcNatural\":1,\"OTel\":\"\",\"OFax\":\"\",\"NationId\":\"\",\"ProvinceId\":\"\",\"CityId\":\"\",\"key\":\"\"}}}";
    //同步部门信息
    private static final String organizationformData1 = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"OCode\":\"\",\"OName\":\"\",\"Bopomofo\":\"\",\"CodeValue\":\"\",\"OrgType\":\"N\",\"IsActive\":\"1\",\"CloseOrgDt\":\"\",\"EbDt\":\"\",\"EeDt\":\"\",\"GfiYear\":\"\",\"GfiCboo\":\"\",\"OrgOwner\":\"\",\"OMemo\":\"\",\"OrgNatura\":\"\",\"BeloCuid\":\"\",\"RelProject\":\"\",\"BelongDept\":\"\",\"WeChatId\":\"\",\"IsColleague\":\"1\",\"user_mdmcode\":\"\",\"user_sap\":\"\",\"user_nc\":\"\",\"IsInner\":0,\"PhId\":\"\",\"OrgIndex\":\"\",\"OrgLabel\":\"\",\"SystemOrgType\":\"DEPT\",\"DataFlag\":\"1\",\"IsWeChat\":\"\",\"IsNfcShow\":\"\",\"IsEnd\":\"\",\"attrcode46\":\"\",\"IsGroup\":\"\",\"ParentOrgId\":\"\",\"EmpCode\":\"\",\"OTax\":\"\",\"DeptAttr\":\"\",\"key\":\"\"}}}";
    private static final String enterpriseformData1 = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"UnisocialCredit\":\"\",\"RegDt\":\"\",\"RegMoney\":\"\",\"Person\":\"\",\"RegionId\":\"\",\"EnterNatureId\":\"\",\"TradeTypeId\":\"\",\"OTax\":\"\",\"TaxPayerType\":\"\",\"OAddr\":\"\",\"OZip\":\"\",\"ParentCompId\":\"\",\"OCfo\":\"\",\"FcNatural\":1,\"OTel\":\"\",\"OFax\":\"\",\"PhId\":\"\",\"NationId\":\"\",\"ProvinceId\":\"\",\"CityId\":\"\",\"key\":\"\"}}}";

    private static final String stationMstFormStr = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"CNo\":\"\",\"CName\":\"\",\"OtherCName\":\"\",\"StationKind\":\"\",\"PositionCode\":\"\",\"Cboo\":\"\",\"StationLevel\":\"\",\"Actor\":\"\",\"StationEmp\":\"\",\"PCode\":\"\",\"ChildPhId\":\"\",\"JobClass\":\"0\",\"Profession\":\"0\",\"CDescript\":\"\",\"PositionGrade_Name\":\"\",\"PositionLevel_Name\":\"\",\"StationLevelForPos_Name\":\"\",\"PhId\":\"\",\"EnableFlg\":\"1\",\"Usesta\":\"0\",\"CStatus\":\"\",\"CUser\":\"\",\"OldActor\":\"\",\"Attachment\":\"\",\"key\":\"\"}}}";

    @Value("${i8.RelatLgPhid}")
    private String RelatLgPhid;

    @Value("${i8.Relat23Phid}")
    private String Relat23Phid;

    @Value("${i8.Relat18Phid}")
    private String Relat18Phid;

    @Value("${i8.Relat14Phid}")
    private String Relat14Phid;//财务

    @Value("${oa.url}")
    private String oaUrl;

    @Async("asyncServiceExecutor")
    @Scheduled(cron = "0 0 12,23 * * ?")
    public void SyncDataScheduled(){
        SyncData("");
    }

    /**
     * 定时同步分部信息
     */


    public void SyncData(String modified){
        try {
            if(StringUtils.isEmpty(modified)){
                Date now = new Date();
                SimpleDateFormat bartDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Calendar cal = Calendar.getInstance();
                cal.setTime(now);
                cal.add(Calendar.DATE,-3);
                modified = bartDateFormat.format(cal.getTime());
            }
            JSONObject queryJO = new JSONObject();
            JSONObject queryParams = new JSONObject();
            queryParams.put("modified",modified);
            queryParams.put("pagesize",9999);
            queryParams.put("curpage",1);
            queryJO.put("params",queryParams);
            StringEntity entity = new StringEntity(queryJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String subcompanyUrl = oaUrl+"/api/hrm/resful/getHrmsubcompanyWithPage";
            String subcompanyMsg = HttpHelper.Post(subcompanyUrl,entity,headers);
            if(!StringUtils.isEmpty(subcompanyMsg)){
                JSONObject subcompanyJO = JSONObject.parseObject(subcompanyMsg);
                if("1".equals(subcompanyJO.getString("code"))){
                    JSONObject joData = subcompanyJO.getJSONObject("data");
                    int totalSize = joData.getIntValue("totalSize");
                    if(totalSize>0){
                        JSONArray dataListJA = joData.getJSONArray("dataList");
                        int count = dataListJA.size();
                        for(int i=0;i<count;i++){
                            JSONObject subJO = dataListJA.getJSONObject(i);
                            OrgInfo orgInfo = new OrgInfo();
                            String supsubcomid = subJO.getString("supsubcomid");
                            supsubcomid = StringUtils.isEmpty(supsubcomid)?"0":supsubcomid;
                            String user_i6pbm = subJO.getString("subcompanycode");
                            user_i6pbm = StringUtils.isEmpty(user_i6pbm)?"":user_i6pbm;
                            String fwid = subJO.getString("id");
                            orgInfo.oname = subJO.getString("subcompanydesc");
                            if(orgInfo.oname.contains("合作方"))continue;//合作方下面的数据都不同步
                            orgInfo.ifcorp = "N";
                            orgInfo.isactive = "1";
                            orgInfo.orgtype = "N";
                            orgInfo.ocode = supsubcomid+"."+fwid;
                            if(orgInfo.oname.contains("公司")){
                                orgInfo.ifcorp = "Y";
                                orgInfo.isactive = "1";
                                orgInfo.orgtype = "Y";
                                orgInfo.ocode = fwid;
                            }
                            orgInfo.parentocode = supsubcomid;
                            CodeMsg codeMsg = SaveOrg(orgInfo);
                            if("S".equals(codeMsg.code)){
                                //更新编码
                                UpdateWrapper updateFgOrglistWrapper = new UpdateWrapper();
                                updateFgOrglistWrapper.eq("ocode", orgInfo.ocode);
                                updateFgOrglistWrapper.set("user_fwid",fwid);
                                updateFgOrglistWrapper.set("user_fwtype","0");
                                //初始化同步下 后续不进行同步
                                //updateFgOrglistWrapper.set("user_i6pbm",user_i6pbm);
                                fgOrglistMapper.update(null,updateFgOrglistWrapper);
                            }
                            uipLog.info("orgsync", "同步组织","code:"+orgInfo.ocode+",名称:"+orgInfo.oname+",同步返回:"+JSON.toJSONString(codeMsg));

                        }
                    }
                }
            }

        }catch (Exception ex){
            uipLog.error("orgsync", "同步组织","同步异常:"+ex.getMessage());
        }

    }

    @Async("asyncServiceExecutor")
    @Scheduled(cron = "0 0 12,23 * * ?")
    public void syncDeptScheduled(){
        syncDept("");
    }


    public void syncDept(String modified) {
        try {
            if(StringUtils.isEmpty(modified)){
                Date now = new Date();
                SimpleDateFormat bartDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                Calendar cal = Calendar.getInstance();
                cal.setTime(now);
                cal.add(Calendar.DATE,-3);
                modified = bartDateFormat.format(cal.getTime());
            }
            JSONObject queryJO = new JSONObject();
            JSONObject queryParams = new JSONObject();
            queryParams.put("modified",modified);
            queryParams.put("pagesize",9999);
            queryParams.put("curpage",1);
            queryJO.put("params",queryParams);
            StringEntity entity = new StringEntity(queryJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String subcompanyUrl = oaUrl+"/api/hrm/resful/getHrmdepartmentWithPage";
            String subcompanyMsg = HttpHelper.Post(subcompanyUrl,entity,headers);
            if(!StringUtils.isEmpty(subcompanyMsg)){
                JSONObject subcompanyJO = JSONObject.parseObject(subcompanyMsg);
                if("1".equals(subcompanyJO.getString("code"))){
                    JSONObject joData = subcompanyJO.getJSONObject("data");
                    int totalSize = joData.getIntValue("totalSize");
                    if(totalSize>0){
                        JSONArray dataListJA = joData.getJSONArray("dataList");
                        int count = dataListJA.size();
                        for(int i=0;i<count;i++){
                            JSONObject subJO = dataListJA.getJSONObject(i);
                            OrgInfo orgInfo = new OrgInfo();
                            String fwid = subJO.getString("id");
                            orgInfo.oname = subJO.getString("departmentname");
                            String user_i6pbm = subJO.getString("departmentcode");
                            user_i6pbm = StringUtils.isEmpty(user_i6pbm)?"":user_i6pbm;
                            orgInfo.ifcorp = "N";
                            orgInfo.isactive = "1";
                            orgInfo.orgtype = "N";
                            String supdepid = subJO.getString("supdepid");// 上级部门id
                            String subcompanyid1 = subJO.getString("subcompanyid1");//分部id
                            if("0".equals(supdepid)||StringUtils.isEmpty(supdepid)){
                                //查询分部对应i8的数据
                                QueryWrapper<FgOrglist> queryParentWrapper = new QueryWrapper<>();
                                queryParentWrapper.eq("user_fwid",subcompanyid1)
                                        .eq("user_fwtype","0");
                                List<FgOrglist> parentFoList = fgOrglistMapper.selectList(queryParentWrapper);
                                if(parentFoList==null||parentFoList.size()==0){
                                    continue;
                                }
                                FgOrglist parentFO = parentFoList.get(0);
                                String parentPhid = parentFO.getPhid();
                                String parentOrgId = parentFO.getParentOrgid();
                                orgInfo.parentocode = parentFO.getOcode();
                                orgInfo.ocode = parentFO.getOcode()+"."+fwid;
                            }else{
                                //查询上级部门对应i8的数据
                                QueryWrapper<FgOrglist> queryParentWrapper = new QueryWrapper<>();
                                queryParentWrapper.eq("user_fwid",supdepid)
                                        .eq("user_fwtype","1");
                                List<FgOrglist> parentFoList = fgOrglistMapper.selectList(queryParentWrapper);
                                if(parentFoList==null||parentFoList.size()==0){
                                    continue;
                                }
                                FgOrglist parentFO = parentFoList.get(0);
                                String parentPhid = parentFO.getPhid();
                                String parentOrgId = parentFO.getParentOrgid();
                                orgInfo.parentocode = parentFO.getOcode();
                                orgInfo.ocode = parentFO.getOcode()+"."+fwid;
                            }

                            CodeMsg codeMsg = SaveOrg(orgInfo);
                            if("S".equals(codeMsg.code)){
                                //更新编码
                                UpdateWrapper updateFgOrglistWrapper = new UpdateWrapper();
                                updateFgOrglistWrapper.eq("ocode", orgInfo.ocode);
                                updateFgOrglistWrapper.set("user_fwid",fwid);
                                updateFgOrglistWrapper.set("user_fwtype","1");
                                //初始化同步下 后续不进行同步
                                //updateFgOrglistWrapper.set("user_i6pbm",user_i6pbm);
                                fgOrglistMapper.update(null,updateFgOrglistWrapper);
                            }
                            uipLog.info("orgsync", "同步组织","code:"+orgInfo.ocode+",名称:"+orgInfo.oname+",同步返回:"+JSON.toJSONString(codeMsg));

                        }
                    }
                }
            }

        }catch (Exception ex){
            uipLog.error("orgsync", "同步组织","同步异常:"+ex.getMessage());
        }
    }


    public CodeMsg SaveOrg(OrgInfo orgInfo){
        CodeMsg codeMsg = new CodeMsg();
        try
        {
            QueryWrapper<FgOrglist> queryParentWrapper = new QueryWrapper<>();
            queryParentWrapper.eq("ocode",orgInfo.parentocode);
            List<FgOrglist> parentFoList = fgOrglistMapper.selectList(queryParentWrapper);
            if(parentFoList==null||parentFoList.size()==0){
                codeMsg.code = "E";
                codeMsg.msg = "上级组织不存在";
                return codeMsg;
            }
            String parentOrg = "";
            FgOrglist parentFo = parentFoList.get(0);
            //判断上级是部门还是组织
            //上级如果是部门  那上级的parent_orgid就是归属组织phid  上级如果是组织  那上级的phid就是归属组织phid
            parentOrg = parentFo.getPhid();
            String parent_orgid = parentFo.getParentOrgid();
            if(!org.apache.commons.lang3.StringUtils.isEmpty(parent_orgid)&&!"0".equals(parent_orgid)){
                parentOrg = parent_orgid;
            }

            String systemOrgType = "";
            String orgType = "";
            if ("Y".equals(orgInfo.orgtype)) {
                systemOrgType = "ORG";
                orgType = "Y";
            } else {
                systemOrgType = "DEPT";
                orgType = "N";
            }
            //所属单元
            String BeloCuid = "";
            QueryWrapper<FgOrgrelatitem> queryBelongCuidWrapper = new QueryWrapper<>();
            queryBelongCuidWrapper.eq("org_id",parentOrg);
            List<FgOrgrelatitem> foCuidList = fgOrgrelatitemMapper.selectList(queryBelongCuidWrapper);
            if(foCuidList!=null&&foCuidList.size()>0){
                BeloCuid = foCuidList.get(0).getBelongtoCuid();
            }

            QueryWrapper<FgOrglist> queryIsExistWrapper = new QueryWrapper<>();
            queryIsExistWrapper.eq("ocode",orgInfo.ocode);
            List<FgOrglist> foList = fgOrglistMapper.selectList(queryIsExistWrapper);
            if(foList==null||foList.size()==0){
                //新增
                List<NameValuePair> urlParameters = new ArrayList<>();
                HashMap<String, Object> mapInfo = new HashMap<>();
                mapInfo.put("OCode", orgInfo.ocode);
                mapInfo.put("OName", orgInfo.oname);
                mapInfo.put("SystemOrgType", systemOrgType);
                mapInfo.put("OrgType", orgType);
                mapInfo.put("UnisocialCredit", orgInfo.unisocialcredit);


                if ("DEPT".equals(systemOrgType)) {//部门
                    mapInfo.put("ParentOrgId", parentOrg);
                    urlParameters.add(new BasicNameValuePair("enterpriseformData", enterpriseformData1));
                    urlParameters.add(new BasicNameValuePair("orgtype", "N"));
                    urlParameters.add(new BasicNameValuePair("organizationformData", entityConverter.SetFieldForm(organizationformData1, mapInfo)));
                    urlParameters.add(new BasicNameValuePair("orgattrgridData", "")); //47 单元（）
                } else {//组织
                    //统一社会信用代码
                    HashMap<String, Object> entMap = new HashMap<>();
                    entMap.put("UnisocialCredit", orgInfo.unisocialcredit);

                    urlParameters.add(new BasicNameValuePair("enterpriseformData", entityConverter.SetFieldForm(enterpriseformData, entMap)));
                    urlParameters.add(new BasicNameValuePair("orgtype", "Y"));
                    urlParameters.add(new BasicNameValuePair("organizationformData", entityConverter.SetFieldForm(organizationformData, mapInfo)));
                    urlParameters.add(new BasicNameValuePair("orgattrgridData", "lg,18,23,30,")); //47 单元（）
                }
                urlParameters.add(new BasicNameValuePair("attachGuid", ""));
                String i8rv = i8Request.PostFormSync("/DMC/Org/Organization/save", urlParameters);
                uipLog.info("orgsync", "同步组织","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+i8rv);
                if (org.apache.commons.lang3.StringUtils.isEmpty(i8rv)) {
                    codeMsg.code = "E";
                    codeMsg.msg = "调用i8的保存组织信息接口返回为空";
                    return codeMsg;
                }
                JSONObject i8rvJson = JSONObject.parseObject(i8rv);
                if (i8rvJson.getString("Status").equals("success")) {
                    String newphId = i8rvJson.getJSONArray("KeyCodes").getString(0);

                    //添加树节点
                    OrgModel orgModel = new OrgModel();
                    orgModel.ocode = orgInfo.ocode;
                    orgModel.oname = orgInfo.oname;
                    orgModel.parentocode = orgInfo.parentocode;
                    orgModel.codevalue = orgInfo.codevalue;
                    orgModel.isactive = "1";
                    orgModel.orgtype = systemOrgType;
                    orgModel.curPhId = BeloCuid;
                    orgModel.parentPhId = parentOrg;

                    AddTreeMsg addTreeMsg = AddTree(orgModel, newphId, "lg", RelatLgPhid);
                    uipLog.info("orgsync", "同步lg组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);
                    addTreeMsg = AddTree(orgModel, newphId, "18", Relat18Phid);
                    uipLog.info("orgsync", "同步18组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);
                    addTreeMsg = AddTree(orgModel, newphId, "23", Relat23Phid);
                    uipLog.info("orgsync", "同步23组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);

                    codeMsg.code = "S";
                    codeMsg.msg = "保存成功";
                    return codeMsg;
                } else {
                    codeMsg.code = "E";
                    codeMsg.msg = "保存组织信息失败:"+i8rv;
                    return codeMsg;
                }
            }else{
                //更新
                //如果是组织数据  需要更新往来单位名称
                if ("Y".equals(orgInfo.orgtype)) {
                    //更新往来单位数据
                    UpdateWrapper updateEnterpriseWrapper = new UpdateWrapper();
                    updateEnterpriseWrapper.eq("compno", orgInfo.ocode);
                    updateEnterpriseWrapper.set("compname",orgInfo.oname);
                    fg3EnterpriseMapper.update(null,updateEnterpriseWrapper);
                }

                String parentOrgid = "0";
                if ("N".equals(orgInfo.orgtype)) {
                    parentOrgid = parentOrg;
                }
                Date now = new Date();
                SimpleDateFormat bartDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String nowTime = bartDateFormat.format(now);

                UpdateWrapper updateFgOrglistWrapper = new UpdateWrapper();
                updateFgOrglistWrapper.eq("ocode", orgInfo.ocode);
                updateFgOrglistWrapper.set("ng_update_dt",now);
                updateFgOrglistWrapper.set("oname",orgInfo.oname);
                //updateFgOrglistWrapper.set("system_orgType",systemOrgType);
                updateFgOrglistWrapper.set("parent_orgid",parentOrgid);
                updateFgOrglistWrapper.set("isActive",orgInfo.isactive);
                fgOrglistMapper.update(null,updateFgOrglistWrapper);


                if("1".equals(orgInfo.isactive)){
                    //添加树节点
                    OrgModel orgModel = new OrgModel();
                    orgModel.ocode = orgInfo.ocode;
                    orgModel.oname = orgInfo.oname;
                    orgModel.parentocode = orgInfo.parentocode;
                    orgModel.codevalue = orgInfo.codevalue;
                    orgModel.isactive = "1";
                    orgModel.orgtype = systemOrgType;
                    orgModel.curPhId = BeloCuid;
                    orgModel.parentPhId = parentOrg;
                    String orgPhid1 = foList.get(0).getPhid();
                    AddTreeMsg addTreeMsg = AddTree(orgModel, orgPhid1, "lg", RelatLgPhid);
                    uipLog.info("orgsync", "同步lg组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);
                    AddTree(orgModel, orgPhid1, "18", Relat18Phid);
                    uipLog.info("orgsync", "同步18组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);
                    AddTree(orgModel, orgPhid1, "23", Relat23Phid);
                    uipLog.info("orgsync", "同步23组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);
                }else{
                    //移除组织树上的节点
                    QueryWrapper<FgOrgrelatitem> queryOcodeWrapper = new QueryWrapper<>();
                    queryOcodeWrapper.eq("ocode",orgInfo.parentocode);
                    fgOrgrelatitemMapper.delete(queryOcodeWrapper);
                }

                codeMsg.code = "S";
                codeMsg.msg = "修改成功";
            }

        }catch (Exception ex)
        {
            codeMsg.code = "E";
            codeMsg.msg = "接口异常:"+ex.getMessage();
        }
        return codeMsg;
    }


    /**
     * 功能描述: 更新不同的树结构,返回出错消息
     *
     * @Param: [desc2, parentcode]
     * @Return: java.lang.String
     * @Author: xienb
     * @Date: 2020/12/3
     */
    private AddTreeMsg AddTree(OrgModel model, String orgPhid, String relatid, String relatPhid) {
        AddTreeMsg addTreeMsg = new AddTreeMsg();
        try {
            TreeNode treeNode = new TreeNode();
            treeNode.OCode = model.ocode;
            treeNode.OrgId = orgPhid;
            treeNode.ParentOrg = model.parentocode;
            treeNode.OName = model.oname;
            treeNode.OrgType = model.orgtype;
            treeNode.OrderType = model.orgtype;
            treeNode.AttrCode = relatid;
            treeNode.RelatId = relatid;
            treeNode.PhId = relatPhid;
            treeNode.curPhId = model.curPhId;
            //先判断上级是否已经同步到组织表里面了
            QueryWrapper<FgOrglist> queryParentIsExistWrapper = new QueryWrapper<>();
            queryParentIsExistWrapper.eq("ocode",model.parentocode);
            List<FgOrglist> parentFoList = fgOrglistMapper.selectList(queryParentIsExistWrapper);
            if(parentFoList==null||parentFoList.size()==0){
                addTreeMsg.code = "error";
                addTreeMsg.msg = "请先同步上级组织数据";
                return addTreeMsg;
            }
            //判断上级组织是否已经在组织关系树上
            QueryWrapper<FgOrgrelatitem> queryParentIsExistTreeWrapper = new QueryWrapper<>();
            queryParentIsExistTreeWrapper.eq("ocode",model.parentocode).eq("relatid",treeNode.RelatId);
            List<FgOrgrelatitem> parentFoItemList = fgOrgrelatitemMapper.selectList(queryParentIsExistTreeWrapper);
            if(parentFoItemList==null||parentFoItemList.size()==0){
                addTreeMsg.code = "error";
                addTreeMsg.msg = "请先同步上级组织关系树数据";
                return addTreeMsg;
            }

            //判断当前节点是否在关系树上
            QueryWrapper<FgOrgrelatitem> queryOcodeIsExistTreeWrapper = new QueryWrapper<>();
            queryOcodeIsExistTreeWrapper.eq("ocode",treeNode.OCode).eq("relatid",treeNode.RelatId);
            List<FgOrgrelatitem> foItemList = fgOrgrelatitemMapper.selectList(queryOcodeIsExistTreeWrapper);
            if(foItemList==null||foItemList.size()==0){
                addTreeMsg = AddTreeNode(treeNode);
            }else{
                //可以特殊处理 判断上级是否发生变化
                addTreeMsg.code = "success";
                addTreeMsg.msg = "添加树结构成功";
            }
            return addTreeMsg;
        } catch (Exception ex) {
            ex.printStackTrace();
            addTreeMsg.code = "error";
            addTreeMsg.msg = "AddTree方法出现异常:" + ex.getMessage();
            return addTreeMsg;
        }
    }

    /**
     * 功能描述: 更新树结点数据
     *
     * @Param: [treeNode]
     * @Return: com.newgrand.secdev.domain.AddTreeMsg
     * @Author: xienb
     * @Date: 2020/12/4
     */
    private AddTreeMsg AddTreeNode(TreeNode treeNode) {
        AddTreeMsg addTreeMsg = new AddTreeMsg();
        try {
            //查上级关系树的相关数据
            QueryWrapper<FgOrgrelatitem> queryParentTreeWrapper = new QueryWrapper<>();
            queryParentTreeWrapper.eq("ocode",treeNode.ParentOrg).eq("relatid",treeNode.RelatId);
            List<FgOrgrelatitem> foParentItemList = fgOrgrelatitemMapper.selectList(queryParentTreeWrapper);
            if(foParentItemList==null||foParentItemList.size()==0){

            }else{
                FgOrgrelatitem fgOrgrelatitem = foParentItemList.get(0);
                String relatindex = fgOrgrelatitem.getRelatindex();//层级
                String parentPhid = fgOrgrelatitem.getOrgId();//父级phid
                String parentOCode = fgOrgrelatitem.getOcode();//父级编码
                if (relatindex.length() > 0) {
                    QueryWrapper<FgOrgrelatitem> queryTreeIndexWrapper = new QueryWrapper<>();
                    queryTreeIndexWrapper.likeRight("relatindex",relatindex).eq("relatid",treeNode.RelatId).eq("parent_orgid",parentPhid);
                    List<FgOrgrelatitem> treeItemList = fgOrgrelatitemMapper.selectList(queryTreeIndexWrapper);
                    Integer index = 0;
                    if(treeItemList==null||treeItemList.size()==0){
                        index = 0;
                    }else{
                        index = treeItemList.size();
                    }
                    HashMap<String, Object> orgrelatfromDataDict = new HashMap<>();
                    ArrayList<HashMap<String, Object>> nodedataDictList = new ArrayList<>();
                    HashMap<String, Object> nodedataDict = new HashMap<>();

                    orgrelatfromDataDict.put("RelatId", treeNode.RelatId);
                    orgrelatfromDataDict.put("AttrCode", treeNode.AttrCode);
                    orgrelatfromDataDict.put("PhId", treeNode.PhId);//fg_orgrelat 表的phid
                    orgrelatfromDataDict.put("key", treeNode.PhId);//fg_orgrelat 表的phid
                    //uipLog.info("orgsync", "同步组织关系树","3333333333");
                    nodedataDict.put("OCode", treeNode.OCode);//组织编码
                    nodedataDict.put("OName", treeNode.OName);//组织名称
                    nodedataDict.put("text", "(" + treeNode.OCode + ")" + treeNode.OName);//(组织编码)组织名称
                    nodedataDict.put("ParentOrg", parentOCode);//父级组织编码
                    nodedataDict.put("RelaIndex", relatindex + treeNode.OrgId + "-");
                    nodedataDict.put("index", index);
                    nodedataDict.put("OrderType", treeNode.OrderType);
                    nodedataDict.put("OrgType", treeNode.OrgType);
                    nodedataDict.put("OrgId", treeNode.OrgId);//组织phid
                    nodedataDict.put("ParentOrgId", parentPhid);//父级组织phid
                    nodedataDict.put("parentId", parentPhid);//父级组织phid
                    nodedataDict.put("depth", "");
                    nodedataDict.put("BelongCuid", treeNode.curPhId);//所属单元
                    if (treeNode.OrgType.equals("DEPT")) {
                        nodedataDict.put("SystemOrgType", "DEPT");//组织ORG,部门DEPT
                    } else {
                        nodedataDict.put("SystemOrgType", "ORG");//组织ORG,部门DEPT
                    }
                    nodedataDictList.add(nodedataDict);
                    String orgrelatfromStr = "{\"form\":{\"key\":\"PhId\",\"modifiedRow\":{\"RelatId\":\"\",\"RelatName\":\"\",\"EbDt\":\"\",\"EeDt\":\"\",\"Descript\":\"\",\"AttrCode\":\"\",\"ShowModel\":\"Y\",\"PhId\":\"\",\"key\":\"\"}}}";
                    String nodedataStr = "[{\"row\":{\"PhId\":\"\",\"RelatId\":\"\",\"SystemOrgType\":\"CU\",\"OCode\":\"\",\"ParentOrg\":\"\",\"RelaIndex\":\"\",\"index\":\"\",\"OrderType\":\"\",\"OrgId\":\"\",\"ParentOrgId\":\"\",\"NgRecordVer\":0,\"OName\":\"\",\"text\":\"\",\"IfCorp\":\"\",\"Selected\":\"\",\"DeptBelongOrg\":\"\",\"IsEnd\":\"\",\"OrgType\":\"\",\"BelongCuid\":\"\",\"parentId\":\"\",\"depth\":\"\",\"expanded\":false,\"expandable\":true,\"checked\":null,\"leaf\":true,\"cls\":\"\",\"iconCls\":\"no-icon\",\"icon\":\"\",\"root\":false,\"isLast\":true,\"isFirst\":false,\"allowDrop\":true,\"allowDrag\":true,\"loaded\":false,\"loading\":false,\"href\":\"\",\"hrefTarget\":\"\",\"qtip\":\"\",\"qtitle\":\"\",\"qshowDelay\":0,\"children\":null,\"key\":null}}]";

                    List<NameValuePair> urlParameters = new ArrayList<>();
                    urlParameters.add(new BasicNameValuePair("orgrelatfromData", entityConverter.SetFieldForm(orgrelatfromStr, orgrelatfromDataDict)));
                    urlParameters.add(new BasicNameValuePair("nodedata", entityConverter.SetTableRow(nodedataStr, nodedataDictList)));
                    String i8rv = i8Request.PostFormSync("/DMC/Org/OrgRelat/save", urlParameters);
                    //uipLog.info("orgsync", "同步组织关系树","保存返回:"+i8rv);
                    if (org.apache.commons.lang3.StringUtils.isEmpty(i8rv)) {
                        addTreeMsg.code = "error";
                        addTreeMsg.msg = "添加树结构请求异常";
                    } else {
                        JSONObject i8rvJson = JSON.parseObject(i8rv);
                        if (i8rvJson.getString("Status").equals("success")) {
                            addTreeMsg.code = "success";
                            addTreeMsg.msg = "添加树结构成功";
                        } else {
                            addTreeMsg.code = "error";
                            addTreeMsg.msg = "添加树结构失败:" + i8rvJson.getString("Msg");
                        }
                    }
                }
            }
            return addTreeMsg;
        } catch (Exception ex) {
            ex.printStackTrace();
            addTreeMsg.code = "error";
            addTreeMsg.msg = "AddTreeNode方法出现异常:" + ex.getMessage();
            return addTreeMsg;
        }
    }


}