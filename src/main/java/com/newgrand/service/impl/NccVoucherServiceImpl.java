package com.newgrand.service.impl;

import cn.hutool.core.util.StrUtil;
import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson.serializer.SerializerFeature;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
import com.newgrand.service.NccVoucherService;
import com.newgrand.utils.i8util.EASTokenHelper;
import com.newgrand.utils.i8util.HttpHelper;
import com.newgrand.utils.i8util.I8ResultUtil;
import com.newgrand.utils.i8util.StringHelper;
import com.newgrand.utils.uuid.GetNewPhidUtils;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.Header;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import java.lang.reflect.Method;
import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.stream.Collectors;

/**
 * @Author: zhanglixin
 * @Data: 2022/9/17 11:09
 * @Description: TODO
 */
@Service
@Slf4j
public class NccVoucherServiceImpl implements NccVoucherService {

    @Autowired
    private GlCancelRdMapper glCancelRdMapper;

    @Autowired
    private GlTrnAllMapper glTrnAllMapper;

    @Autowired
    private GlExtendBillsMapper glExtendBillsMapper;

    @Autowired
    private PFormI8NccAsstypeRelMapper pFormI8NccAsstypeRelMapper;

    @Autowired
    private FgOrglistMapper fgOrglistMapper;

    @Autowired
    private HrEpmMainMapper hrEpmMainMapper;

    @Autowired
    private VoucherBusinessInfoMapper voucherBusinessInfoMapper;

    @Autowired
    private VoucherThirdDataInfoMapper voucherThirdDataInfoMapper;

    @Autowired
    private UipLog uipLog;

    @Value("${eas.url}")
    private String easUrl;

    @Autowired
    private EASTokenHelper easTokenHelper;

    @Autowired
    private UIPCommonMapper uipCommonMapper;

