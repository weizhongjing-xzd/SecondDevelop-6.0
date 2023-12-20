package com.newgrand.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.i8util.*;
import org.apache.http.Header;
import org.apache.http.NameValuePair;
import org.apache.http.entity.StringEntity;
import org.apache.http.message.BasicHeader;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.nio.charset.Charset;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/9 17:19
 * @Description: TODO
 */
@Service
public class PaybillService {
    @Autowired
    private I8Request i8Request;

    @Autowired
    private EntityConverter entityConverter;
    @Autowired
    private EASTokenHelper easTokenHelper;

    @Autowired
    private Pcm3CntProjbalMapper pcm3CntProjbalMapper;

    @Value("${eas.url}")
    private String easUrl;

    @Autowired
    private HrEpmMainMapper hrEpmMainMapper;
    @Autowired
    private UipLog uipLog;

    @Autowired
    private FgOrglistMapper fgOrglistMapper;


    @Autowired
    private Fc3InnerAccMapper fc3InnerAccMapper;

    @Autowired
    private Fc3OuterAccMapper fc3OuterAccMapper;

    @Autowired
    private Fg3UserMapper fg3UserMapper;

    @Autowired
    private Fc3PayBillMapper fc3PayBillMapper;

    @Autowired
    private FgBankMapper fgBankMapper;

    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;

    @Autowired
    private EccLoanMapper eccLoanMapper;

    @Autowired
    private EccReimbursementMapper eccReimbursementMapper;

    @Autowired
    private CgPayMMapper cgPayMMapper;


    private static final String mstformData ="{\"form\":{\"key\":\"PhId\",\"newRow\":{\"BillCode\":\"202308270001\",\"BillName\":\"测试\",\"PhidApplyPsn\":\"315230712000162\",\"PhidApplyDept\":\"315230711005242\",\"ApplyDate\":\"2023-08-27\",\"PhidTask\":\"\",\"BillDate\":\"2023-08-27\",\"SendAllow\":1,\"SupplyBack\":\"\",\"RecConsign\":\"\",\"PayBehalf\":\"\",\"user_f_billno\":\"\",\"RecPsnType\":2,\"PhidRecEntGYS\":\"315230628006556\",\"PhidRecEntSKF\":\"\",\"RecAccName\":\"山东润安建筑工程有限公司\",\"RecBankAccNo\":\"\",\"PhidRecBank\":\"0\",\"PsnFlag\":1,\"RecNameTmp\":\"山东润安建筑工程有限公司\",\"SupNameTmp\":\"禹城通达金属制品有限公司\",\"PhidRecEnt\":\"315230628006556\",\"PhidApplyOrg\":\"315230711004259\",\"PhidBusOrg\":\"315230711004259\",\"PhidProj\":\"\",\"PhidInnerAccPay\":\"315230827000003\",\"PhidOuterAccPay\":\"315230810003501\",\"PhidRecBankAcc\":\"9999 9999 9999 9999 \",\"PhidRecBankName\":\"中国人民银行滦南县支行\",\"PhidPayway\":\"0\",\"ApplyAmtFc\":100000,\"AppproveAmtFc\":100000,\"PhidOpenOrg\":\"315230711006062\",\"PhidSettleOrg\":\"\",\"Purpose\":\"\",\"PhidFzxProj\":\"315230719000001\",\"PhidFcur\":\"1\",\"ExchRate\":1,\"ApplyAmt\":100000,\"AppproveAmt\":100000,\"WriteoffMoney\":\"\",\"FcWriteoffMoney\":\"\",\"PayStatus\":\"\",\"PayWay\":\"\",\"AmtSource\":\"\",\"PhidBorrow\":\"\",\"user_ncc_status\":\"\",\"user_ncc_update_time\":\"\",\"user_ncc_id\":\"\",\"user_manage_mode\":\"\",\"PhidProjMgrPsn\":\"\",\"PhidProjDutyPsn\":\"\",\"Remark\":\"\",\"PhIdSettleAccountOrg\":\"\",\"AccountOrgCode\":\"\",\"RecAccountOrgCode\":\"\",\"SettleAccountOrgCode\":\"\",\"PhIdAccountOrg\":\"315230711006062\",\"PhIdRecAccountOrg\":\"315230711006062\",\"PrintCount\":\"\",\"PrintDate\":\"\",\"PayDate\":\"\",\"TrNum\":\"\",\"TrType\":\"\",\"TrDate\":\"\",\"Finflag\":\"\",\"ExtendCode1\":\"\",\"ExtendCode2\":\"\",\"ExtendCode3\":\"\",\"ExtendName1\":\"\",\"ExtendName2\":\"\",\"ExtendName3\":\"\",\"ItemResource\":\"pcm3_cnt_projbal\",\"RedStatus\":\"0\",\"InputSource\":\"\",\"ResourceType\":\"\",\"ImpInfo\":\"\",\"PhidSchemeid\":\"999220307000003\",\"PhidSourcemids\":\"\",\"PhidSourcemid\":\"315230802000003\",\"Pointid\":\"\",\"AttFlag\":0,\"BillType\":1,\"IMPTaskId\":\"\",\"PhId\":\"\",\"NgInsertDt\":\"\",\"NgUpdateDt\":\"\",\"NgRecordVer\":\"\",\"CurOrgId\":\"\",\"Creator\":\"\",\"Editor\":\"\",\"PhidsSourcemid\":\"315230802000003\",\"Iscost\":\"\",\"PhidRecPay\":\"\",\"PrintFlag\":\"\",\"user_pay_type\":\"\",\"SettleTrNum\":\"\",\"RecTrNum\":\"\",\"RecFinflag\":\"\",\"SettleFinflag\":\"\",\"SupplyBackOn\":\"0\",\"RecConsignOn\":\"0\",\"PayBehalfOn\":\"0\",\"PhidInputPsn\":\"315220426002168\",\"InputDate\":\"2023-08-27\",\"PhidCheckPsn\":\"\",\"CheckFlag\":0,\"CheckDate\":\"\",\"PhidOrg\":\"315230711006062\",\"key\":\"\"}}}";

