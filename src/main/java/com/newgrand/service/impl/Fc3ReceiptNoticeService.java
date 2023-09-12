package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.i8util.EntityConverter;
import com.newgrand.utils.i8util.I8Request;
import com.newgrand.utils.i8util.I8ResultUtil;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/9 17:19
 * @Description: TODO
 */
@Service
public class Fc3ReceiptNoticeService {
    @Autowired
    private I8Request i8Request;

    @Autowired
    private EntityConverter entityConverter;


    @Autowired
    private UipLog uipLog;

    @Autowired
    private FgOrglistMapper fgOrglistMapper;

    @Autowired
    private FgBankMapper fgBankMapper;

    @Autowired
    private Fc3OuterAccMapper fc3OuterAccMapper;

    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;

    private static final String receiptnoticeformDataStr = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"BillCode\":\"\",\"BillName\":\"\",\"RecDate\":\"2023-08-10\",\"RecAmtFc\":100,\"TakeAmtFc\":100,\"ChangeAmtFc\":0,\"RecFlag\":1,\"PhidPayEnt\":\"\",\"PayAccName\":\"\",\"PhidPayBank\":\"1\",\"PayAccNo\":\"\",\"PhidRecOrg\":\"\",\"PhidRecAcc\":\"\",\"PhidRecBank\":\"\",\"RecAccNo\":\"\",\"PhidAccountOrg\":\"\",\"PhidPayWay2\":\"\",\"DistributionChannel\":\"\",\"FbAmt\":\"\",\"PhidProjMgrPsn\":\"\",\"PhidEmployee\":\"\",\"Remark\":\"\",\"InputSource\":0,\"RecAmt\":100,\"TakeAmt\":100,\"RestRecAmt\":100,\"RestRecAmtFc\":100,\"RestTakeAmt\":100,\"RestTakeAmtFc\":100,\"RestChangeAmt\":0,\"RestChangeAmtFc\":0,\"ChangeAmt\":0,\"PhidPayWay1\":\"\",\"BillNo1\":\"\",\"PhidBillClass1\":\"\",\"RecAccName\":\"\",\"PhidBelongOrg\":\"\",\"PhIdFcur\":\"1\",\"ExchRate\":1,\"PhidFundType\":\"\",\"PhidSchemeid\":\"518201104000004\",\"PhidFb\":\"\",\"IsSendMsg\":\"0\",\"IsSendByCus\":\"\",\"RedFlag\":\"\",\"PhidScmBill\":\"\",\"BillType\":\"2\",\"PrintCount\":\"\",\"PrintDate\":\"\",\"ErMode\":2,\"PhId\":\"\",\"NgRecordVer\":\"\",\"TrNum\":\"\",\"TrType\":\"\",\"TrAcc\":\"\",\"TrDate\":\"\",\"Finflag\":\"\",\"WfFlag\":\"\",\"AttFlag\":\"\",\"DocFlag\":\"\",\"RefFbFlag\":\"\",\"ImpInfo\":\"\",\"PhidSourcemid\":\"\",\"ItemResource\":\"\",\"ResourceType\":\"\",\"GridData\":\"\",\"BillNo2\":\"\",\"PhidBillClass2\":\"\",\"PhidBillType\":\"\",\"LssueDate\":\"\",\"ExpireDate\":\"\",\"BillAmt\":\"\",\"LssueEntName\":\"\",\"PhidLssueBank\":\"\",\"LssueAccNo\":\"\",\"FbAcceptorName\":\"\",\"PhidAcceptorBank\":\"\",\"FbAcceptorAccNo\":\"\",\"TransferFlag\":\"\",\"SignFlag\":0,\"StateDescription\":\"\",\"IsBlackAcceptor\":0,\"IsBackFb\":0,\"EBankBillType\":\"\",\"FbRiskManagement\":\"\",\"PhidLssueEnt\":\"\",\"BankIfFlag\":\"\",\"IsSendMsgOn\":\"0\",\"IsSendByCusShow\":\"0\",\"PhidInputPsn\":\"\",\"InputDate\":\"\",\"PhidCheckPsn\":\"\",\"CheckDate\":\"\",\"CheckFlag\":\"\",\"TakeStatus\":0,\"PhidOrg\":\"\",\"key\":\"\"}}}";