    @Override
    public String VoucherAdd(String voucherId, String type, String uyear, String date1, String baseCode, String org, String loginId) {
        try{
            //voucherId:001458,type:01,uyear:2022,date1:2022/08/31,baseCode:0003,org:F2000,loginId:007983
            uipLog.info("VoucherAdd","凭证","凭证新增接收到参数voucherId:"+voucherId+",type:"+type+",uyear:"+uyear+",date1:"+date1+",baseCode:"+baseCode+",org:"+org+",loginId:"+loginId);
            date1 = date1.replace('/','-');
            SimpleDateFormat bartDateFormat = new SimpleDateFormat("yyyy-MM-dd");

            String month = date1.substring(5, 7);//凭证月份
            String pz_uyear = date1.substring(0, 4);//凭证年度

            String voucherNum = voucherId;//凭证号,默认是当前接口传递进来的凭证号,冲红时需要用原凭证号来查询来源单据信息
            Date now = new Date();
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            Date chonghDate = sdf.parse(date1);
            Date rdDate = sdf.parse(sdf.format(now));
            //查询冲红凭证信息
            QueryWrapper<GlCancelRd> queryWrapper = new QueryWrapper<>();
            queryWrapper.lambda().eq(GlCancelRd::getChonghDate,chonghDate)
                    //.eq(GlCancelRd::getRd_date,rdDate)
                    .eq(GlCancelRd::getChonghPzh,voucherId)
                    .eq(GlCancelRd::getChonghPzlx,type)
                    .eq(GlCancelRd::getBillType,"WP");
            List<GlCancelRd> glCancelRds = glCancelRdMapper.selectList(queryWrapper);
            if(glCancelRds!=null){
                if(glCancelRds.size()>0){
                    voucherNum = glCancelRds.get(0).getOrigPzh();
                }
            }

            //查询NCC组织和核算账簿
            QueryWrapper<FgOrglist> fgOrglistQueryWrapper = new QueryWrapper<>();
            fgOrglistQueryWrapper.eq("ocode",org);
            List<FgOrglist> fgOrglistList = fgOrglistMapper.selectList(fgOrglistQueryWrapper);
            if(fgOrglistList==null||fgOrglistList.size()==0){
                return "N:组织:"+org+"未维护金蝶核算账簿.";
            }else{
                FgOrglist fgOrglist = fgOrglistList.get(0);
            }

            QueryWrapper<HrEpmMain> hrEpmMainQueryWrapper = new QueryWrapper<>();
            hrEpmMainQueryWrapper.eq("cno",loginId);
            List<HrEpmMain> hrEpmMainList = hrEpmMainMapper.selectList(hrEpmMainQueryWrapper);
            String creator = "";
            if(hrEpmMainList==null||hrEpmMainList.size()==0){
                return "N:制单人:"+loginId+"未维护金蝶编码.";
            }else{
                HrEpmMain hrEpmMain = hrEpmMainList.get(0);
                creator = hrEpmMain.getUserEasloginid();
            }


            List<List<String>> rows = new ArrayList<List<String>>();
            List<String> cols = new ArrayList<String>();
            cols.add("companyNumber");//公司编码
            cols.add("voucherNumber");//凭证号
            cols.add("periodYear");//会计期间年
            cols.add("periodNumber");//会计期间编码
            cols.add("bookedDate");//记账日期
            cols.add("bizDate");//业务日期
            cols.add("voucherType");//凭证类型
            cols.add("description");//参考信息
            cols.add("voucherAbstract");//摘要
            cols.add("creator");//制单人
            cols.add("entrySeq");//分录行号
            cols.add("accountNumber");//科目编码
            cols.add("currencyNumber");//币种
            cols.add("entryDC");//借贷方向  1借方，0贷方
            cols.add("originalAmount");//原币金额
            cols.add("debitAmount");//借方金额
            cols.add("creditAmount");//贷方金额
            cols.add("asstSeq");//辅助账行号

            cols.add("asstActType1");
            cols.add("asstActNumber1");
            cols.add("asstActName1");

            cols.add("asstActType2");
            cols.add("asstActNumber2");
            cols.add("asstActName2");

            cols.add("asstActType3");
            cols.add("asstActNumber3");
            cols.add("asstActName3");

            cols.add("asstActType4");
            cols.add("asstActNumber4");
            cols.add("asstActName4");

            cols.add("asstActType5");
            cols.add("asstActNumber5");
            cols.add("asstActName5");

            cols.add("itemFlag");//现金流量标记
            cols.add("oppAccountSeq");//对方科目分录号
            cols.add("oppAsstSeq");//对方辅助账号
            cols.add("primaryItem");//主表项目
            cols.add("type");//现金流量性质列
            cols.add("cashflowAmountOriginal");//现金流量原币金额
            cols.add("cashflowAmountLocal");//现金流量本位币金额
            rows.add(cols);

            //查询i8辅助类型与NCC辅助类型对照关系
            List<PFormI8NccAsstypeRel> pFormI8NccAsstypeRels = pFormI8NccAsstypeRelMapper.selectList(null);
            if(pFormI8NccAsstypeRels==null||pFormI8NccAsstypeRels.size()==0){
                return  "N:未维护i8辅助类型与金蝶辅助类型对照关系.";
            }
            //查询凭证主表信息
            QueryWrapper<GlTrnAll> queryVoucherWrapper = new QueryWrapper<>();
            queryVoucherWrapper.lambda().eq(GlTrnAll::getTrNum,voucherId)
                    .eq(GlTrnAll::getUyear,pz_uyear)
                    .eq(GlTrnAll::getOcode,org)
                    .eq(GlTrnAll::getTrType,type)
                    .eq(GlTrnAll::getAccper,month).orderByAsc(GlTrnAll::getId);
            List<GlTrnAll> glTrnAlls = glTrnAllMapper.selectList(queryVoucherWrapper);
            if(glTrnAlls!=null&&glTrnAlls.size()>0){
                GlTrnAll glTrnAll = glTrnAlls.get(0);
                String tr_bills = glTrnAll.getTrBills();
                int attachment = StringUtils.isEmpty(tr_bills)?0:Integer.parseInt(tr_bills);
                int entrySeq = 1;
                int hascCash = 0;
                int voucherLines = glTrnAlls.size();
                for(int i=0;i<voucherLines;i++){
                    GlTrnAll voucherLine = glTrnAlls.get(i);
                    String ac_code = voucherLine.getAcCode();
                    String accper = month.replaceFirst("^0*","");
                    String extend_mst_tname = "gl_trn" + month;
                    String extend_mst_id = voucherLine.getId();

                    String explanation = voucherLine.getTrNote();
                    String trDe = voucherLine.getTrDe();
                    trDe = StringUtils.isEmpty(trDe) ? "0" : trDe;
                    String trCr = voucherLine.getTrCr();
                    trCr = StringUtils.isEmpty(trCr) ? "0" : trCr;

                    String companyNumber = org;
                    String voucherNumber = voucherId;
                    String periodYear = uyear;
                    String periodNumber = month;
                    String bookedDate = date1;
                    String bizDate = date1;
                    String voucherType = type;
                    String description = voucherId+"_"+type+"_"+pz_uyear+"_"+month+"_"+org+"_"+"i8";
                    String voucherAbstract = explanation;


                    String fc_code = voucherLine.getFcCode();
                    String exch_rate = voucherLine.getExchRate();
                    String fc_money = voucherLine.getFcMoney();//外币金额  对应NCC的原币
                    fc_money = StringUtils.isEmpty(fc_money) ? "0" : fc_money;
                    exch_rate = StringUtils.isEmpty(exch_rate) ? "0" : exch_rate;
                    String entryDC = "";
                    String originalAmount = "0";
                    String debitAmount = "0";
                    String creditAmount = "0";
                    if (Math.abs(Double.parseDouble(trDe)) > 0)
                    {
                        //借方
                        //cashModel.jd = "J";
                        //cashModel.je = trDe;
                        //cashModel.explanation = explanation;
                        entryDC = "1";
                        originalAmount = trDe;
                        debitAmount = trDe;
                    }
                    else
                    {
                        //贷方
                        //cashModel.jd = "D";
                        //cashModel.je = trCr;
                        //cashModel.explanation = explanation;
                        entryDC = "0";
                        originalAmount = trCr;
                        creditAmount = trCr;
                    }
                    String asstSeq = "1";
                    List<String> row = new ArrayList<String>();
                    row.add(companyNumber);//公司编码
                    row.add(voucherNumber);//凭证号
                    row.add(periodYear);//会计期间年
                    row.add(periodNumber);//会计期间编码
                    row.add(bookedDate);//记账日期
                    row.add(bizDate);//业务日期
                    row.add(voucherType);//凭证类型
                    row.add(description);//参考信息
                    row.add(voucherAbstract);//摘要
                    row.add(creator);//制单人
                    row.add(entrySeq+"");//分录行号
                    row.add(ac_code);//科目编码
                    row.add("BB01");//币种
                    row.add(entryDC);//借贷方向  1借方，0贷方
                    row.add(originalAmount);//原币金额
                    row.add(debitAmount);//借方金额
                    row.add(creditAmount);//贷方金额

                    row.add(asstSeq);//辅助账行号

                    List<AsstAct> asstActList = new ArrayList<>();
                    //查询辅助项信息
                    QueryWrapper<GlExtendBills> queryExtendWrapper = new QueryWrapper<>();
                    queryExtendWrapper.lambda().eq(GlExtendBills::getOcode,org)
                            .eq(GlExtendBills::getUyear,pz_uyear)
                            .eq(GlExtendBills::getAccper,accper)
                            .eq(GlExtendBills::getAcCode,ac_code)
                            .eq(GlExtendBills::getExtendMstTname,extend_mst_tname)
                            .eq(GlExtendBills::getExtendMstId,extend_mst_id)
                            .eq(GlExtendBills::getTrType,type)
                            .eq(GlExtendBills::getTrNum,voucherId)
                            .eq(GlExtendBills::getTrDate,bartDateFormat.parse(date1));//日期问题
                    List<GlExtendBills> glExtendBills = glExtendBillsMapper.selectList(queryExtendWrapper);
                    if(glExtendBills!=null&&glExtendBills.size()>0){
                        //组装辅助项数据
                        int dtlCount = glExtendBills.size();
                        for(int j=0;j<dtlCount;j++){
                            GlExtendBills glExtendBill = glExtendBills.get(j);
                            if(!StringUtils.isEmpty(glExtendBill.getTrDept())){
                                //凭证表里面是部门编码 不是phid
                                String rtnMsg = AddNccAssVOListData(pFormI8NccAsstypeRels,asstActList,glExtendBill.getTrDept(),"tr_dept");
                                if(!StringUtils.isEmpty(rtnMsg)) return "N:"+rtnMsg;
                            }
                            if(!StringUtils.isEmpty(glExtendBill.getTrCustom())){
                                //凭证表里面是客户编码 不是phid
                                String rtnMsg = AddNccAssVOListData(pFormI8NccAsstypeRels,asstActList,glExtendBill.getTrCustom(),"tr_custom");
                                if(!StringUtils.isEmpty(rtnMsg)) return "N:"+rtnMsg;
                            }
                            if(!StringUtils.isEmpty(glExtendBill.getTrIndivi())){
                                String rtnMsg = AddNccAssVOListData(pFormI8NccAsstypeRels,asstActList,glExtendBill.getTrIndivi(),"tr_indivi");
                                if(!StringUtils.isEmpty(rtnMsg)) return "N:"+rtnMsg;
                            }
                            if(!StringUtils.isEmpty(glExtendBill.getTrVendor())){
                                String rtnMsg = AddNccAssVOListData(pFormI8NccAsstypeRels,asstActList,glExtendBill.getTrVendor(),"tr_vendor");
                                if(!StringUtils.isEmpty(rtnMsg)) return "N:"+rtnMsg;
                            }
                            for(int k=1;k<=50;k++){
                                String fieldName = "";
                                String i8type = "extend_value";
                                if(k==1) fieldName="extendValue";//数据库中没有extend_value1 只有extend_value
                                else {
                                    fieldName="extendValue"+k;
                                    i8type +=k;
                                }
                                String extendValue = getFieldValueByName(fieldName,glExtendBill).toString();
                                if(!StringUtils.isEmpty(extendValue)){
                                    String rtnMsg = AddNccAssVOListData(pFormI8NccAsstypeRels,asstActList,extendValue,i8type);
                                    if(!StringUtils.isEmpty(rtnMsg)) return "N:"+rtnMsg;
                                }
                            }
                        }

                        int asstCount = asstActList.size();
                        for (int k=0;k<5-asstCount;k++)
                        {
                            AsstAct asstAct = new AsstAct();
                            asstAct.setAsstActNumber("");
                            asstAct.setAsstActType("");
                            asstAct.setAsstActName("");
                            asstActList.add(asstAct);
                        }

                        row.add(asstActList.get(0).getAsstActType());
                        row.add(asstActList.get(0).getAsstActNumber());
                        row.add(asstActList.get(0).getAsstActName());

                        row.add(asstActList.get(1).getAsstActType());
                        row.add(asstActList.get(1).getAsstActNumber());
                        row.add(asstActList.get(1).getAsstActName());

                        row.add(asstActList.get(2).getAsstActType());
                        row.add(asstActList.get(2).getAsstActNumber());
                        row.add(asstActList.get(2).getAsstActName());

                        row.add(asstActList.get(3).getAsstActType());
                        row.add(asstActList.get(3).getAsstActNumber());
                        row.add(asstActList.get(3).getAsstActName());

                        row.add(asstActList.get(4).getAsstActType());
                        row.add(asstActList.get(4).getAsstActNumber());
                        row.add(asstActList.get(4).getAsstActName());
                    }
                    else{
                        //默认添加5个辅助类型
                        row.add("");
                        row.add("");
                        row.add("");

                        row.add("");
                        row.add("");
                        row.add("");

                        row.add("");
                        row.add("");
                        row.add("");

                        row.add("");
                        row.add("");
                        row.add("");

                        row.add("");
                        row.add("");
                        row.add("");
                    }

                    String itemFlag = "";
                    String oppAccountSeq = "";
                    String oppAsstSeq = "";
                    String primaryItem = "";
                    String cashtype = "";
                    String cashflowAmountOriginal = "";
                    String cashflowAmountLocal = "";
                    row.add(itemFlag);//现金流量标记
                    row.add(oppAccountSeq);//对方科目分录号
                    row.add(oppAsstSeq);//对方辅助账号
                    row.add(primaryItem);//主表项目
                    row.add(cashtype);//现金流量性质列
                    row.add(cashflowAmountOriginal);//现金流量原币金额
                    row.add(cashflowAmountLocal);//现金流量本位币金额
                    rows.add(row);
                    entrySeq++;
                }

                JSONObject pushJO = new JSONObject();
                pushJO.put("api","WSVoucher-nImportVoucher");

                JSONArray dataJA = new JSONArray();
                dataJA.add(JSON.parseArray(JSON.toJSONString(rows, SerializerFeature.DisableCircularReferenceDetect), Object.class));
                JSONObject dataJO = new JSONObject();
                dataJO.put("isCompress", "false");
                dataJO.put("isImpCashflow", "true");
                dataJO.put("isSubmit", "true");
                dataJA.add(dataJO);
                pushJO.put("data",dataJA);

                StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
                entity.setContentType("application/json");
                Header[] headers = new Header[]{
                        new BasicHeader("Content-Type","application/json")
                };
                String token = easTokenHelper.GetToken().replaceAll("\\n","");
                //推送NCC凭证接口
                uipLog.info("VoucherAdd","凭证","凭证推送:"+pushJO.toJSONString());
                String url = easUrl+"/easportal/openapi/api?token="+token;
                String rtnMsg = HttpHelper.Post(url,entity,headers);
                uipLog.info("VoucherAdd","凭证","凭证返回:"+rtnMsg);
                JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
                if("0".equals(rtnJO.getString("errCode"))){
                    JSONObject rtndataJO = JSONObject.parseObject(rtnJO.getString("data"));
                    JSONObject resultJO = rtndataJO.getJSONObject("result");
                    String errs = resultJO.getString("errs");
                    String sucs = resultJO.getString("sucs");
                    JSONObject sucsJO = JSONObject.parseObject(sucs);
                    JSONObject errsJO = JSONObject.parseObject(errs);
                    if(!sucsJO.isEmpty()){
                        //推送成功
                        //回写NC凭证号
                        QueryWrapper<VoucherBusinessInfo> queryVoucherBusinessInfoWrapper = new QueryWrapper<>();
                        queryVoucherBusinessInfoWrapper.lambda().eq(VoucherBusinessInfo::getOcode,org)
                                .eq(VoucherBusinessInfo::getDealnum,voucherNum)
                                .eq(VoucherBusinessInfo::getVoucherdate,date1)
                                .eq(VoucherBusinessInfo::getTrtype,type);
                        List<VoucherBusinessInfo> voucherBusinessInfoList = voucherBusinessInfoMapper.selectList(queryVoucherBusinessInfoWrapper);
                        if(voucherBusinessInfoList!=null&&voucherBusinessInfoList.size()>0){
                            int vCount = voucherBusinessInfoList.size();
                            String user_nccPzCode = sucsJO.getJSONObject("2").getString("number");//nccDataJO.getString("num");
                            String easId = sucsJO.getJSONObject("2").getString("id");
                            for(int i=0;i<vCount;i++){
                                VoucherBusinessInfo voucherBusinessInfo = voucherBusinessInfoList.get(i);
                                String tabName = voucherBusinessInfo.getFilltable();
                                String billPhid = voucherBusinessInfo.getBizpk();
                                String user_eas_pzcode = "user_eas_pzcode";//字段名
                                if(tabName.contains("p_form")){
                                    //自定义表单的自定义字段u_开头 系统表单 user_
                                    user_eas_pzcode = "u_eas_pzcode";
                                }
                                uipLog.info("VoucherAdd","凭证","凭证返回1:"+tabName+";"+billPhid);
                                List<Map<String,Object>> nccMap = uipCommonMapper.dynamicSql("select phid as \"phid\", "+user_eas_pzcode+" as \"user_eas_pzcode\" from "+tabName+" where phid='"+billPhid+"'");
                                String userNccVoucherid = "";//查询语句多加个phid字段 否则user_ncc_pzcode字段为空值 nccMap也为空
                                String nccvoucherid = StringHelper.nullToEmpty(nccMap.get(0).get("user_eas_pzcode"));
                                if(StringUtils.isEmpty(nccvoucherid))
                                {
                                    userNccVoucherid = user_nccPzCode;
                                }else{
                                    userNccVoucherid = nccvoucherid + ";" + user_nccPzCode;
                                }
                                uipCommonMapper.dynamicSql("update "+tabName+" set "+user_eas_pzcode+"='"+userNccVoucherid+"' where phid='"+billPhid+"'");
                                uipLog.info("VoucherAdd","凭证","凭证返回2222222222222");
                                //记录中间表数据
                                SimpleDateFormat nowsdf = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
                                String nginsertdt = nowsdf.format(new Date());
                                VoucherThirdDataInfo voucherThirdDataInfo = VoucherThirdDataInfo.builder()
                                        .phid(GetNewPhidUtils.getPhid())
                                        .tabname(tabName)
                                        .tabphid(billPhid)
                                        .i8voucherid(voucherNum)
                                        .i8voucherorg(org)
                                        .i8vouchertype(type)
                                        .i8voucherdate(date1).thirdno(user_nccPzCode).thirdid(easId).nginsertdt(nginsertdt)
                                        .build();
                                voucherThirdDataInfoMapper.insert(voucherThirdDataInfo);
                            }
                        }
                        return "Y:推送成功.";
                    }else{
                        String errMsg = errsJO.getJSONObject("2").getString("msg");
                        return "N:失败"+errMsg;
                    }
                }else{
                    String errorMsg = rtnJO.getString("errMsg");
                    return "N:返回"+errorMsg;
                }
            }else{
                return "N:未查询到凭证信息.";
            }
        }catch (Exception ex){
            return "N:异常"+ex.getMessage()+ex.getStackTrace();
        }
    }