    private static final String paybilldetgridData = "[{\"row\":{\"PhId\":\"\",\"PhidMst\":\"\",\"SortId\":0,\"PhidBusType\":\"\",\"PlanAmt\":100000,\"PlanAmtFc\":100000,\"ApplyAmt\":100000,\"ApplyAmtFc\":100000,\"ApproveAmt\":100000,\"ApproveAmtFc\":100000,\"PhidFcur\":\"\",\"ExchRate\":1,\"PhidInnerAcc\":\"\",\"PhidInnerAccType\":\"3\",\"PhidCostType\":\"\",\"PhidCostType_EXName\":\"\",\"AcCode\":\"\",\"AcCode_EXName\":\"\",\"PhidInvoType\":\"\",\"ImpInfo\":\"\",\"RestAmt\":0,\"RestAmtFc\":0,\"ControlAmt\":0,\"ControlAmtFc\":0,\"PhidSourcemid\":\"315230802000003\",\"PhidSourceid\":\"315230802000003\",\"ItemResource\":\"pcm3_cnt_projbal\",\"ResourceType\":\"专业分包合同付款\",\"ResourceBillCode\":\"202308150001\",\"PhidBudgetType\":\"\",\"NgInsertDt\":null,\"NgUpdateDt\":null,\"NgRecordVer\":0,\"CurOrgId\":\"\",\"Creator\":\"\",\"Editor\":\"\",\"ExtendCode1\":\"\",\"ExtendCode2\":\"\",\"ExtendCode3\":\"\",\"ExtendName1\":\"\",\"ExtendName2\":\"\",\"ExtendName3\":\"\",\"IsAutobat\":0,\"AttFlag\":0,\"WfFlag\":0,\"DocFlag\":0,\"PhidCbs\":\"\",\"PhidCon\":\"315230719002001\",\"ConAmtFc\":80000000,\"ConAmt\":0,\"PayType\":1,\"RedStatus\":0,\"FcWriteoffMoney\":0,\"WriteoffMoney\":0,\"PhidProj\":\"\",\"PhidFbs\":\"\",\"CostAmount\":0,\"Iscost\":0,\"ApplyAmtFcD\":0,\"Remark\":\"\",\"AcCodeName\":\"\",\"PhidBudgetTypeName\":\"\",\"PhidInnerAccTypeName\":\"工程款\",\"PhidBusTypeName\":\"\",\"PhidSourceidDet\":\"\",\"PhidSourcemidDet\":\"\",\"ItemResourceDet\":\"\",\"PhidCostTypeName\":\"\",\"PhidInvoTypeName\":\"\",\"PhidCbsName\":\"\",\"ConNo\":\"RAGS-2023-ZYFB-0003\",\"ConName\":\"测试\",\"PhidPayway\":\"\",\"PhidPayway_EXName\":\"\",\"PhidBillType\":\"\",\"PhidBillTypeName\":\"\",\"BillNo\":\"\",\"PhidProjName\":\"\",\"PhidTask\":\"\",\"PhidFundType\":\"\",\"PhidAccFundType\":\"\",\"key\":null}}]";


