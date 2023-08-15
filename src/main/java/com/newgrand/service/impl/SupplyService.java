package com.newgrand.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
import com.newgrand.utils.DateUtil;
import com.newgrand.utils.i8util.*;
import com.newgrand.utils.security.Md5Utils;
import org.apache.http.Header;
import org.apache.http.HttpEntity;
import org.apache.http.NameValuePair;
import org.apache.http.client.entity.UrlEncodedFormEntity;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.*;

/**
 * @Author: zhanglixin
 * @Data: 2022/11/24 19:38
 * @Description: TODO
 */
@Service
public class SupplyService {

    @Autowired
    private CPfcBillnoRuleMMapper cPfcBillnoRuleMMapper;

    @Autowired
    private I8Request i8Request;
    @Autowired
    private UipLog uipLog;
    @Autowired
    private UIPCommonMapper uipCommonMapper;
    @Autowired
    private EntityConverter entityConverter;

    private static final String entpriseformData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"CompNo\":\"\",\"CompName\":\"\",\"PersonFlg\":0,\"SimpName\":\"\",\"SimpName2\":\"\",\"HelpCode\":\"\",\"OldName\":\"\",\"UnisocialCredit\":\"\",\"TaxNo\":\"\",\"CardType\":\"\",\"CardNo\":\"\",\"NationId\":1,\"ProvinceId\":\"\",\"CityId\":\"\",\"RegionId\":0,\"TradeTypeId\":\"\",\"ParentCompId\":\"\",\"NgShareSign_tmp\":\"1\",\"IcChangeDt\":\"\",\"Remarks\":\"\",\"GroupShareFlg_tmp\":\"0\",\"PhId\":\"\",\"AuditFlg\":\"\",\"AuditDt\":\"\",\"AuditPsnId\":\"\",\"EstablishDate\":\"\",\"TaxPayerType\":\"\",\"TaxPayerName\":\"\",\"TaxBankId\":\"\",\"TaxBankName\":\"\",\"TaxAccountNo\":\"\",\"TaxAddress\":\"\",\"TaxTelePhone\":\"\",\"RegMoney\":\"\",\"RegDt\":\"\",\"RegScope\":\"\",\"Person\":\"\",\"TradeGradeId\":\"\",\"EnterNatureId\":\"\",\"ScaleId\":\"\",\"Url\":\"\",\"Email\":\"\",\"IsTemp\":\"0\",\"IsInner\":\"0\",\"IsBlackList_tmp\":\"0\",\"GroupShareFlg\":\"1\",\"key\":\"\"}}}";
    private static final String supplyfileformData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"FsaleFlg\":1,\"SupplyRankId\":\"0\",\"DeptId\":\"\",\"EmpId\":\"\",\"OrgId\":\"649221009000001\",\"Creator\":\"276221010000001\",\"NgInsertDt\":\"\",\"AuditFlg\":\"\",\"Accstop\":\"\",\"AccstopBDt\":\"\",\"AccstopEndDt\":\"\",\"GfiCboo\":\"\",\"BpIds\":\"\",\"BidFlag\":\"\",\"EntId\":\"\",\"SuppClassId\":\"1000\",\"AuditPsnId\":\"\",\"AuditDt\":\"\",\"PhIdScheme\":\"\",\"ImpInfo\":\"\",\"ResourceTable\":\"\",\"PhIdResource\":\"\",\"PhId\":\"\",\"NgRecordVer\":\"\",\"GroupShareFlg\":\"1\",\"NgShareSign\":\"1\",\"IsBlackList\":\"0\",\"ListFilterVal\":\"\",\"QueryField1Val\":\"\",\"QueryField2Val\":\"\",\"UIMultiConfigID\":\"\",\"key\":\"\"}}}";