    @Override
    public String VoucherDel(String voucherId, String type, String uyear, String date1, String baseCode, String org, String loginId) {
        uipLog.info("VoucherDel","凭证","凭证删除接收到参数voucherId:"+voucherId+",type:"+type+",uyear:"+uyear+",date1:"+date1+",baseCode:"+baseCode+",org:"+org+",loginId:"+loginId);
        date1 = date1.replace('/','-');
        try{
            String month = date1.substring(5, 7);//凭证月份
            String pz_uyear = date1.substring(0, 4);//凭证年度

            QueryWrapper<VoucherThirdDataInfo> queryThirdDataWrapper = new QueryWrapper<>();
            queryThirdDataWrapper.lambda().eq(VoucherThirdDataInfo::getI8voucherid,voucherId)
                    .eq(VoucherThirdDataInfo::getI8voucherorg,org)
                    .eq(VoucherThirdDataInfo::getI8vouchertype,type)
                    .eq(VoucherThirdDataInfo::getI8voucherdate,date1)
                    .orderByDesc(VoucherThirdDataInfo::getNginsertdt);
            List<VoucherThirdDataInfo> thirdDataInfoList = voucherThirdDataInfoMapper.selectList(queryThirdDataWrapper);
            if(thirdDataInfoList!=null&&thirdDataInfoList.size()>0){
                VoucherThirdDataInfo thirdDataInfo = thirdDataInfoList.get(0);
                String billPhid = thirdDataInfo.getTabphid();
                String tabName = thirdDataInfo.getTabname();
                String thirdno = thirdDataInfo.getThirdno();
                String thirdid = thirdDataInfo.getThirdid();

                JSONObject pushJO = new JSONObject();
                pushJO.put("api","VoucherFacade-deleteVoucher");
                pushJO.put("data","[\""+thirdid+"\"]");
                StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
                entity.setContentType("application/json");
                Header[] headers = new Header[]{
                        new BasicHeader("Content-Type","application/json")
                };
                String token = easTokenHelper.GetToken().replaceAll("\\n","");
                uipLog.info("VoucherDel","凭证删除","凭证推送:"+pushJO.toJSONString());
                String url = easUrl+"/easportal/openapi/api?token="+token;
                String rtnMsg = HttpHelper.Post(url,entity,headers);
                uipLog.info("VoucherDel","凭证删除","凭证返回:"+rtnMsg);
                JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
                if("0".equals(rtnJO.getString("errCode"))){
                    JSONObject rtndataJO = JSONObject.parseObject(rtnJO.getString("data"));
                    JSONObject resultJO = rtndataJO.getJSONObject("result");
                    if("0".equals(resultJO.getString("code"))){

                        String user_eas_pzcode = "user_eas_pzcode";//字段名
                        if(tabName.contains("p_form")){
                            //自定义表单的自定义字段u_开头 系统表单 user_
                            user_eas_pzcode = "u_eas_pzcode";
                        }
                        List<Map<String,Object>> nccMap = uipCommonMapper.dynamicSql("select phid as \"phid\", "+user_eas_pzcode+" as \"user_eas_pzcode\" from "+tabName+" where phid='"+billPhid+"'");
                        String userNccVoucherid = "";//查询语句多加个phid字段 否则user_ncc_pzcode字段为空值 nccMap也为空
                        String nccvoucherid = StringHelper.nullToEmpty(nccMap.get(0).get("user_eas_pzcode"));
                        //会存在一张单据生成多张凭证的情况
                        String result = StrUtil.unWrap(nccvoucherid.replaceFirst(thirdno,""),";",";").replaceAll(";;",";");
                        uipCommonMapper.dynamicSql("update "+tabName+" set "+user_eas_pzcode+"='"+result+"' where phid='"+billPhid+"'");

                        //清空中间表数据
                        QueryWrapper<VoucherThirdDataInfo> deleteThirdDataWrapper = new QueryWrapper<>();
                        deleteThirdDataWrapper.lambda().eq(VoucherThirdDataInfo::getI8voucherid,voucherId)
                                .eq(VoucherThirdDataInfo::getI8voucherorg,org)
                                .eq(VoucherThirdDataInfo::getI8vouchertype,type)
                                .eq(VoucherThirdDataInfo::getI8voucherdate,date1);
                        voucherThirdDataInfoMapper.delete(deleteThirdDataWrapper);

                        return "Y:删除成功.";

                    }else{
                        return "N:删除失败"+resultJO.getString("msg");
                    }
                }else{
                    return "N:删除失败"+rtnJO.getString("errMsg");
                }
            }else{
                return "Y:未查询到推送金蝶凭证信息.";
            }

        }catch (Exception ex){
            return "N:删除异常:"+ex.getMessage();
        }



    }

