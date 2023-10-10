package com.newgrand.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
import com.newgrand.service.HROrgDeptSerice;
import com.newgrand.utils.i8util.*;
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

    @Value("${eas.url}")
    private String easUrl;

    @Autowired
    private EASTokenHelper easTokenHelper;

    @Autowired
    private HROrgDeptSerice hrOrgDeptSerice;

    @Autowired
    private HROrgDeptMapper hrOrgDeptMapper;


    @Autowired
    private FgOrgtoattrMapper fgOrgtoattrMapper;

    @Async("asyncServiceExecutor")
    @Scheduled(cron = "0 0 12,23 * * ?")
    public void SyncDataScheduled(){
        SyncData("");
    }

    public void SyncData(String modified){
        String oname = "";
        try {
            SimpleDateFormat bartDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            if(StringUtils.isEmpty(modified)){
                Date now = new Date();
                Calendar cal = Calendar.getInstance();
                cal.setTime(now);
                cal.add(Calendar.DATE,-3);
                modified = bartDateFormat.format(cal.getTime());
            }

            //查询金蝶的组织部门信息 金蝶返回的数据不是按上下级排序返回的
            uipCommonMapper.dynamicSql("TRUNCATE TABLE hrorgdept");//先清空中间表数据

            JSONObject queryParams = new JSONObject();
            JSONArray dataJA = new JSONArray();
            queryParams.put("api","OrgFacade-getBaseUnit");
            queryParams.put("data",dataJA);
            StringEntity entity = new StringEntity(queryParams.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("orgsync", "同步组织","token:"+token);
            String subcompanyUrl = easUrl+"/easportal/openapi/api?token="+token;
            String subcompanyMsg = HttpHelper.Post(subcompanyUrl,entity,headers);
            uipLog.info("orgsync", "同步组织","token:"+token+",返回:"+subcompanyMsg);
            List<HROrgDept> hrOrgDepts = new ArrayList<>();

            if(!StringUtils.isEmpty(subcompanyMsg)){
                JSONObject subcompanyJO = JSONObject.parseObject(subcompanyMsg);
                if("0".equals(subcompanyJO.getString("errCode"))){
                    String data = subcompanyJO.getString("data");
                    //data = data.replace("\\","");
                    JSONObject dataJO = JSONObject.parseObject(data);
                    JSONArray resultJA = dataJO.getJSONArray("result");
                    int count = resultJA.size();

                    for(int i=0;i<count;i++){
                        JSONObject item = resultJA.getJSONObject(i);
                        boolean isadminorgunit = item.getBooleanValue("isadminorgunit");//是否行政组织
                        boolean issealupadmin = item.getBooleanValue("issealupadmin");//是否封存行政组织
                        boolean iscompanyorgunit = item.getBooleanValue("iscompanyorgunit");//是否财务组织
                        boolean issealupcompany = item.getBooleanValue("issealupcompany");//是否封存财务组织
                        boolean iscostcenterorgunit = item.getBooleanValue("iscostcenterorgunit");//是否成本中心组织
                        boolean issealupcost = item.getBooleanValue("issealupcost");//是否封存成本中心组织
                        boolean isousealup = item.getBooleanValue("isousealup");//是否封存
                        //if(!isadminorgunit) continue;
                        String isactive = "1";
                        /*
                        if(item.containsKey("isousealup")){
                            boolean isousealup = item.getBooleanValue("isousealup");// 是否封存 false否、true是
                            if(isousealup) isactive = "0";
                        }

                         */

                        String laytype = item.getString("laytype");
                        String orgtype = "Y";

                        if("集团".equals(laytype)||"公司".equals(laytype)){
                            orgtype = "Y";
                        }else{
                            orgtype = "N";
                        }
                        String pkfather = item.getString("parentadminid");
                        if((!isadminorgunit)&&iscompanyorgunit){
                            //财务组织 不是行政组织
                            orgtype = "Y";
                            pkfather = item.getString("parentcompanyid");
                        }
                        oname = item.getString("name");
                        String code = item.getString("code");//助记码
                        oname = StringUtils.isEmpty(code)?oname:code;
                        String lastupdatetime = item.getString("lastupdatetime");
                        HROrgDept hrOrgDept = HROrgDept.builder()
                                .uuid(UUID.randomUUID().toString())
                                .pk(item.getString("id"))
                                .code(item.getString("number"))
                                .name(oname)
                                .pkfather(pkfather)
                                .isactive(isactive)
                                .orgtype(orgtype).userBrId(item.getString("brorgnumber"))
                                .isadminorgunit(isadminorgunit==true?"1":"0")
                                .issealupadmin(issealupadmin==true?"1":"0")
                                .iscompanyorgunit(iscompanyorgunit==true?"1":"0")
                                .iscostcenterorgunit(iscostcenterorgunit==true?"1":"0")
                                .issealupcompany(issealupcompany==true?"1":"0")
                                .issealupcost(issealupcost==true?"1":"0")
                                .isousealup(isousealup==true?"1":"0").lastupdatetime(lastupdatetime)
                                .build();
                        //hrOrgDeptMapper.insert(hrOrgDept);
                        hrOrgDepts.add(hrOrgDept);
                    }
                    //批量保存方法  存入中间表
                    hrOrgDeptSerice.saveBatch(hrOrgDepts);
                }
            }
            List<HROrgDept> hrOrgDeptList = hrOrgDeptMapper.getData("select * from hrorgdepttree");
            if(hrOrgDeptList!=null&&hrOrgDeptList.size()>0){
                int count = hrOrgDeptList.size();
                for(int i=0;i<count;i++){
                    HROrgDept hrOrgDept = hrOrgDeptList.get(i);
                    String flastUpdateTime = hrOrgDept.getLastupdatetime();
                    //只同步对应更新日期之后的数据
                    Date modifiedDate = bartDateFormat.parse(modified);
                    Date flastUpdateDate = bartDateFormat.parse(flastUpdateTime);
                    if(flastUpdateDate.before(modifiedDate)){
                        continue;
                    }

                    OrgInfo orgInfo = new OrgInfo();
                    String easCode = hrOrgDept.getCode();
                    String pk = hrOrgDept.getPk();
                    orgInfo.oname = hrOrgDept.getName();
                    QueryWrapper<FgOrglist> fgOrglistQueryWrapper = new QueryWrapper<>();
                    fgOrglistQueryWrapper.eq("user_easid",pk);
                    List<FgOrglist> fgOrglistList = fgOrglistMapper.selectList(fgOrglistQueryWrapper);
                    if(fgOrglistList!=null&&fgOrglistList.size()>0){
                        FgOrglist fgOrglist = fgOrglistList.get(0);
                        String i8Ocode = fgOrglist.getOcode();
                        i8Ocode = i8Ocode.replace("old","");//去掉标识
                        if(!i8Ocode.equals(easCode)){
                            //不一样时以金蝶编码进行更新一遍
                            //组织编码唯一性 可能编码已经存在 将已存在的编码更新_old
                            uipLog.info("orgsync", "同步组织","新编码:"+easCode+",EASid:"+pk+",老编码:"+i8Ocode);
                            QueryWrapper<FgOrglist> ocodeQuery = new QueryWrapper<>();
                            ocodeQuery.eq("ocode",easCode);//查询新编码是否和老数据的编码一致
                            List<FgOrglist> orglistList = fgOrglistMapper.selectList(ocodeQuery);
                            if(orglistList!=null&&orglistList.size()>0){
                                FgOrglist orglist = orglistList.get(0);

                                UpdateWrapper updateWrapperOld = new UpdateWrapper();
                                updateWrapperOld.eq("ocode", easCode);
                                updateWrapperOld.set("ocode",easCode+"old");//加个后缀标识 解决表编码唯一性更新问题
                                fgOrglistMapper.update(null,updateWrapperOld);

                                if("Y".equals(fgOrglist.getOrgtype())){
                                    //更新往来单位表
                                    UpdateWrapper updateWrapper2 = new UpdateWrapper();
                                    updateWrapper2.eq("compno", easCode);
                                    updateWrapper2.set("compno",easCode+"old");
                                    fg3EnterpriseMapper.update(null,updateWrapper2);
                                }
                            }

                            UpdateWrapper updateWrapper = new UpdateWrapper();
                            updateWrapper.eq("user_easid", pk);
                            updateWrapper.set("ocode",easCode);//更新为新组织编码
                            fgOrglistMapper.update(null,updateWrapper);

                            //组织属性表更新
                            UpdateWrapper updateWrapper1 = new UpdateWrapper();
                            updateWrapper1.eq("ocode", i8Ocode);
                            updateWrapper1.set("ocode",easCode);
                            fgOrgtoattrMapper.update(null,updateWrapper1);

                            if("Y".equals(fgOrglist.getOrgtype())){
                                //更新往来单位表
                                UpdateWrapper updateWrapper2 = new UpdateWrapper();
                                updateWrapper2.eq("compno", i8Ocode);
                                updateWrapper2.set("compno",easCode);
                                fg3EnterpriseMapper.update(null,updateWrapper2);
                            }

                            //编码调整了 组织节点的层级关系变了 先删除
                            QueryWrapper<FgOrgrelatitem> queryOcodeWrapper = new QueryWrapper<>();
                            queryOcodeWrapper.eq("ocode",i8Ocode);
                            fgOrgrelatitemMapper.delete(queryOcodeWrapper);
                        }
                    }

                    orgInfo.ocode = easCode;//金蝶编码会变

                    orgInfo.ifcorp = hrOrgDept.getOrgtype();
                    orgInfo.orgtype = hrOrgDept.getOrgtype();
                    String pkfather = hrOrgDept.getPkfather();
                    orgInfo.isactive = hrOrgDept.getIsactive();

                    orgInfo.isadminorgunit = hrOrgDept.getIsadminorgunit();
                    orgInfo.issealupadmin = hrOrgDept.getIssealupadmin();
                    orgInfo.iscompanyorgunit = hrOrgDept.getIscompanyorgunit();
                    orgInfo.iscostcenterorgunit = hrOrgDept.getIscostcenterorgunit();
                    orgInfo.issealupcompany = hrOrgDept.getIssealupcompany();
                    orgInfo.issealupcost = hrOrgDept.getIssealupcost();
                    orgInfo.isousealup = hrOrgDept.getIsousealup();

                    //查询上级编码
                    QueryWrapper<FgOrglist> queryParentWrapper = new QueryWrapper<>();
                    queryParentWrapper.eq("user_easid",pkfather);
                    List<FgOrglist> parentFoList = fgOrglistMapper.selectList(queryParentWrapper);
                    if(parentFoList==null||parentFoList.size()==0){
                        uipLog.info("orgsync", "同步组织","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+pkfather+"未同步");
                        continue;
                    }
                    FgOrglist parentFo = parentFoList.get(0);
                    orgInfo.parentocode = parentFo.getOcode();
                    CodeMsg codeMsg = SaveOrg(orgInfo);

                    if("S".equals(codeMsg.code)){
                        //更新编码
                        String user_br_id = hrOrgDept.getUserBrId();
                        user_br_id = StringUtils.isEmpty(user_br_id)?"":user_br_id;
                        UpdateWrapper updateWrapper = new UpdateWrapper();
                        updateWrapper.eq("ocode", orgInfo.ocode);
                        updateWrapper.set("user_easid",hrOrgDept.getPk());
                        updateWrapper.set("user_br_id",user_br_id);
                        updateWrapper.set("user_isadminorgunit",hrOrgDept.getIsadminorgunit());
                        updateWrapper.set("user_iscompanyorgunit",hrOrgDept.getIscompanyorgunit());
                        updateWrapper.set("user_iscostorgunit",hrOrgDept.getIscostcenterorgunit());
                        fgOrglistMapper.update(null,updateWrapper);
                    }
                    uipLog.info("orgsync", "同步组织","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",同步返回:"+JSON.toJSONString(codeMsg));
                }
            }
        }catch (Exception ex){
            uipLog.error("orgsync", "同步组织","同步组织："+oname+"异常:"+ex.getMessage());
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
                    urlParameters.add(new BasicNameValuePair("orgattrgridData", "lg,")); //47 单元（）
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

                    if("1".equals(orgInfo.isadminorgunit)){
                        //行政组织
                        if("0".equals(orgInfo.issealupadmin)){
                            //未封存
                            AddTreeMsg addTreeMsg = AddTree(orgModel, newphId, "lg", RelatLgPhid);
                            uipLog.info("orgsync", "同步lg组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);
                            addTreeMsg = AddTree(orgModel, newphId, "18", Relat18Phid);
                            uipLog.info("orgsync", "同步18组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);
                            //addTreeMsg = AddTree(orgModel, newphId, "23", Relat23Phid);
                            //uipLog.info("orgsync", "同步23组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);

                            //勾选组织属性 人力
                            if("Y".equals(orgInfo.orgtype)){
                                QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                                queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","18");
                                List<FgOrgtoattr> fgOrgtoattrList= fgOrgtoattrMapper.selectList(queryWrapper);
                                if(fgOrgtoattrList==null||fgOrgtoattrList.size()==0){
                                    JSONArray phidMstJA = i8Request.GetPhids("phid","fg_orgtoattr","1");
                                    if(phidMstJA!=null){
                                        String phidMst = phidMstJA.getString(0);
                                        FgOrgtoattr fgOrgtoattr = FgOrgtoattr.builder()
                                                .phid(phidMst).ocode(orgInfo.ocode).orgtype("ORG").orgId(newphId).attrcode("18").
                                                creator("0").editor("0").ngInsertDt(new Date()).ngUpdateDt(new Date()).ngRecordVer("1")
                                                .build();
                                        fgOrgtoattrMapper.insert(fgOrgtoattr);
                                    }

                                }
                            }
                        }else{
                            UpdateWrapper updateFgOrglistWrapper = new UpdateWrapper();
                            updateFgOrglistWrapper.eq("ocode", orgInfo.ocode);
                            updateFgOrglistWrapper.set("isActive",orgInfo.isactive);
                            fgOrglistMapper.update(null,updateFgOrglistWrapper);

                            //去除组织属性  人力
                            if("Y".equals(orgInfo.orgtype)){
                                QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                                queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","18");
                                int i = fgOrgtoattrMapper.delete(queryWrapper);
                            }
                        }
                    }
                    if("1".equals(orgInfo.iscompanyorgunit)){
                        //财务组织
                        if("0".equals(orgInfo.issealupcompany)){
                            //未封存
                            //勾选组织属性 财务
                            if("Y".equals(orgInfo.orgtype)){
                                QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                                queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","14");
                                List<FgOrgtoattr> fgOrgtoattrList= fgOrgtoattrMapper.selectList(queryWrapper);
                                if(fgOrgtoattrList==null||fgOrgtoattrList.size()==0){
                                    JSONArray phidMstJA = i8Request.GetPhids("phid","fg_orgtoattr","1");
                                    if(phidMstJA!=null){
                                        String phidMst = phidMstJA.getString(0);
                                        FgOrgtoattr fgOrgtoattr = FgOrgtoattr.builder()
                                                .phid(phidMst).ocode(orgInfo.ocode).orgtype("ORG").orgId(newphId).attrcode("14").
                                                creator("0").editor("0").ngInsertDt(new Date()).ngUpdateDt(new Date()).ngRecordVer("1")
                                                .build();
                                        fgOrgtoattrMapper.insert(fgOrgtoattr);
                                    }

                                }
                            }
                        }else{
                            UpdateWrapper updateFgOrglistWrapper = new UpdateWrapper();
                            updateFgOrglistWrapper.eq("ocode", orgInfo.ocode);
                            updateFgOrglistWrapper.set("isActive",orgInfo.isactive);
                            fgOrglistMapper.update(null,updateFgOrglistWrapper);

                            //去除组织属性  财务
                            if("Y".equals(orgInfo.orgtype)){
                                QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                                queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","14");
                                int i = fgOrgtoattrMapper.delete(queryWrapper);
                            }
                        }

                    }

                    if("1".equals(orgInfo.iscostcenterorgunit)){
                        //成本中心
                        if("0".equals(orgInfo.issealupcost)){
                            //未封存
                            //勾选组织属性 结算
                            if("Y".equals(orgInfo.orgtype)){
                                QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                                queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","45");
                                List<FgOrgtoattr> fgOrgtoattrList= fgOrgtoattrMapper.selectList(queryWrapper);
                                if(fgOrgtoattrList==null||fgOrgtoattrList.size()==0){
                                    JSONArray phidMstJA = i8Request.GetPhids("phid","fg_orgtoattr","1");
                                    if(phidMstJA!=null){
                                        String phidMst = phidMstJA.getString(0);
                                        FgOrgtoattr fgOrgtoattr = FgOrgtoattr.builder()
                                                .phid(phidMst).ocode(orgInfo.ocode).orgtype("ORG").orgId(newphId).attrcode("45").
                                                creator("0").editor("0").ngInsertDt(new Date()).ngUpdateDt(new Date()).ngRecordVer("1")
                                                .build();
                                        fgOrgtoattrMapper.insert(fgOrgtoattr);
                                    }

                                }
                            }
                        }else{
                            UpdateWrapper updateFgOrglistWrapper = new UpdateWrapper();
                            updateFgOrglistWrapper.eq("ocode", orgInfo.ocode);
                            updateFgOrglistWrapper.set("isActive",orgInfo.isactive);
                            fgOrglistMapper.update(null,updateFgOrglistWrapper);

                            //去除组织属性  结算
                            if("Y".equals(orgInfo.orgtype)){
                                QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                                queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","45");
                                int i = fgOrgtoattrMapper.delete(queryWrapper);
                            }
                        }

                    }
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
                if("1".equals(orgInfo.isadminorgunit)){
                    //行政组织
                    if("0".equals(orgInfo.issealupadmin)){
                        //未封存
                        AddTreeMsg addTreeMsg = AddTree(orgModel, orgPhid1, "lg", RelatLgPhid);
                        uipLog.info("orgsync", "同步lg组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);
                        addTreeMsg = AddTree(orgModel, orgPhid1, "18", Relat18Phid);
                        uipLog.info("orgsync", "同步18组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);
                        //20230717沟通不用同步项目管理树
                        //addTreeMsg = AddTree(orgModel, orgPhid1, "23", Relat23Phid);
                        //uipLog.info("orgsync", "同步23组织关系树","编码:"+orgInfo.ocode+",名称:"+orgInfo.oname+",上级编码:"+orgInfo.parentocode+",归属组织:"+parentOrg+",i8返回:"+addTreeMsg.msg);

                        //勾选组织属性 人力
                        if("Y".equals(orgInfo.orgtype)){
                            QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                            queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","18");
                            List<FgOrgtoattr> fgOrgtoattrList= fgOrgtoattrMapper.selectList(queryWrapper);
                            if(fgOrgtoattrList==null||fgOrgtoattrList.size()==0){
                                JSONArray phidMstJA = i8Request.GetPhids("phid","fg_orgtoattr","1");
                                if(phidMstJA!=null){
                                    String phidMst = phidMstJA.getString(0);
                                    FgOrgtoattr fgOrgtoattr = FgOrgtoattr.builder()
                                            .phid(phidMst).ocode(orgInfo.ocode).orgtype("ORG").orgId(orgPhid1).attrcode("18").
                                            creator("0").editor("0").ngInsertDt(new Date()).ngUpdateDt(new Date()).ngRecordVer("1")
                                            .build();
                                    fgOrgtoattrMapper.insert(fgOrgtoattr);
                                }

                            }
                        }
                    }else{
                        //移除组织树上的节点
                        QueryWrapper<FgOrgrelatitem> queryOcodeWrapper = new QueryWrapper<>();
                        queryOcodeWrapper.eq("ocode",orgInfo.ocode);
                        fgOrgrelatitemMapper.delete(queryOcodeWrapper);
                        updateFgOrglistWrapper.set("isActive","0");

                        //去除组织属性  人力
                        if("Y".equals(orgInfo.orgtype)){
                            QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                            queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","18");
                            int i = fgOrgtoattrMapper.delete(queryWrapper);
                        }
                    }
                }

                if("1".equals(orgInfo.iscompanyorgunit)){
                    //财务组织
                    if("0".equals(orgInfo.issealupcompany)){
                        //未封存
                        //勾选组织属性 财务
                        if("Y".equals(orgInfo.orgtype)){
                            QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                            queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","14");
                            List<FgOrgtoattr> fgOrgtoattrList= fgOrgtoattrMapper.selectList(queryWrapper);
                            if(fgOrgtoattrList==null||fgOrgtoattrList.size()==0){
                                JSONArray phidMstJA = i8Request.GetPhids("phid","fg_orgtoattr","1");
                                if(phidMstJA!=null){
                                    String phidMst = phidMstJA.getString(0);
                                    FgOrgtoattr fgOrgtoattr = FgOrgtoattr.builder()
                                            .phid(phidMst).ocode(orgInfo.ocode).orgtype("ORG").orgId(orgPhid1).attrcode("14").
                                            creator("0").editor("0").ngInsertDt(new Date()).ngUpdateDt(new Date()).ngRecordVer("1")
                                            .build();
                                    fgOrgtoattrMapper.insert(fgOrgtoattr);
                                }

                            }
                        }
                    }else{

                        //去除组织属性  财务
                        if("Y".equals(orgInfo.orgtype)){
                            QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                            queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","14");
                            int i = fgOrgtoattrMapper.delete(queryWrapper);
                        }
                    }

                }

                if("1".equals(orgInfo.iscostcenterorgunit)){
                    //财务组织
                    if("0".equals(orgInfo.issealupcost)){
                        //未封存
                        //勾选组织属性 结算
                        if("Y".equals(orgInfo.orgtype)){
                            QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                            queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","45");
                            List<FgOrgtoattr> fgOrgtoattrList= fgOrgtoattrMapper.selectList(queryWrapper);
                            if(fgOrgtoattrList==null||fgOrgtoattrList.size()==0){
                                JSONArray phidMstJA = i8Request.GetPhids("phid","fg_orgtoattr","1");
                                if(phidMstJA!=null){
                                    String phidMst = phidMstJA.getString(0);
                                    FgOrgtoattr fgOrgtoattr = FgOrgtoattr.builder()
                                            .phid(phidMst).ocode(orgInfo.ocode).orgtype("ORG").orgId(orgPhid1).attrcode("45").
                                            creator("0").editor("0").ngInsertDt(new Date()).ngUpdateDt(new Date()).ngRecordVer("1")
                                            .build();
                                    fgOrgtoattrMapper.insert(fgOrgtoattr);
                                }

                            }
                        }
                    }else{

                        //去除组织属性  结算
                        if("Y".equals(orgInfo.orgtype)){
                            QueryWrapper<FgOrgtoattr> queryWrapper = new QueryWrapper<>();
                            queryWrapper.eq("ocode",orgInfo.ocode).eq("attrcode","45");
                            int i = fgOrgtoattrMapper.delete(queryWrapper);
                        }
                    }

                }

                updateFgOrglistWrapper.eq("ocode", orgInfo.ocode);
                updateFgOrglistWrapper.set("ng_update_dt",now);
                updateFgOrglistWrapper.set("oname",orgInfo.oname);
                //updateFgOrglistWrapper.set("system_orgType",systemOrgType);
                updateFgOrglistWrapper.set("parent_orgid",parentOrgid);
                fgOrglistMapper.update(null,updateFgOrglistWrapper);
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
                        nodedataDict.put("SystemOrgtype", "DEPT");//组织ORG,部门DEPT
                    } else {
                        nodedataDict.put("SystemOrgtype", "ORG");//组织ORG,部门DEPT
                    }
                    nodedataDictList.add(nodedataDict);
                    String orgrelatfromStr = "{\"form\":{\"key\":\"PhId\",\"modifiedRow\":{\"RelatId\":\"\",\"RelatName\":\"\",\"EbDt\":\"\",\"EeDt\":\"\",\"Descript\":\"\",\"AttrCode\":\"\",\"ShowModel\":\"Y\",\"PhId\":\"\",\"key\":\"\"}}}";
                    String nodedataStr = "[{\"row\":{\"PhId\":\"\",\"RelatId\":\"\",\"SystemOrgtype\":\"CU\",\"OCode\":\"\",\"ParentOrg\":\"\",\"RelaIndex\":\"\",\"index\":\"\",\"OrderType\":\"\",\"OrgId\":\"\",\"ParentOrgId\":\"\",\"NgRecordVer\":0,\"OName\":\"\",\"text\":\"\",\"IfCorp\":\"\",\"Selected\":\"\",\"DeptBelongOrg\":\"\",\"IsEnd\":\"\",\"OrgType\":\"\",\"BelongCuid\":\"\",\"parentId\":\"\",\"depth\":\"\",\"expanded\":false,\"expandable\":true,\"checked\":null,\"leaf\":true,\"cls\":\"\",\"iconCls\":\"no-icon\",\"icon\":\"\",\"root\":false,\"isLast\":true,\"isFirst\":false,\"allowDrop\":true,\"allowDrag\":true,\"loaded\":false,\"loading\":false,\"href\":\"\",\"hrefTarget\":\"\",\"qtip\":\"\",\"qtitle\":\"\",\"qshowDelay\":0,\"children\":null,\"key\":null}}]";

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