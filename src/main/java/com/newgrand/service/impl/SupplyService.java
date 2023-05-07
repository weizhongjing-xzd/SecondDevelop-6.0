package com.newgrand.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.CodeMsg;
import com.newgrand.model.Fg3Enterprise;
import com.newgrand.model.Fg3Supplyfile;
import com.newgrand.model.SupplyModel;
import com.newgrand.utils.DateUtil;
import com.newgrand.utils.i8util.EntityConverter;
import com.newgrand.utils.i8util.I8Request;
import com.newgrand.utils.i8util.StringHelper;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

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

    private static final String entpriseformData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"CompNo\":\"\",\"CompName\":\"\",\"PersonFlg\":0,\"SimpName\":\"\",\"SimpName2\":\"\",\"HelpCode\":\"\",\"OldName\":\"\",\"UnisocialCredit\":\"\",\"TaxNo\":\"\",\"CardType\":\"\",\"CardNo\":\"\",\"NationId\":1,\"ProvinceId\":\"\",\"CityId\":\"\",\"RegionId\":0,\"TradeTypeId\":\"\",\"ParentCompId\":\"\",\"NgShareSign_tmp\":\"1\",\"IcChangeDt\":\"\",\"Remarks\":\"\",\"GroupShareFlg_tmp\":\"0\",\"PhId\":\"\",\"AuditFlg\":\"\",\"AuditDt\":\"\",\"AuditPsnId\":\"\",\"EstablishDate\":\"\",\"TaxPayerType\":\"\",\"TaxPayerName\":\"\",\"TaxBankId\":\"\",\"TaxBankName\":\"\",\"TaxAccountNo\":\"\",\"TaxAddress\":\"\",\"TaxTelePhone\":\"\",\"RegMoney\":\"\",\"RegDt\":\"\",\"RegScope\":\"\",\"Person\":\"\",\"TradeGradeId\":\"\",\"EnterNatureId\":\"\",\"ScaleId\":\"\",\"Url\":\"\",\"Email\":\"\",\"IsTemp\":\"0\",\"IsInner\":\"0\",\"IsBlackList_tmp\":\"0\",\"key\":\"\"}}}";
    private static final String supplyfileformData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"FsaleFlg\":1,\"SupplyRankId\":\"0\",\"DeptId\":\"\",\"EmpId\":\"\",\"OrgId\":\"649221009000001\",\"Creator\":\"276221010000001\",\"NgInsertDt\":\"\",\"AuditFlg\":\"\",\"Accstop\":\"\",\"AccstopBDt\":\"\",\"AccstopEndDt\":\"\",\"GfiCboo\":\"\",\"BpIds\":\"\",\"BidFlag\":\"\",\"EntId\":\"\",\"SuppClassId\":\"1000\",\"AuditPsnId\":\"\",\"AuditDt\":\"\",\"PhIdScheme\":\"\",\"ImpInfo\":\"\",\"ResourceTable\":\"\",\"PhIdResource\":\"\",\"PhId\":\"\",\"NgRecordVer\":\"\",\"GroupShareFlg\":\"0\",\"NgShareSign\":\"1\",\"IsBlackList\":\"0\",\"ListFilterVal\":\"\",\"QueryField1Val\":\"\",\"QueryField2Val\":\"\",\"UIMultiConfigID\":\"\",\"key\":\"\"}}}";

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



    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;

    @Autowired
    private Fg3SupplyfileMapper fg3SupplyfileMapper;

    public void SyncData() {
        /*
        try {
            QueryWrapper<MdmSupply> mdmSupplyQueryWrapper = new QueryWrapper<>();
            mdmSupplyQueryWrapper.eq("is_sync","0");
            List<MdmSupply> mdmSupplyList = mdmSupplyMapper.selectList(mdmSupplyQueryWrapper);
            if(mdmSupplyList!=null&&mdmSupplyList.size()>0){
                int count = mdmSupplyList.size();
                for(int i=0;i<count;i++){
                    MdmSupply mdmSupply = mdmSupplyList.get(i);
                    String supplyData = mdmSupply.getSupplydata();
                    JSONObject supplyJO = JSONObject.parseObject(supplyData);
                    SupplyModel supplyModel = new SupplyModel();
                    String user_mdmgys_code = supplyJO.getString("supplier_code");
                    supplyModel.compno = user_mdmgys_code;
                    supplyModel.simpname = supplyJO.getString("abbreviation");
                    supplyModel.compname = supplyJO.getString("name");
                    String unisocialcredit = supplyJO.getString("tr_number");
                    String brn = supplyJO.getString("brn");//个人身份证号在这个字段上
                    unisocialcredit = StringUtils.isEmpty(unisocialcredit)?brn:unisocialcredit;
                    supplyModel.unisocialcredit = unisocialcredit;
                    supplyModel.person = supplyJO.getString("lr");
                    if(!StringUtils.isEmpty(unisocialcredit)){
                        QueryWrapper<Fg3Enterprise> queryIsExistWrapper = new QueryWrapper<>();
                        queryIsExistWrapper.eq("unisocialcredit",unisocialcredit);
                        List<Fg3Enterprise> fg3EnterpriseList = fg3EnterpriseMapper.selectList(queryIsExistWrapper);
                        if(fg3EnterpriseList!=null&&fg3EnterpriseList.size()>0){
                            Fg3Enterprise fg3Enterprise = fg3EnterpriseList.get(0);
                            supplyModel.compno =fg3Enterprise.getCompno();
                            //i8编码自动生成的
                        }
                        CodeMsg codeMsg = Save(supplyModel);
                        if("S".equals(codeMsg.code)){
                            //更新编码
                            UpdateWrapper updateEnterpriseWrapper = new UpdateWrapper();
                            updateEnterpriseWrapper.eq("unisocialcredit", unisocialcredit);
                            updateEnterpriseWrapper.set("user_mdmgys_code",user_mdmgys_code);
                            fg3EnterpriseMapper.update(null,updateEnterpriseWrapper);

                            UpdateWrapper updateWrapper = new UpdateWrapper();
                            updateWrapper.eq("phid", mdmSupply.getPhid());
                            updateWrapper.set("is_sync","1");
                            mdmSupplyMapper.update(null,updateWrapper);
                        }
                        uipLog.info("supplysync", "同步供应商","code:"+supplyModel.compno+",名称:"+supplyModel.compname+",同步返回:"+JSON.toJSONString(codeMsg));
                    }
                }
            }
        }catch (Exception ex){
            uipLog.error("supplysync", "同步供应商","同步异常:"+ex.getMessage());
        }

         */
    }


    public CodeMsg Save(SupplyModel supplyModel) {
        CodeMsg codeMsg = new CodeMsg();
        try
        {
            //检测是否启用单据编码规则设置  启用了不进行数据同步
            /*
            QueryWrapper<CPfcBillnoRuleM> queryCodeRuleWrapper = new QueryWrapper<>();
            queryCodeRuleWrapper.eq("c_btype","SUPPLY")
                    .eq("codemode","1")
                    .eq("user_mod_flg","1")
                    .eq("sysflg","1");
            Long codeRule = cPfcBillnoRuleMMapper.selectCount(queryCodeRuleWrapper);
            if(codeRule>0){
                codeMsg.code = "E";
                codeMsg.msg = "供应商启用了单据编码规则生成,接口不进行同步数据.";
                return codeMsg;
            }*/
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

                if (i8rvJson != null && i8rvJson.getString("Status").toLowerCase().equals("success")) {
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