    /**
     * 付款单引合同付款单
     * @param data
     * @return
     */
    public I8ReturnModel save(String data) {
        try {
            uipLog.info("paybill", "接收到的数据", data);

            JSONObject dataJO = JSONObject.parseObject(data);
            String bill_code = dataJO.getString("bill_code");

            String apply_psn = dataJO.getString("apply_psn");
            String apply_org = dataJO.getString("apply_org");
            QueryWrapper<HrEpmMain> queryEmpWrapper = new QueryWrapper<>();
            queryEmpWrapper.eq("cno",apply_psn);
            List<HrEpmMain> hrEpmMainList = hrEpmMainMapper.selectList(queryEmpWrapper);
            if(hrEpmMainList==null||hrEpmMainList.size()==0){
                return I8ResultUtil.error("申请人:"+apply_psn+"未查询到数据.");
            }
            HrEpmMain hrEpmMain = hrEpmMainList.get(0);

            QueryWrapper<FgOrglist> queryOrgWrapper = new QueryWrapper<>();
            queryOrgWrapper.eq("ocode",apply_org);
            List<FgOrglist> orglistList = fgOrglistMapper.selectList(queryOrgWrapper);
            if(orglistList==null||orglistList.size()==0){
                return I8ResultUtil.error("申请部门:"+apply_org+"未查询到数据.");
            }
            FgOrglist fgOrglist = orglistList.get(0);



            QueryWrapper<Fg3User> queryUserWrapper = new QueryWrapper<>();
            queryUserWrapper.eq("hrid",hrEpmMain.getPhid());
            List<Fg3User> fg3UserList = fg3UserMapper.selectList(queryUserWrapper);
            if(fg3UserList==null||fg3UserList.size()==0){
                return I8ResultUtil.error("申请人:"+apply_psn+"未建立操作员数据.");
            }
            Fg3User fg3User = fg3UserList.get(0);

            String skf = dataJO.getString("skf");


            List<NameValuePair> urlParameters = new ArrayList<>();
            HashMap<String, Object> mapInfo = new HashMap<String, Object>();
            String jbSrcBizType = dataJO.getString("jbSrcBizType");
            String PhidProj = "0";
            String user_lydjid = dataJO.getString("user_lydjid");
            String ResourceBillCode = "";
            String PhidCon = "";
            String PhidSchemeid = "0";
            if("HTFK".equals(jbSrcBizType)){ //合同付款
                PhidSchemeid = "999220307000003";
                mapInfo.put("ImpInfo", "{\"SSign\":\"CntProjBal4\",\"SName\":\"合同付款\",\"TSign\":\"PayBill\",\"SchemePhId\":"+PhidSchemeid+",\"SOrgPhId\":999220307000002,\"SPk\":\"PhId\",\"SPkValue\":\""+user_lydjid+"\",\"STable\":\"pcm3_cnt_projbal\"}");
                QueryWrapper<Fg3Enterprise> queryEntWrapper = new QueryWrapper<>();
                queryEntWrapper.eq("user_eas_supplycode",skf);
                List<Fg3Enterprise> fg3EnterpriseList = fg3EnterpriseMapper.selectList(queryEntWrapper);
                if(fg3EnterpriseList==null||fg3EnterpriseList.size()==0){
                    return I8ResultUtil.error("收款方:"+skf+"未查询到数据.");
                }
                Fg3Enterprise fg3Enterprise = fg3EnterpriseList.get(0);
                Pcm3CntProjbal pcm3CntProjbal = pcm3CntProjbalMapper.selectById(user_lydjid);
                if(pcm3CntProjbal==null){
                    return I8ResultUtil.error("来源单据:"+user_lydjid+"未查询到数据.");
                }
                PhidProj = pcm3CntProjbal.getPhidPc();

                ResourceBillCode = pcm3CntProjbal.getBillNo();
                PhidCon = pcm3CntProjbal.getPhidCnt();
                mapInfo.put("InputSource", "2");
                mapInfo.put("PhidRecEntGYS", fg3Enterprise.getPhid());
                mapInfo.put("PhidRecEnt",fg3Enterprise.getPhid());
            }
            else if("JKD".equals(jbSrcBizType))
            {
                PhidSchemeid = "489210524000002";
                EccLoan eccLoan = eccLoanMapper.selectById(user_lydjid);
                if(eccLoan==null){
                    return I8ResultUtil.error("来源单据:"+user_lydjid+"未查询到数据.");
                }
                PhidProj = eccLoan.getPhidProject();
                ResourceBillCode = eccLoan.getBillcode();
                String bxlx = eccLoan.getUserBxzl();
                if("315220613007009".equals(bxlx)){
                    //对公报销
                    QueryWrapper<Fg3Enterprise> queryEntWrapper = new QueryWrapper<>();
                    queryEntWrapper.eq("user_eas_supplycode",skf);
                    List<Fg3Enterprise> fg3EnterpriseList = fg3EnterpriseMapper.selectList(queryEntWrapper);
                    if(fg3EnterpriseList==null||fg3EnterpriseList.size()==0){
                        return I8ResultUtil.error("收款方:"+skf+"未查询到数据.");
                    }
                    Fg3Enterprise fg3Enterprise = fg3EnterpriseList.get(0);
                    mapInfo.put("InputSource", "2");
                    mapInfo.put("PhidRecEntGYS", fg3Enterprise.getPhid());
                    mapInfo.put("PhidRecEnt",fg3Enterprise.getPhid());
                }else{
                    mapInfo.put("InputSource", "1");
                    mapInfo.put("PhidRecEntGYS", "");
                    mapInfo.put("RecPsnType", "1");

                    QueryWrapper<HrEpmMain> queryEntWrapper = new QueryWrapper<>();
                    queryEntWrapper.eq("cno",skf);
                    List<HrEpmMain> hrEpmMainList1 = hrEpmMainMapper.selectList(queryEntWrapper);
                    if(hrEpmMainList1==null||hrEpmMainList1.size()==0){
                        return I8ResultUtil.error("收款方:"+skf+"未查询到数据.");
                    }
                    HrEpmMain hrEpmMain1 = hrEpmMainList1.get(0);
                    mapInfo.put("PhidRecEntSKF",hrEpmMain1.getPhid());
                    mapInfo.put("PhidRecEnt",hrEpmMain1.getPhid());
                }


            }
            else if("FYBXD".equals(jbSrcBizType))
            {
                PhidSchemeid = "555210416000030";

                EccReimbursement eccReimbursement = eccReimbursementMapper.selectById(user_lydjid);
                if(eccReimbursement==null){
                    return I8ResultUtil.error("来源单据:"+user_lydjid+"未查询到数据.");
                }
                PhidProj = eccReimbursement.getPhidProject();
                ResourceBillCode = eccReimbursement.getBillCode();
                String bxlx = eccReimbursement.getUserBxzl();
                if("315220613007009".equals(bxlx)){
                    //对公报销
                    QueryWrapper<Fg3Enterprise> queryEntWrapper = new QueryWrapper<>();
                    queryEntWrapper.eq("user_eas_supplycode",skf);
                    List<Fg3Enterprise> fg3EnterpriseList = fg3EnterpriseMapper.selectList(queryEntWrapper);
                    if(fg3EnterpriseList==null||fg3EnterpriseList.size()==0){
                        return I8ResultUtil.error("收款方:"+skf+"未查询到数据.");
                    }
                    Fg3Enterprise fg3Enterprise = fg3EnterpriseList.get(0);
                    mapInfo.put("InputSource", "2");
                    mapInfo.put("PhidRecEntGYS", fg3Enterprise.getPhid());
                    mapInfo.put("PhidRecEnt",fg3Enterprise.getPhid());
                }else{
                    mapInfo.put("InputSource", "1");
                    mapInfo.put("PhidRecEntGYS", "");
                    mapInfo.put("RecPsnType", "1");

                    QueryWrapper<HrEpmMain> queryEntWrapper = new QueryWrapper<>();
                    queryEntWrapper.eq("cno",skf);
                    List<HrEpmMain> hrEpmMainList1 = hrEpmMainMapper.selectList(queryEntWrapper);
                    if(hrEpmMainList1==null||hrEpmMainList1.size()==0){
                        return I8ResultUtil.error("收款方:"+skf+"未查询到数据.");
                    }
                    HrEpmMain hrEpmMain1 = hrEpmMainList1.get(0);
                    mapInfo.put("PhidRecEntSKF",hrEpmMain1.getPhid());
                    mapInfo.put("PhidRecEnt",hrEpmMain1.getPhid());
                }


            }
            else if("LXFK".equals(jbSrcBizType))
            {
                PhidSchemeid = "315230704004001";

                mapInfo.put("ImpInfo", "{\"SSign\":\"CgPayM\",\"SName\":\"采购付款申请主表\",\"TSign\":\"PayBill\",\"SchemePhId\":"+PhidSchemeid+",\"SOrgPhId\":315230704005512,\"SPk\":\"PhId\",\"SPkValue\":\""+user_lydjid+"\",\"STable\":\"cg_pay_m\"}");
                QueryWrapper<Fg3Enterprise> queryEntWrapper = new QueryWrapper<>();
                queryEntWrapper.eq("user_eas_supplycode",skf);
                List<Fg3Enterprise> fg3EnterpriseList = fg3EnterpriseMapper.selectList(queryEntWrapper);
                if(fg3EnterpriseList==null||fg3EnterpriseList.size()==0){
                    return I8ResultUtil.error("收款方:"+skf+"未查询到数据.");
                }
                Fg3Enterprise fg3Enterprise = fg3EnterpriseList.get(0);
                CgPayM cgPayM = cgPayMMapper.selectById(user_lydjid);
                if(cgPayM==null){
                    return I8ResultUtil.error("来源单据:"+user_lydjid+"未查询到数据.");
                }
                PhidProj = cgPayM.getPhidPc();

                ResourceBillCode = cgPayM.getBillNo();
                PhidCon = "0";
                mapInfo.put("InputSource", "2");
                mapInfo.put("PhidRecEntGYS", fg3Enterprise.getPhid());
                mapInfo.put("PhidRecEnt",fg3Enterprise.getPhid());
                mapInfo.put("RecPsnType", "2");
            }
            mapInfo.put("PhidSchemeid", PhidSchemeid);
            mapInfo.put("PhidSourcemid", user_lydjid);
            mapInfo.put("PhidsSourcemid", user_lydjid);

            mapInfo.put("PhidFzxProj", PhidProj);
            mapInfo.put("PhidProj", PhidProj);
            QueryWrapper<Fc3InnerAcc> queryInnerAccWrapper = new QueryWrapper<>();
            queryInnerAccWrapper.eq("phid_proj_main",PhidProj);
            List<Fc3InnerAcc> fc3InnerAccList = fc3InnerAccMapper.selectList(queryInnerAccWrapper);
            if(fc3InnerAccList==null||fc3InnerAccList.size()==0){
                return I8ResultUtil.error("单据项目未维护内部资金账户.");
            }
            Fc3InnerAcc fc3InnerAcc = fc3InnerAccList.get(0);

            String rec_bank = dataJO.getString("rec_bank");
            QueryWrapper<FgBank> queryBankWrapper = new QueryWrapper<>();
            queryBankWrapper.eq("bankno",rec_bank);
            List<FgBank> fgBankList = fgBankMapper.selectList(queryBankWrapper);
            if(fgBankList==null||fgBankList.size()==0){
                return I8ResultUtil.error("收款银行:"+rec_bank+",未查询到数据.");
            }
            FgBank fgBank = fgBankList.get(0);

            String outer_acc_pay = dataJO.getString("outer_acc_pay");
            QueryWrapper<Fc3OuterAcc> queryOuterAccWrapper = new QueryWrapper<>();
            queryOuterAccWrapper.eq("accountno",outer_acc_pay);
            List<Fc3OuterAcc> fc3OuterAccList = fc3OuterAccMapper.selectList(queryOuterAccWrapper);
            if(fc3OuterAccList==null||fc3OuterAccList.size()==0){
                return I8ResultUtil.error("付款银行账户:"+outer_acc_pay+"未维护组织银行账户.");
            }
            Fc3OuterAcc fc3OuterAcc = fc3OuterAccList.get(0);





            mapInfo.put("BillCode", bill_code);
            mapInfo.put("BillName", dataJO.getString("bill_name"));
            mapInfo.put("ApplyDate", dataJO.getString("apply_data"));
            mapInfo.put("BillDate", dataJO.getString("apply_data"));
            mapInfo.put("InputDate", dataJO.getString("apply_data"));

            mapInfo.put("PhidApplyPsn", hrEpmMain.getPhid());
            mapInfo.put("PhidApplyDept", hrEpmMain.getDept());


            mapInfo.put("RecAccName", dataJO.getString("rec_acc_name"));
            mapInfo.put("RecNameTmp", dataJO.getString("rec_acc_name"));
            mapInfo.put("SupNameTmp", dataJO.getString("rec_acc_name"));
            mapInfo.put("RecBankAccNo",dataJO.getString("rec_bank_accno"));
            mapInfo.put("PhidRecBank",fgBank.getPhid());


            mapInfo.put("PhidApplyOrg", fgOrglist.getPhid());
            mapInfo.put("PhidBusOrg", fgOrglist.getPhid());


            mapInfo.put("PhidInnerAccPay", fc3InnerAcc.getPhid());

            mapInfo.put("PhidOuterAccPay", fc3OuterAcc.getPhid());
            mapInfo.put("PhidRecBankAcc", fc3OuterAcc.getAccountno());
            mapInfo.put("PhidRecBankName", fc3OuterAcc.getAccName());

            mapInfo.put("PhidOpenOrg", fc3InnerAcc.getPhidOrg());

            mapInfo.put("PhIdAccountOrg", fc3InnerAcc.getPhidOrg());
            mapInfo.put("PhIdRecAccountOrg", fc3InnerAcc.getPhidOrg());

            mapInfo.put("ApplyAmtFc", dataJO.getString("appprove_amt"));
            mapInfo.put("AppproveAmtFc", dataJO.getString("appprove_amt"));
            mapInfo.put("ApplyAmt", dataJO.getString("appprove_amt"));
            mapInfo.put("AppproveAmt", dataJO.getString("appprove_amt"));



            mapInfo.put("PhidInputPsn", fg3User.getPhid());
            mapInfo.put("PhidOrg", fgOrglist.getPhid());




            ArrayList<HashMap<String, Object>> mapList = new ArrayList<>();
            JSONArray items = dataJO.getJSONArray("details");
            if(items==null||items.size()==0){
                throw new Exception("未传入明细数据.");
            }

            int count = items.size();
            for(int i=0;i<count;i++){
                JSONObject item = items.getJSONObject(i);
                HashMap<String, Object> mapEnt = new HashMap<String, Object>();
                mapEnt.put("PlanAmt",item.getString("approve_amtfc"));
                mapEnt.put("PlanAmtFc",item.getString("approve_amtfc"));
                mapEnt.put("ApplyAmt",item.getString("approve_amtfc"));
                mapEnt.put("ApplyAmtFc",item.getString("approve_amtfc"));
                mapEnt.put("ApproveAmt",item.getString("approve_amtfc"));
                mapEnt.put("ApproveAmtFc",item.getString("approve_amtfc"));
                String user_lydjmxid = item.getString("user_lydjmxid");

                if("HTFK".equals(jbSrcBizType)){ //合同付款
                    mapEnt.put("ImpInfo","{\"SSign\":\"CntProjBal4\",\"SName\":\"合同付款\",\"TSign\":\"PayBillDet\",\"SchemePhId\":"+PhidSchemeid+",\"SOrgPhId\":999220307000003,\"SPk\":\"PhId\",\"SPkValue\":\""+user_lydjid+"\",\"STable\":\"pcm3_cnt_projbal\"}");

                    mapEnt.put("ResourceBillCode",ResourceBillCode);
                    mapEnt.put("PhidCon",PhidCon);

                }
                else if("JKD".equals(jbSrcBizType)){

                    String SPkValue = user_lydjmxid;//借款单明细phid
                    String ItemResource = "ecc_loan_detail";
                    String PhidSourcemid = user_lydjid;//借款单主表phid
                    String PhidSourceid = user_lydjmxid;//借款单明细phid
                    mapEnt.put("ImpInfo","{\"SSign\":\"EccLoanDetail\",\"SName\":\"我的借款申请表体\",\"TSign\":\"PayBillDet\",\"SchemePhId\":"+PhidSchemeid+",\"SOrgPhId\":489210524000004,\"SPk\":\"PhId\",\"SPkValue\":\""+SPkValue+"\",\"STable\":\"ecc_loan_detail\"}");
                    mapEnt.put("ResourceBillCode",ResourceBillCode);
                    mapEnt.put("ItemResource",ItemResource);
                    mapEnt.put("PhidSourcemid",PhidSourcemid);
                    mapEnt.put("PhidSourceid",PhidSourceid);
                    //mapEnt.put("ResourceType","我的借款单");
                } else if("FYBXD".equals(jbSrcBizType)){

                    String SPkValue = user_lydjmxid;//费用报销单明细phid
                    String ItemResource = "ecc_reimburse_detial";
                    String PhidSourcemid = user_lydjid;//费用报销单表phid
                    String PhidSourceid = user_lydjmxid;//费用报销单明细phid
                    mapEnt.put("ImpInfo","{\"SSign\":\"EccFeebxDetail\",\"SName\":\"我的费用报销申请-费用明细\",\"TSign\":\"PayBillDet\",\"SchemePhId\":"+PhidSchemeid+",\"SOrgPhId\":555210416000043,\"SPk\":\"PhId\",\"SPkValue\":\""+SPkValue+"\",\"STable\":\"ecc_reimburse_detial\"}");
                    mapEnt.put("ResourceBillCode",ResourceBillCode);
                    mapEnt.put("ItemResource",ItemResource);
                    mapEnt.put("PhidSourcemid",PhidSourcemid);
                    mapEnt.put("PhidSourceid",PhidSourceid);
                    //mapEnt.put("ResourceType","我的费用报销单");
                }
                else if("LXFK".equals(jbSrcBizType)){

                    String SPkValue = user_lydjmxid;//零星付款单明细phid
                    String ItemResource = "cg_pay_m";
                    String PhidSourcemid = user_lydjid;//零星付款单表phid
                    String PhidSourceid = user_lydjmxid;//零星付款单明细phid
                    mapEnt.put("ImpInfo","{\"SSign\":\"CgPayM\",\"SName\":\"采购付款申请主表\",\"TSign\":\"PayBillDet\",\"SchemePhId\":"+PhidSchemeid+",\"SOrgPhId\":315230704005513,\"SPk\":\"PhId\",\"SPkValue\":\""+SPkValue+"\",\"STable\":\"cg_pay_m\"}");
                    mapEnt.put("ResourceBillCode",ResourceBillCode);
                    mapEnt.put("ItemResource",ItemResource);
                    mapEnt.put("PhidSourcemid",PhidSourcemid);
                    mapEnt.put("PhidSourceid",PhidSourceid);
                    //mapEnt.put("ResourceType","采购付款申请");
                }

                mapEnt.put("ConNo","");

                mapList.add(mapEnt);
            }


            urlParameters.add(new BasicNameValuePair("mstformData", entityConverter.SetFieldForm(mstformData, mapInfo)));
            urlParameters.add(new BasicNameValuePair("paybilldetgridData", entityConverter.SetTableRow(paybilldetgridData, mapList)));
            urlParameters.add(new BasicNameValuePair("otype", "add"));
            urlParameters.add(new BasicNameValuePair("imp_taskid", ""));
            urlParameters.add(new BasicNameValuePair("SC3SettlementGridData", "{\"table\":{\"key\":\"PhId\"}}"));
            urlParameters.add(new BasicNameValuePair("PayBillRecConsignData", "{\"table\":{\"key\":\"PhId\"}}"));
            urlParameters.add(new BasicNameValuePair("PayBillPsnData", "{\"table\":{\"key\":\"PhId\"}}"));
            urlParameters.add(new BasicNameValuePair("FcFbPayDetData", "{\"table\":{\"key\":\"PhId\"}}"));
            String i8rv = i8Request.PostFormSync("/FC/SC/PayBill/Save", urlParameters);
            JSONObject i8rvJson = JSON.parseObject(i8rv);
            if (i8rvJson.getString("Status").equals("success")) {
                String newphId = i8rvJson.getJSONArray("KeyCodes").getString(0);
                UpdateWrapper updateWrapper = new UpdateWrapper();
                updateWrapper.eq("phid", newphId);
                updateWrapper.set("bill_code",bill_code);
                fc3PayBillMapper.update(null,updateWrapper);

                //再调用审核按钮 触发审核并付款动作
                List<NameValuePair> urlParameters2 = new ArrayList<>();
                urlParameters2.add(new BasicNameValuePair("phid", newphId));
                urlParameters2.add(new BasicNameValuePair("phids", newphId));
                urlParameters2.add(new BasicNameValuePair("verifyType", "verify"));
                String i8rv2 = i8Request.PostFormSync("/FC/SC/PayBill/saveVerify", urlParameters2);

                return I8ResultUtil.success("接收成功.");
            }else{
                return I8ResultUtil.error("接收失败:"+i8rvJson.getString("Msg"));
            }
        }catch (Exception ex){
            return I8ResultUtil.error("接口异常:"+ex.getMessage());
        }

    }