    private static final String addressgridData = "{\"table\":{\"key\":\"PhId\"}}";
    private static final String linkmangridData = "{\"table\":{\"key\":\"PhId\"}}";
    private static final String suppCategoryGridData ="{\"table\":{\"key\":\"PhId\",\"newRow\":[{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"1000\",\"CategoryNo\":\"1\",\"CategoryName\":\"无类型\",\"SelectedMain\":true,\"Selected\":true,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"12\",\"CategoryNo\":\"01000102\",\"CategoryName\":\"劳务分包商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"11\",\"CategoryNo\":\"01000101\",\"CategoryName\":\"专业分包商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"10\",\"CategoryNo\":\"010009\",\"CategoryName\":\"劳务负责人\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"9\",\"CategoryNo\":\"010008\",\"CategoryName\":\"服务供应商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"8\",\"CategoryNo\":\"019999\",\"CategoryName\":\"物流公司\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"7\",\"CategoryNo\":\"010007\",\"CategoryName\":\"设备供应商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"6\",\"CategoryNo\":\"010006\",\"CategoryName\":\"其他供应商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"5\",\"CategoryNo\":\"010005\",\"CategoryName\":\"材料供应商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"4\",\"CategoryNo\":\"010004\",\"CategoryName\":\"监理单位\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"3\",\"CategoryNo\":\"010003\",\"CategoryName\":\"设计院\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"2\",\"CategoryNo\":\"010002\",\"CategoryName\":\"运输单位\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"1\",\"CategoryNo\":\"010001\",\"CategoryName\":\"分包商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2022-11-24 19:43:58\",\"NgUpdateDt\":\"2022-11-24 19:43:58\",\"NgRecordVer\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}}]},\"isChanged\":true}";
    private static final String suppItemGridData ="{\"table\":{\"key\":\"PhId\"}}";
    private static final String cardInfoGridData ="{\"table\":{\"key\":\"PhId\"}}";
    private static final String qualificationGridData ="{\"table\":{\"key\":\"PhId\"}}";
    private static final String supplysettleinfoData ="{\"form\":{\"key\":\"PhId\",\"newRow\":{\"BillToId\":\"\",\"PayWayId\":\"\",\"FcId\":\"1\",\"BankId\":\"\",\"AccountNo\":\"\",\"DiscType\":\"\",\"DiscRate\":\"\",\"AccountName\":\"\",\"ProvinceId\":\"\",\"CityId\":\"\",\"RegionId\":\"\",\"CreditRankId\":\"\",\"CreditDays\":\"\",\"CreditNum\":\"\",\"PayDay\":\"\",\"PayAcctId\":\"\",\"PrepayAcctId\":\"\",\"PurAcctId\":\"\",\"InAcctId\":\"\",\"PhId\":\"\",\"key\":\"\"}}}";
    private static final String supplybusiinfoData ="{\"form\":{\"key\":\"PhId\",\"newRow\":{\"OrderCyc\":\"\",\"DelDay\":\"\",\"BackPeriod\":\"\",\"BackRate\":\"\",\"PhId\":\"\",\"GoodsToId\":\"\",\"ShipTypeId\":\"\",\"SupitemBarCodeStart\":\"\",\"SupitemBarCodeLength\":\"\",\"key\":\"\"}}}";

    private static final String unitaccountData = "{\"table\":{\"key\":\"PhId\"}}";
    private static final String parentcompData = "{\"table\":{\"key\":\"PhId\"}}";
    private static final String suppEvaluateGridData = "{\"table\":{\"key\":\"PhId\"}}";
    private static final String laborSubContractorGridData = "{\"table\":{\"key\":\"PhId\"}}";

    @Value("${oa.url}")
    private String oaUrl;

    @Value("${oa.registerCode}")
    private String oaSystemid;

    @Value("${oa.password}")
    private String oaPassword;

    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;

    @Autowired
    private Fg3SupplyfileMapper fg3SupplyfileMapper;

    @Autowired
    private SuppClassMapper suppClassMapper;

    @Autowired
    private Fg3SupplyfileCategoryMapper fg3SupplyfileCategoryMapper;

    @Autowired
    private EASTokenHelper easTokenHelper;

    @Value("${eas.url}")
    private String easUrl;

    @Autowired
    private PFormEasConfigMapper pFormEasConfigMapper;