    public I8ReturnModel save(String param) {
        try {
            uipLog.info("fc3ReceiptNotice", "接收到的数据", param);
            JSONObject dataJO = JSONObject.parseObject(param);
            String rec_org = dataJO.getString("rec_org");
            //收款组织
            QueryWrapper<FgOrglist> fgOrglistQueryWrapper = new QueryWrapper<>();
            fgOrglistQueryWrapper.eq("user_br_id",rec_org);
            List<FgOrglist> fgOrglistList= fgOrglistMapper.selectList(fgOrglistQueryWrapper);
            if(fgOrglistList==null||fgOrglistList.size()==0){
                return I8ResultUtil.error("收款组织未查询到数据");
            }
            FgOrglist fgOrglist = fgOrglistList.get(0);

            String pay_acc_name = dataJO.getString("pay_acc_name");
            QueryWrapper<Fg3Enterprise> fg3EnterpriseQueryWrapper = new QueryWrapper<>();
            fg3EnterpriseQueryWrapper.eq("compname",pay_acc_name);
            List<Fg3Enterprise> fg3EnterpriseList= fg3EnterpriseMapper.selectList(fg3EnterpriseQueryWrapper);
            if(fg3EnterpriseList==null||fg3EnterpriseList.size()==0){
                return I8ResultUtil.error("付款户名:"+pay_acc_name+"未查询到数据");
            }
            Fg3Enterprise fg3Enterprise = fg3EnterpriseList.get(0);

            String pay_bank = dataJO.getString("pay_bank");
            String PhidPayBank = "0";
            if(!StringUtils.isEmpty(pay_bank)){
                QueryWrapper<FgBank> fgBankQueryWrapper = new QueryWrapper<>();
                fgBankQueryWrapper.eq("bankname",pay_bank);
                List<FgBank> payBankList= fgBankMapper.selectList(fgBankQueryWrapper);
                if(payBankList==null||payBankList.size()==0){
                    return I8ResultUtil.error("付款银行:"+pay_bank+"未查询到数据");
                }
                FgBank payBank = payBankList.get(0);
                PhidPayBank = payBank.getPhid();
            }

            String rec_bank = dataJO.getString("rec_bank");
            String PhidRecBank = "0";
            if(!StringUtils.isEmpty(rec_bank)){
                QueryWrapper<FgBank> fgBankQueryWrapper1 = new QueryWrapper<>();
                fgBankQueryWrapper1.eq("bankname",rec_bank);
                List<FgBank> recBankList= fgBankMapper.selectList(fgBankQueryWrapper1);
                if(recBankList==null||recBankList.size()==0){
                    return I8ResultUtil.error("收款银行:"+rec_bank+"未查询到数据");
                }
                FgBank recBank = recBankList.get(0);
                PhidRecBank = recBank.getPhid();
            }


            String rec_acc_no = dataJO.getString("rec_acc_no");
            QueryWrapper<Fc3OuterAcc> fc3OuterAccQueryWrapper = new QueryWrapper<>();
            fc3OuterAccQueryWrapper.eq("accountno",rec_acc_no);
            List<Fc3OuterAcc> fc3OuterAccList= fc3OuterAccMapper.selectList(fc3OuterAccQueryWrapper);
            if(fc3OuterAccList==null||fc3OuterAccList.size()==0){
                return I8ResultUtil.error("收款银行账户:"+rec_acc_no+"未查询到数据");
            }
            Fc3OuterAcc fc3OuterAcc = fc3OuterAccList.get(0);


            //新增
            List<NameValuePair> urlParameters = new ArrayList<>();
            HashMap<String, Object> receiptnoticeformDataMap = new HashMap<>();
            receiptnoticeformDataMap.put("BillCode", dataJO.getString("bill_code"));
            receiptnoticeformDataMap.put("BillName", dataJO.getString("purpose"));
            receiptnoticeformDataMap.put("RecDate", dataJO.getString("rec_date"));
            receiptnoticeformDataMap.put("InputDate", dataJO.getString("rec_date"));
            receiptnoticeformDataMap.put("RecAmtFc", dataJO.getString("rec_amt_fc"));
            receiptnoticeformDataMap.put("TakeAmtFc", dataJO.getString("rec_amt_fc"));
            receiptnoticeformDataMap.put("RecAmt", dataJO.getString("rec_amt_fc"));
            receiptnoticeformDataMap.put("TakeAmt", dataJO.getString("rec_amt_fc"));
            receiptnoticeformDataMap.put("RestRecAmt", dataJO.getString("rec_amt_fc"));
            receiptnoticeformDataMap.put("RestRecAmtFc", dataJO.getString("rec_amt_fc"));
            receiptnoticeformDataMap.put("RestTakeAmt", dataJO.getString("rec_amt_fc"));
            receiptnoticeformDataMap.put("RestTakeAmtFc", dataJO.getString("rec_amt_fc"));

            receiptnoticeformDataMap.put("PhidPayEnt", fg3Enterprise.getPhid());
            receiptnoticeformDataMap.put("PayAccName", dataJO.getString("pay_acc_name"));
            receiptnoticeformDataMap.put("PhidPayBank", PhidPayBank);
            receiptnoticeformDataMap.put("PayAccNo", dataJO.getString("pay_acc_no"));

            receiptnoticeformDataMap.put("PhidRecOrg", fgOrglist.getPhid());
            receiptnoticeformDataMap.put("PhidRecAcc", fc3OuterAcc.getPhid());
            receiptnoticeformDataMap.put("PhidRecBank", PhidRecBank);
            receiptnoticeformDataMap.put("RecAccNo", dataJO.getString("rec_acc_no"));
            receiptnoticeformDataMap.put("PhidAccountOrg", fc3OuterAcc.getPhidOrg());
            receiptnoticeformDataMap.put("RecAccName", dataJO.getString("rec_acc"));
            receiptnoticeformDataMap.put("PhidSchemeid", "376210617000003");
            receiptnoticeformDataMap.put("PhidOrg", fgOrglist.getPhid());
            receiptnoticeformDataMap.put("PhidInputPsn", "0");
            receiptnoticeformDataMap.put("Remark",dataJO.getString("purpose"));

            urlParameters.add(new BasicNameValuePair("receiptnoticeformData", entityConverter.SetFieldForm(receiptnoticeformDataStr, receiptnoticeformDataMap)));
            urlParameters.add(new BasicNameValuePair("pointid", ""));
            urlParameters.add(new BasicNameValuePair("type", "0"));

            String i8rv = i8Request.PostFormSync("/FC/EFM/ReceiptNotice/save", urlParameters);
            if(StringUtils.isEmpty(i8rv)){
                return I8ResultUtil.error("i8保存为空.");
            }
            JSONObject rtnJO = JSONObject.parseObject(i8rv);
            if (rtnJO.getString("Status").equals("success")) {
                String newphId = rtnJO.getJSONArray("KeyCodes").getString(0);
                List<NameValuePair> urlParameters2 = new ArrayList<>();
                urlParameters2.add(new BasicNameValuePair("phidList", "[\""+newphId+"\"]"));
                urlParameters2.add(new BasicNameValuePair("type", "1"));
                i8Request.PostFormSync("/FC/EFM/ReceiptNotice/Verify", urlParameters2);
                return I8ResultUtil.success("接收成功");
            }else{
                return I8ResultUtil.error("接收失败:"+rtnJO.getString("Msg"));
            }
        }catch (Exception ex){
            return I8ResultUtil.error("接收异常:"+ex.getMessage());
        }
    }
}