    /**
     *  组装NCC的凭证辅助项数据
     * @param pFormI8NccAsstypeRels
     * @param i8code  i8凭证表里面的的辅助项编码
     * @param i8type  i8的辅助类型对应列值  gl_extend_area表的extend_code的值
     * @return
     */
    private String AddNccAssVOListData(List<PFormI8NccAsstypeRel> pFormI8NccAsstypeRels,List<AsstAct> asstActList,String i8code,String i8type)
    {
        List<PFormI8NccAsstypeRel> resultList = pFormI8NccAsstypeRels.stream().filter(item -> Objects.equals(item.getExtendCode(),i8type)).collect(Collectors.toList());
        if(resultList==null||resultList.size()==0){
            return "辅助类型:"+i8type+",未维护EAS对照关系.";
        }
        PFormI8NccAsstypeRel pFormI8NccAsstypeRel =resultList.get(0);
        String querySql = pFormI8NccAsstypeRel.getQuerysql();//查出 转换NCC辅助项编码取数sql
        if(StringUtils.isEmpty(querySql)) return i8type+"未维护查询语句.";
        List<I8CodeToNcCode> nccMapList = pFormI8NccAsstypeRelMapper.dynamicSql(querySql,i8code);
        if(nccMapList==null||nccMapList.size()==0){
            return i8type+"未查询到EAS对照关系.";
        }else{
            I8CodeToNcCode i8CodeToNcCode = nccMapList.get(0);
            String nccTypeCode = StringHelper.nullToEmpty(i8CodeToNcCode.getNccTypeCode());
            if(StringUtils.isEmpty(nccTypeCode)){
                return i8type+"类型的nccTypeCode取值为空.";
            }
            AsstAct asstAct = new AsstAct();
            asstAct.setAsstActNumber(nccTypeCode);
            asstAct.setAsstActType(pFormI8NccAsstypeRel.getNccAreaCode());
            asstAct.setAsstActName(StringHelper.nullToEmpty(i8CodeToNcCode.getTypeValue()));
            asstActList.add(asstAct);
        }
        return "";
    }

    /**
     * @desc 根据属性名获取属性值
     * @param fieldName
     * @param o
     * @return
     */
    private Object getFieldValueByName(String fieldName, Object o) {
        try {
            String firstLetter = fieldName.substring(0, 1).toUpperCase();
            String getter = "get" + firstLetter + fieldName.substring(1);
            Method method = o.getClass().getMethod(getter, new Class[] {});
            Object value = method.invoke(o, new Object[] {});
            value = value==null?"":value;
            return value;
        } catch (Exception e) {
            uipLog.info("Voucher","凭证","获取属性值失败！" + e);
        }
        return null;
    }
}