    public void SyncData() {

        try {

            //检测是否启用单据编码规则设置  启用了不进行数据同步

            QueryWrapper<CPfcBillnoRuleM> queryCodeRuleWrapper = new QueryWrapper<>();
            queryCodeRuleWrapper.eq("c_btype","SUPPLY")
                    .eq("codemode","1")
                    .eq("user_mod_flg","1")
                    .eq("sysflg","1");
            Long codeRule = cPfcBillnoRuleMMapper.selectCount(queryCodeRuleWrapper);
            if(codeRule>0){
                throw new Exception("供应商启用了单据编码规则生成,接口不进行同步数据.");
            }
            JSONObject queryJO = new JSONObject();
            JSONObject operationinfo = new JSONObject();
            operationinfo.put("operator","1");
            queryJO.put("operationinfo",operationinfo);
            JSONObject mainTable = new JSONObject();
            queryJO.put("mainTable",mainTable);
            JSONObject pageInfo = new JSONObject();
            pageInfo.put("pageNo","1");
            pageInfo.put("pageSize","99999");
            queryJO.put("pageInfo",pageInfo);
            JSONObject header = new JSONObject();
            header.put("systemid",oaSystemid);
            SimpleDateFormat bartDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            Date nowTime = new Date();
            String currentDateTime = bartDateFormat.format(nowTime).replace("-", "").replace(":", "").replace(" ", "");
            String md5 = Md5Utils.stringMD5(oaSystemid+oaPassword+currentDateTime);
            header.put("currentDateTime",currentDateTime);
            header.put("Md5",md5);
            queryJO.put("header",header);

            List<NameValuePair> urlParameters = new ArrayList<>();
            urlParameters.add(new BasicNameValuePair("datajson", queryJO.toJSONString()));
            HttpEntity entity = new UrlEncodedFormEntity(urlParameters, "utf-8");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/x-www-form-urlencoded")
            };
            String supplyUrl = oaUrl+"/api/cube/restful/interface/getModeDataPageList/getSupplierArchivesList";
            String supplyMsg = HttpHelper.Post(supplyUrl,entity,headers);
            if(!StringUtils.isEmpty(supplyMsg)){
                JSONObject supplyJO = JSONObject.parseObject(supplyMsg);
                if(supplyJO.containsKey("result")){
                    String result = supplyJO.getString("result");
                    result = result.replace("\\","");
                    JSONArray resultJA = JSONArray.parseArray(result);
                    int totalSize = resultJA.size();
                    if(totalSize>0){
                        for(int i=0;i<totalSize;i++){
                            JSONObject resultJO = resultJA.getJSONObject(i);
                            JSONObject mainTableJO = resultJO.getJSONObject("mainTable");
                            SupplyModel supplyModel = new SupplyModel();
                            supplyModel.compno = mainTableJO.getString("gystybm");
                            supplyModel.compname = mainTableJO.getString("gysmc");
                            supplyModel.unisocialcredit = mainTableJO.getString("gystybm");
                            String qylx = mainTableJO.getString("qylx");
                            qylx = StringUtils.isEmpty(qylx)?"":qylx;
                            String gysfl = mainTableJO.getString("gysfl");
                            gysfl = StringUtils.isEmpty(gysfl)?"":gysfl;
                            String sf = mainTableJO.getString("sf");
                            sf = StringUtils.isEmpty(sf)?"":sf;
                            String xyzt = mainTableJO.getString("xyzt");
                            xyzt = StringUtils.isEmpty(xyzt)?"":xyzt;
                            String hzzt = mainTableJO.getString("hzzt");
                            hzzt = StringUtils.isEmpty(hzzt)?"":hzzt;
                            supplyModel.suppclass = gysfl;
                            CodeMsg codeMsg = Save(supplyModel);
                            if("S".equals(codeMsg.code)){
                                UpdateWrapper updateWrapper = new UpdateWrapper();
                                updateWrapper.eq("compno", supplyModel.compno);
                                updateWrapper.set("user_qylx",qylx);
                                updateWrapper.set("user_xyzt",xyzt);
                                updateWrapper.set("user_hzzt",hzzt);
                                updateWrapper.set("user_sf",sf);
                                fg3EnterpriseMapper.update(null,updateWrapper);
                            }
                            uipLog.info("supplysync", "同步供应商","compno:"+supplyModel.compno+",名称:"+supplyModel.compname+",同步返回:"+JSON.toJSONString(codeMsg));
                        }
                    }
                }
            }
        }catch (Exception ex){
            uipLog.error("supplysync", "同步供应商","同步异常:"+ex.getMessage());
        }

    }

    public I8ReturnModel syncEas(String phid) {
        try{
            uipLog.info("supply", "同步金蝶供应商","phid:"+phid);
            QueryWrapper<PFormEasConfig> pFormEasConfigQueryWrapper = new QueryWrapper<>();
            pFormEasConfigQueryWrapper.eq("u_uid", "supply");
            List<PFormEasConfig> pFormEasConfigList = pFormEasConfigMapper.selectList(pFormEasConfigQueryWrapper);
            if (pFormEasConfigList == null || pFormEasConfigList.size() == 0) {
                return I8ResultUtil.error("未查询到:supply,相关取数配置信息.");
            }
            PFormEasConfig pFormEasConfig = pFormEasConfigList.get(0);

            String mainQuery = pFormEasConfig.getUMainsql();
            String detailQuery = pFormEasConfig.getUDetailsql();
            String detailQuery2 = pFormEasConfig.getUDetailsql2();
            String easapi = pFormEasConfig.getUEasapi();
            String tabname = pFormEasConfig.getUTabname();


            List<Map<String, Object>> queryMainList = pFormEasConfigMapper.getQueryDataForSql(mainQuery+" and temp.phid='"+phid+"'");
            if (queryMainList == null || queryMainList.size() == 0) {
                return I8ResultUtil.error("主表未查询到数据.");
            }

            Map<String,Object> data = queryMainList.get(0);
            JSONObject pushJO = new JSONObject();
            pushJO.put("api","BasedataFacade-importSupplier");
            String ent_id = StringHelper.nullToEmpty(data.get("ent_id"));
            JSONObject dataJO = new JSONObject();
            dataJO.put("bostype", StringHelper.nullToEmpty(data.get("bostype")));
            dataJO.put("op", StringHelper.nullToEmpty(data.get("op")));

            JSONObject DataHeadJO = new JSONObject();
            DataHeadJO.put("creator", StringHelper.nullToEmpty(data.get("creator")));
            DataHeadJO.put("createTime", StringHelper.nullToEmpty(data.get("createTime")));
            DataHeadJO.put("CU", StringHelper.nullToEmpty(data.get("CU")));
            DataHeadJO.put("number", StringHelper.nullToEmpty(data.get("number")));
            DataHeadJO.put("name", StringHelper.nullToEmpty(data.get("name")));
            DataHeadJO.put("browseGroup", StringHelper.nullToEmpty(data.get("browseGroup")));
            DataHeadJO.put("usedStatus", StringHelper.nullToEmpty(data.get("usedStatus")));
            DataHeadJO.put("version", StringHelper.nullToEmpty(data.get("version")));
            DataHeadJO.put("isInternalCompany", StringHelper.nullToEmpty(data.get("isInternalCompany")));
            DataHeadJO.put("internalCompany", StringHelper.nullToEmpty(data.get("internalCompany")));
            DataHeadJO.put("taxPayerType", StringHelper.nullToEmpty(data.get("taxPayerType")));
            DataHeadJO.put("customerKind", StringHelper.nullToEmpty(data.get("customerKind")));
            DataHeadJO.put("invoiceType", StringHelper.nullToEmpty(data.get("invoiceType")));
            DataHeadJO.put("taxRegisterNo", StringHelper.nullToEmpty(data.get("taxRegisterNo")));

            JSONArray DataEntries = new JSONArray();
            JSONObject DataEntry = new JSONObject();
            DataEntry.put("supplierGroupStandard","supplierGroupStandard");
            DataEntry.put("supplierGroup",StringHelper.nullToEmpty(data.get("browseGroup")));
            DataEntry.put("supplierGroupFullName","");
            DataEntries.add(DataEntry);
            dataJO.put("DataEntries",DataEntries);
            dataJO.put("DataHead", DataHeadJO);
            JSONArray dataJA = new JSONArray();
            dataJA.add(dataJO);
            pushJO.put("data",dataJA);

            StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("supply", "同步金蝶供应商","phid:"+phid+"推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info("supply", "同步金蝶供应商","phid:"+phid+"返回:"+rtnMsg);
            JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
            if("0".equals(rtnJO.getString("errCode"))){
                JSONObject rtndataJO = JSONObject.parseObject(rtnJO.getString("data"));
                JSONObject resultJO = rtndataJO.getJSONObject("result");
                if("0".equals(resultJO.getString("code"))){
                    //金蝶id  金蝶编码
                    JSONObject dataJ = resultJO.getJSONObject("data");
                    String easCode = dataJ.getString("number");
                    String easId = dataJ.getString("id");
                    //更新同步标志
                    new Thread(() -> {
                        try {
                            Thread.sleep(5000);
                            Date nowTime = new Date();
                            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                            String pushTime = sdf.format(nowTime);

                            //更新同步标志
                            UpdateWrapper updateWrapper = new UpdateWrapper();
                            updateWrapper.eq("phid", phid);
                            updateWrapper.set("user_push_eas_flag","1");
                            updateWrapper.set("user_push_eas_time",pushTime);
                            fg3SupplyfileMapper.update(null,updateWrapper);
                            //更新金蝶编码
                            UpdateWrapper updateEntWrapper = new UpdateWrapper();
                            updateEntWrapper.eq("phid", ent_id);
                            updateEntWrapper.set("user_eas_supplycode",easCode);
                            updateEntWrapper.set("user_eas_supplyid",easId);
                            fg3EnterpriseMapper.update(null,updateEntWrapper);

                        } catch (Exception e) {
                            uipLog.info("pushdata","更新同步标记异常:",e.getMessage());
                        }
                    }).start();
                    return I8ResultUtil.success("推送成功.");
                }else{
                    return I8ResultUtil.error("推送返回失败:"+resultJO.getString("msg"));
                }
            }else{
                return I8ResultUtil.error("推送失败:"+rtnJO.getString("errMsg"));
            }
        }catch (Exception ex){
            return I8ResultUtil.error("接口异常:"+ex.getMessage());
        }
    }

    public CodeMsg Save(SupplyModel supplyModel) {
        CodeMsg codeMsg = new CodeMsg();
        try
        {
            String suppclassId = "0";
            QueryWrapper<SuppClass> suppClassQueryWrapper = new QueryWrapper<>();
            suppClassQueryWrapper.eq("sname",supplyModel.suppclass);
            List<SuppClass> suppClassList = suppClassMapper.selectList(suppClassQueryWrapper);
            if(suppClassList!=null&&suppClassList.size()>0){
                SuppClass suppClass = suppClassList.get(0);
                suppclassId = suppClass.getPhid();
            }
            QueryWrapper<Fg3Enterprise> queryIsExistWrapper = new QueryWrapper<>();
            queryIsExistWrapper.eq("compno",supplyModel.compno);
            List<Fg3Enterprise> fg3EnterpriseList = fg3EnterpriseMapper.selectList(queryIsExistWrapper);
            if(fg3EnterpriseList==null||fg3EnterpriseList.size()==0){
                //执行新增
                List<NameValuePair> urlParameters = new ArrayList<>();
                HashMap<String, Object> mapInfo = new HashMap<String, Object>();
                mapInfo.put("CompNo", supplyModel.compno);//
                mapInfo.put("CompName", supplyModel.compname);
                mapInfo.put("SimpName", supplyModel.simpname);
                mapInfo.put("UnisocialCredit", supplyModel.unisocialcredit);
                mapInfo.put("TaxPayerName", supplyModel.compname);
                mapInfo.put("Person", supplyModel.person);
                urlParameters.add(new BasicNameValuePair("entpriseformData", entityConverter.SetFieldForm(entpriseformData, mapInfo)));

                urlParameters.add(new BasicNameValuePair("supplyfileformData", supplyfileformData));

                urlParameters.add(new BasicNameValuePair("addressgridData", addressgridData));
                urlParameters.add(new BasicNameValuePair("linkmangridData", linkmangridData));
                urlParameters.add(new BasicNameValuePair("suppCategoryGridData", suppCategoryGridData));
                urlParameters.add(new BasicNameValuePair("suppItemGridData", suppItemGridData));
                urlParameters.add(new BasicNameValuePair("cardInfoGridData", cardInfoGridData));
                urlParameters.add(new BasicNameValuePair("qualificationGridData", qualificationGridData));
                urlParameters.add(new BasicNameValuePair("supplysettleinfoData", supplysettleinfoData));
                urlParameters.add(new BasicNameValuePair("supplybusiinfoData", supplybusiinfoData));
                urlParameters.add(new BasicNameValuePair("unitaccountData", unitaccountData));
                urlParameters.add(new BasicNameValuePair("parentcompData", parentcompData));
                urlParameters.add(new BasicNameValuePair("suppEvaluateGridData", suppEvaluateGridData));
                urlParameters.add(new BasicNameValuePair("laborSubContractorGridData", laborSubContractorGridData));
                urlParameters.add(new BasicNameValuePair("busguid", ""));
                urlParameters.add(new BasicNameValuePair("empGridData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("puic_changeid", ""));
                urlParameters.add(new BasicNameValuePair("puic_changeresult", ""));
                urlParameters.add(new BasicNameValuePair("puic_changesuggest", ""));
                urlParameters.add(new BasicNameValuePair("refType", ""));
                urlParameters.add(new BasicNameValuePair("refId", "0"));
                urlParameters.add(new BasicNameValuePair("ocrguid", ""));

                String i8rv = i8Request.PostFormSync("/DMC/Enterprise/SupplyFile/save", urlParameters);
                JSONObject i8rvJson = null;
                try{
                    i8rvJson = JSONObject.parseObject(i8rv);
                }catch (Exception ex){
                    codeMsg.code = "E";
                    codeMsg.msg = "保存信息失败:"+i8rv;
                    return codeMsg;
                }
                Date now = new Date();
                if (i8rvJson != null && i8rvJson.getString("Status").toLowerCase().equals("success")) {
                    //["518220916036008", "518190815000004", "329190425000002"]
                    // 供应商phid 往来单位phid  组织phid
                    JSONArray keyJA = i8rvJson.getJSONArray("KeyCodes");
                    if(!"0".equals(suppclassId)){
                        //处理供应商分类的问题
                        QueryWrapper<Fg3SupplyfileCategory> fg3SupplyfileCategoryQueryWrapper = new QueryWrapper<>();
                        fg3SupplyfileCategoryQueryWrapper.eq("ent_id",keyJA.getString(1));
                        List<Fg3SupplyfileCategory> fg3SupplyfileCategoryList = fg3SupplyfileCategoryMapper.selectList(fg3SupplyfileCategoryQueryWrapper);
                        if(fg3SupplyfileCategoryList==null||fg3SupplyfileCategoryList.size()==0){
                            //获取phid
                            JSONArray phidsJA = null;
                            phidsJA = i8Request.GetPhids("phid","fg3_supplyfile_category",1+"");
                            if(phidsJA!=null&&phidsJA.size()>0) {
                                String phid = phidsJA.getString(0);
                                Fg3SupplyfileCategory fg3SupplyfileCategory = Fg3SupplyfileCategory.builder()
                                        .phid(phid).entId(keyJA.getString(1)).orgId(keyJA.getString(2))
                                        .categoryId(suppclassId).creator("0").editor("0").ngInsertDt(now).ngUpdateDt(now).ngRecordVer("1").phidSupplyrank("0")
                                        .build();
                                fg3SupplyfileCategoryMapper.insert(fg3SupplyfileCategory);
                            }

                        }else{
                            Fg3SupplyfileCategory fg3SupplyfileCategory = fg3SupplyfileCategoryList.get(0);
                            UpdateWrapper updateWrapper = new UpdateWrapper();
                            updateWrapper.eq("phid", fg3SupplyfileCategory.getPhid());
                            updateWrapper.set("category_id",suppclassId);
                            fg3SupplyfileCategoryMapper.update(null,updateWrapper);
                        }
                    }


                    codeMsg.code = "S";
                    codeMsg.msg = "新增成功.";
                } else {
                    codeMsg.code = "E";
                    codeMsg.msg = "同步失败:"+i8rvJson.getString("Msg");
                }
            }else{
                //执行更新
                Date now = new Date();
                SimpleDateFormat bartDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                String nowTime = bartDateFormat.format(now);
                UpdateWrapper updateEnterpriseWrapper = new UpdateWrapper();
                updateEnterpriseWrapper.eq("compno", supplyModel.compno);
                updateEnterpriseWrapper.set("compname",supplyModel.compname);
                updateEnterpriseWrapper.set("ng_update_dt",nowTime);
                fg3EnterpriseMapper.update(null,updateEnterpriseWrapper);

                Fg3Enterprise fg3Enterprise = fg3EnterpriseList.get(0);

                QueryWrapper<Fg3Supplyfile> fg3SupplyfileQueryWrapper = new QueryWrapper<>();
                fg3SupplyfileQueryWrapper.eq("ent_id",fg3Enterprise.getPhid());
                List<Fg3Supplyfile> fg3SupplyfileList = fg3SupplyfileMapper.selectList(fg3SupplyfileQueryWrapper);
                if(fg3SupplyfileList!=null&&fg3SupplyfileList.size()>0){
                    //更新
                    /*
                    Fg3Supplyfile fg3Supplyfile = fg3SupplyfileList.get(0);
                    UpdateWrapper<Fg3Supplyfile> fg3SupplyfileUpdateWrapper = new UpdateWrapper<>();
                    fg3SupplyfileUpdateWrapper.set("accstop","")
                            .eq("phid",fg3Supplyfile.getPhid());
                    fg3SupplyfileMapper.update(null,fg3SupplyfileUpdateWrapper);
                     */
                }else{
                    //引入
                    List<NameValuePair> urlParameters = new ArrayList<>();
                    urlParameters.add(new BasicNameValuePair("entid", fg3Enterprise.getPhid()));
                    urlParameters.add(new BasicNameValuePair("orgid", "0"));
                    urlParameters.add(new BasicNameValuePair("propertyno", fg3Enterprise.getFromtype()));
                    urlParameters.add(new BasicNameValuePair("types", "1000"));
                    String i8rv = i8Request.PostFormSync("/DMC/Enterprise/SupplyFile/SaveSupplyFileByImportEnt", urlParameters);
                }

                if(!"0".equals(suppclassId)){
                    //处理供应商分类的问题
                    QueryWrapper<Fg3SupplyfileCategory> fg3SupplyfileCategoryQueryWrapper = new QueryWrapper<>();
                    fg3SupplyfileCategoryQueryWrapper.eq("ent_id",fg3Enterprise.getPhid());
                    List<Fg3SupplyfileCategory> fg3SupplyfileCategoryList = fg3SupplyfileCategoryMapper.selectList(fg3SupplyfileCategoryQueryWrapper);
                    if(fg3SupplyfileCategoryList==null||fg3SupplyfileCategoryList.size()==0){
                        //获取phid
                        JSONArray phidsJA = null;
                        phidsJA = i8Request.GetPhids("phid","fg3_supplyfile_category",1+"");
                        if(phidsJA!=null&&phidsJA.size()>0) {
                            String phid = phidsJA.getString(0);
                            Fg3SupplyfileCategory fg3SupplyfileCategory = Fg3SupplyfileCategory.builder()
                                    .phid(phid).entId(fg3Enterprise.getPhid()).orgId(fg3Enterprise.getFromorgId())
                                    .categoryId(suppclassId).creator("0").editor("0").ngInsertDt(now).ngUpdateDt(now).ngRecordVer("1").phidSupplyrank("0")
                                    .build();
                            fg3SupplyfileCategoryMapper.insert(fg3SupplyfileCategory);
                        }

                    }else{
                        Fg3SupplyfileCategory fg3SupplyfileCategory = fg3SupplyfileCategoryList.get(0);
                        UpdateWrapper updateWrapper = new UpdateWrapper();
                        updateWrapper.eq("phid", fg3SupplyfileCategory.getPhid());
                        updateWrapper.set("category_id",suppclassId);
                        fg3SupplyfileCategoryMapper.update(null,updateWrapper);
                    }
                }


                codeMsg.code = "S";
                codeMsg.msg = "更新成功.";
            }

        }catch (Exception ex)
        {
            codeMsg.code = "E";
            codeMsg.msg = "出现异常:"+ex.getMessage();
        }
        return  codeMsg;
    }


}