    public I8ReturnModel check(String phid) {
        try {
            uipLog.info("paybillcheck", "接收到的数据", phid);
            JSONObject pushJO = new JSONObject();
            pushJO.put("api","PayRequestFacade-audit");
            Pcm3CntProjbal pcm3CntProjbal = pcm3CntProjbalMapper.selectById(phid);
            String easid = pcm3CntProjbal.getUserEasId();
            if(StringUtils.isEmpty(easid)){
                return I8ResultUtil.success("该单据未推送金蝶无需调用接口.");
            }
            pushJO.put("data","[\""+easid+"\"]");
            StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("paybillcheck", "同步金蝶","phid:" + phid+",推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info("paybillcheck", "同步金蝶","phid:" + phid+",返回:"+rtnMsg);
            JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
            if("0".equals(rtnJO.getString("errCode"))){
                JSONObject rtndataJO = JSONObject.parseObject(rtnJO.getString("data"));
                JSONObject resultJO = rtndataJO.getJSONObject("result");
                if("0".equals(resultJO.getString("code"))){
                    //金蝶id  金蝶编码
                    String data = resultJO.getString("data");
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
                            updateWrapper.set("user_eas_id",data);
                            //pcm3CntProjbalMapper.update(null,updateWrapper);

                        } catch (Exception e) {
                            uipLog.info("paybillcheck","更新同步标记异常:",e.getMessage());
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
            return I8ResultUtil.error("推送异常:"+ex.getMessage());
        }
    }

    public I8ReturnModel uncheck(String phid) {
        try {
            uipLog.info("paybilluncheck", "接收到的数据", phid);
            JSONObject pushJO = new JSONObject();
            pushJO.put("api","PayRequestFacade-unAudit");
            Pcm3CntProjbal pcm3CntProjbal = pcm3CntProjbalMapper.selectById(phid);
            String easid = pcm3CntProjbal.getUserEasId();
            if(StringUtils.isEmpty(easid)){
                return I8ResultUtil.success("该单据未推送金蝶无需调用接口.");
            }
            pushJO.put("data","[\""+easid+"\"]");
            StringEntity entity = new StringEntity(pushJO.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("paybilluncheck", "同步金蝶","phid:" + phid+",推送:"+pushJO.toJSONString());
            String url = easUrl+"/easportal/openapi/api?token="+token;
            String rtnMsg = HttpHelper.Post(url,entity,headers);
            uipLog.info("paybilluncheck", "同步金蝶","phid:" + phid+",返回:"+rtnMsg);
            JSONObject rtnJO = JSONObject.parseObject(rtnMsg);
            if("0".equals(rtnJO.getString("errCode"))){
                JSONObject rtndataJO = JSONObject.parseObject(rtnJO.getString("data"));
                JSONObject resultJO = rtndataJO.getJSONObject("result");
                if("0".equals(resultJO.getString("code"))){
                    //金蝶id  金蝶编码
                    String data = resultJO.getString("data");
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
                            updateWrapper.set("user_eas_id","");
                            pcm3CntProjbalMapper.update(null,updateWrapper);

                        } catch (Exception e) {
                            uipLog.info("paybilluncheck","更新同步标记异常:",e.getMessage());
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
            return I8ResultUtil.error("推送异常:"+ex.getMessage());
        }
    }
}
