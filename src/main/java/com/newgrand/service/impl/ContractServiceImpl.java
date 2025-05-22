package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newgrand.domain.dto.SalesContractChangeModel;
import com.newgrand.domain.dto.SalesContractModel;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.po.Pcm3CntD;
import com.newgrand.domain.po.Pcm3CntM;
import com.newgrand.domain.po.ProjectTable;
import com.newgrand.service.ContractService;
import com.newgrand.service.mp.Pcm3CntDService;
import com.newgrand.service.mp.Pcm3CntMService;
import com.newgrand.service.mp.ProjectTableService;
import com.newgrand.utils.i8util.I8Converter;
import com.newgrand.utils.i8util.I8Request;
import com.newgrand.utils.i8util.I8ResultUtil;
import kotlin.jvm.internal.Lambda;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContractServiceImpl implements ContractService {

    private final ProjectTableService projectTableService;
    private final Pcm3CntMService pcm3CntMService;
    private final Pcm3CntDService pcm3CntDService;
    private final I8Request i8Request;

    /**
     * 以下为销售合同信息需要的formData
     */
    private static final String salesContractMstformDataStr = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"BillNo\":\"test25022201\",\"Title\":\"测试合同25022201\",\"BillDt\":\"2025-05-22\",\"CntType\":\"315211117000001\",\"PhidPc\":\"823000000000019\",\"Stat\":\"new\",\"PhidRecComp\":\"823000000000001\",\"InvoiceCmp\":\"614210413000001\",\"SignDt\":\"\",\"PhidSenComp\":\"614210413000001\",\"InvoiceSen\":\"823000000000001\",\"CntOrgSumVatFc\":\"\",\"CntSumVatFc\":24.98,\"ChSumAmtVatFc\":\"\",\"PayName\":\"\",\"user_ori_vat_amt_fc\":\"\",\"SenEmp\":\"\",\"user_changed_vat_amt_fc\":\"\",\"PhidSenEmp\":\"\",\"user_plan_start_date\":\"\",\"user_plan_end_date\":\"\",\"user_plan_gq\":\"\",\"PhidSchComp\":\"614210413000001\",\"PhidOcode\":\"614210413000001\",\"PhidDept\":\"\",\"PhidPm\":\"0\",\"StartDt\":\"\",\"EndDt\":\"\",\"BRPcNo\":\"XE240030\",\"Remarks\":\"\",\"user_old_start_date\":\"\",\"CntSumVat\":24.98,\"PhidCm\":\"\",\"BillType\":\"1\",\"InvType\":\"\",\"PrintCount\":\"\",\"ListFilterVal\":\"\",\"QueryField1Val\":\"\",\"QueryField2Val\":\"\",\"UIMultiConfigID\":\"\",\"Py\":\"CSHT25022201\",\"PhId\":\"\",\"ChkFlg\":\"0\",\"PhidChkPsn\":\"\",\"DaFlg\":\"\",\"WfFlg\":\"\",\"NgRecordVer\":\"\",\"NGWriteSource\":\"\",\"PhidSchemeId\":\"645210414000003\",\"ImpInfo\":\"\",\"CntSum\":\"22.92\",\"PhidCheckupId\":\"\",\"PhidXyId\":\"\",\"ItemResource\":\"\",\"PhidKg\":\"\",\"CntTemplate\":\"\",\"PhIdEntOrgId1\":\"\",\"PhIdEntOrgId2\":\"614210413000001\",\"PointId\":\"\",\"CntOrgSumVat\":\"\",\"ChSumAmtVat\":\"\",\"Creator\":\"315211029000006\",\"NgInsertDt\":\"2025-05-22 09:50:28\",\"user_po_orderno\":\"\",\"user_old_end_date\":\"\",\"user_old_gq\":\"0\",\"user_dept\":\"\",\"user_ext_contact\":\"\",\"user_ext_phone\":\"\",\"user_amt_exc_tax\":22.92,\"user_partyc_unit\":\"\",\"user_seal_type\":\"\",\"user_manage_mode\":\"\",\"user_record_manager\":\"0\",\"ChineseAmtVatFc\":\"贰拾肆元玖角捌分\",\"CntSumFc\":22.92,\"PhidGfiOcode\":\"614210413000001\",\"user_cnt_cb_dept\":\"\",\"user_biddind_sit\":\"\",\"user_is_bm\":\"\",\"user_text1\":\"\",\"user_text2\":\"\",\"user_text3\":\"\",\"user_text4\":\"\",\"user_text5\":\"\",\"user_cntno_tx\":\"\",\"user_cntname_tx\":\"\",\"user_cntamt_tx\":\"\",\"user_yqdje_tx\":\"\",\"user_cntwcl_tx\":\"\",\"user_ywlx_tx\":\"\",\"user_jcqf_htlx\":\"\",\"user_c_pctype\":\"\",\"PhidYsfl\":\"11\",\"CurrType\":\"1\",\"PhidThdCmp\":\"\",\"ThdEmp\":\"\",\"ExchRate\":1,\"Zfbl\":1,\"PhidSeater\":\"\",\"PhidParentId\":\"\",\"PhidPe\":\"\",\"CsenEmp\":\"\",\"PhidWbs\":\"\",\"StampsControl\":\"\",\"PhidStampsitem\":\"\",\"RecordStat\":\"0\",\"RecordDt\":\"\",\"Iscb\":\"0\",\"PhidTask\":\"\",\"user_is_seal\":\"\",\"AsrFlg\":\"0\",\"NeedRecord\":\"0\",\"IsFixPriceCon\":\"0\",\"IsAmtCon\":\"0\",\"ToSeat\":\"0\",\"StampsFlg\":\"0\",\"IsCntChild\":\"0\",\"IsPayFix\":\"0\",\"key\":\"\"}}}";
    private static final String salesContractCntdgridDataStr = "[{\"row\":{\"PhId\":\"\",\"Lineid\":1,\"PPhId\":\"\",\"ItemNo\":\"1\",\"ItemName\":\"测试合同清单1\",\"PhidBoq\":\"\",\"PhidBoq_EXName\":\"\",\"PhidBoqD\":\"\",\"PhidActid\":\"\",\"PhidActid_EXName\":\"\",\"Spec\":\"\",\"Unit\":\"360210603000011\",\"Unit_EXName\":\"元\",\"PhidItemId\":\"\",\"PhidItemId_EXName\":\"\",\"Qty\":0.917,\"Prc\":12,\"PrcVat\":13.08,\"PrcFc\":12,\"PrcVatFc\":13.08,\"Amt\":11,\"AmtVat\":11.99,\"AmtFc\":11,\"AmtVatFc\":11.99,\"TaxRate\":0.09,\"TaxAmt\":0.99,\"TimeType\":\"\",\"PhidWbs\":\"\",\"PhidWbs_EXName\":\"\",\"PhidCbs\":\"\",\"PhidCbs_EXName\":\"\",\"PhidProjType\":\"\",\"PhidProjType_EXName\":\"\",\"Character\":\"\",\"Demand\":\"\",\"PhidZbCnt\":\"\",\"PhidZbCnt_EXName\":\"\",\"FzQty\":0,\"QtyOri\":0,\"PrcOri\":0,\"PrcOriVat\":0,\"PrcOriFc\":0,\"PrcOriVatFc\":0,\"OriAmtFc\":0,\"OriAmtVatFc\":0,\"OriAmt\":0,\"OriAmtVat\":0,\"PhidSourceMId\":\"\",\"PhidSourceId\":\"\",\"ItemResource\":\"freeadd\",\"Remarks\":\"\",\"NgRecordVer\":0,\"NGWriteSource\":0,\"Creator\":\"\",\"Editor\":\"\",\"CurOrgId\":\"\",\"LevelId\":\"0\",\"PhidFbfw\":\"\",\"PhidFbfw_EXName\":\"\",\"PhidPc\":\"823000000000019\",\"OperFlg\":\"cnt\",\"PhidCntChg\":\"\",\"ImpInfo\":\"\",\"RestQty\":0,\"RestAmtVat\":0,\"RestAmtVatFc\":0,\"RestAmt\":0,\"RestAmtFc\":0,\"ControlQty\":0,\"ControlAmtVat\":0,\"ControlAmtVatFc\":0,\"ControlAmt\":0,\"ControlAmtFc\":0,\"AuxItems1\":\"\",\"AuxItems3\":\"\",\"AuxItems2\":\"\",\"PhidItemdata\":\"\",\"PhidResBs\":\"\",\"ResPropertys\":\"\",\"CurrType\":\"1\",\"ExchRate\":1,\"Days\":0,\"PhidPc_EXName\":\"上海奥莱德机房改造项目(XE240030)\",\"PhidAssetType\":\"\",\"PhidYsfl\":\"\",\"PhidAssetType_EXName\":\"\",\"MustInputCol\":\"\",\"jcqd\":\"\",\"PhidAsset\":\"\",\"IsFarmProduce\":0,\"VendorPrc\":\"\",\"MonthPrcFc\":0,\"MonthPrcVatFc\":0,\"MonthPrc\":0,\"MonthPrcVat\":0,\"OriMonthPrcFc\":0,\"OriMonthPrcVatFc\":0,\"OriMonthPrc\":0,\"OriMonthPrcVat\":0,\"CompStartDt\":0,\"OriCompStartDt\":0,\"Months\":0,\"OriMonths\":0,\"OriMonthsAmt\":0,\"OriMonthsAmtVat\":0,\"OriMonthsAmtFc\":0,\"OriMonthsAmtVatFc\":0,\"MonthsAmt\":0,\"MonthsAmtVat\":0,\"MonthsAmtFc\":0,\"MonthsAmtVatFc\":0,\"MonthsTaxAmt\":0,\"MonthsTaxAmtFc\":0,\"OriMonthsTaxAmtFc\":0,\"OriMonthsTaxAmt\":0,\"ChangePaydDiffAmtVatFc\":0,\"ChangePaydDiffAmtVat\":0,\"ChangePaydDiffAmt\":0,\"ChangePaydDiffAmtFc\":0,\"PhidNonmsunit\":\"\",\"OutSource\":\"\",\"OutSourceId\":\"\",\"OutSourceCode\":\"\",\"ResMasterData\":\"\",\"ItemDataNo\":\"\",\"BoqCode\":\"\",\"NonMsunit\":\"\",\"Area\":0,\"UmConvAm\":0,\"Weight\":\"\",\"Vol\":\"\",\"CBSAmt\":0,\"CBSAmtVat\":0,\"CBSBalance\":0,\"CBSQty\":0,\"CBSRestQty\":0,\"CBSCntSumAmt\":0,\"CBSBalanceVat\":0,\"CBSCntTypeBalance\":0,\"IMPSourceTbl\":\"\",\"ListModelNo\":\"\",\"BoqLevelName\":\"\",\"ResOtherName\":\"\",\"ResDescript\":\"\",\"CurrType_Name\":\"人民币\",\"ResourceName\":\"\",\"PhidFeeType\":\"\",\"PhidFeeType_EXName\":\"\",\"MBillType\":\"\",\"Cglx\":\"\",\"AssetProp\":\"\",\"AssetCode\":\"\",\"AssetName\":\"\",\"XYCntAmt\":0,\"TotalSumUnVat\":0,\"SumTaxrate\":0,\"RefQty\":0,\"RefAmtVatFc\":0,\"PlanPrc\":0,\"PhidResBs_EXCode\":\"\",\"PhidResBs_EXName\":\"\",\"user_lwgys_tx_name\":\"\",\"user_lwgys_tx\":\"\",\"key\":null}}]";


    @Override
    public I8ReturnModel saveSalesContract(SalesContractModel data) {
        try {
            LambdaQueryWrapper<ProjectTable> queryProjectWrapper = new LambdaQueryWrapper<>();
            queryProjectWrapper.eq(ProjectTable::getPcNo, data.getPcNo());
            List<ProjectTable> projectTableList = projectTableService.list(queryProjectWrapper);
            if (projectTableList.isEmpty()) {
                throw new RuntimeException("匹配项目信息失败");
            }
            ProjectTable projectTable = projectTableList.get(0);

            LambdaQueryWrapper<Pcm3CntM> queryPcmMWrapper = new LambdaQueryWrapper<>();
            queryPcmMWrapper.eq(Pcm3CntM::getBillNo, data.getBillNo());
            List<Pcm3CntM> pcm3CntMList = pcm3CntMService.list(queryPcmMWrapper);
            if (pcm3CntMList.isEmpty()) {
                //新增逻辑
                List<NameValuePair> urlParameters = new ArrayList<>();
                HashMap<String, Object> mapInfo = new HashMap<>();
                mapInfo.put("BillNo", data.getBillNo());
                mapInfo.put("Title", data.getBillName());

                LocalDate currentDate = LocalDate.now();
                DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
                String formattedDate = currentDate.format(formatter);
                mapInfo.put("BillDt", formattedDate);

                mapInfo.put("SignDt", data.getSignDt());
                mapInfo.put("CntType", data.getCntType());
                mapInfo.put("PhidPc", projectTable.getPhid());
                mapInfo.put("PhidRecComp", data.getPhidReccomp());
                mapInfo.put("user_crm_sfhaz", data.getUserCrmSfhaz());
                mapInfo.put("user_crm_ywbk", data.getUserCrmYwbk());
                String salesContractMstformData = I8Converter.SetField(salesContractMstformDataStr, mapInfo);

                List<SalesContractModel.DetailList> salesContractDetails = data.getSalesContractDetails();
                int lineId = 1;
                if (salesContractDetails.isEmpty()) {
                    throw new RuntimeException("合同清单明细不能为空");
                }
                ArrayList<HashMap<String, Object>> detailInfoList = new ArrayList<>();
                for (SalesContractModel.DetailList salesContractDetail : salesContractDetails) {
                    HashMap<String, Object> detailInfo = new HashMap<>();
                    detailInfo.put("Lineid", lineId);
                    detailInfo.put("ItemNo", salesContractDetail.getItemNo());
                    detailInfo.put("ItemName", salesContractDetail.getItemName());
                    detailInfo.put("Qty", salesContractDetail.getQty());
                    detailInfo.put("Prc", salesContractDetail.getPrcVatFc());
                    detailInfo.put("PrcVat", salesContractDetail.getPrcVatFc());
                    detailInfo.put("PrcFc", salesContractDetail.getPrcVatFc());
                    detailInfo.put("PrcVatFc", salesContractDetail.getPrcVatFc());
                    detailInfo.put("Amt", salesContractDetail.getAmtVatFc());
                    detailInfo.put("AmtVat", salesContractDetail.getAmtVatFc());
                    detailInfo.put("AmtFc", salesContractDetail.getAmtVatFc());
                    detailInfo.put("AmtVatFc", salesContractDetail.getAmtVatFc());
                    detailInfo.put("TaxRate", salesContractDetail.getTaxrate());
                    detailInfo.put("PhidPc", projectTable.getPhid());
                    detailInfoList.add(detailInfo);
                    lineId++;
                }
                String salesContractCntdgridData = I8Converter.SetTableRow(salesContractCntdgridDataStr, detailInfoList);

                urlParameters.add(new BasicNameValuePair("mstformData", salesContractMstformData));
                urlParameters.add(new BasicNameValuePair("cntdgridData", salesContractCntdgridData));
                urlParameters.add(new BasicNameValuePair("cntLeveData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("cntitemparamgridData", "{ \"table\": { \"key\": \"PhId\" } }"));
                urlParameters.add(new BasicNameValuePair("cntdescparamgridData", "{ \"table\": { \"key\": \"PhId\" } }"));
                urlParameters.add(new BasicNameValuePair("cntptypeparamgridData", "{\"table\":{\"key\":\"PhId\",\"newRow\":[{\"row\":{\"PhId\":\"\",\"PhidCnt\":\"\",\"PhidChg\":\"\",\"PhidRelItem\":\"\",\"PhidItem\":\"\",\"PhidItemNew\":\"234210414000001\",\"Name\":\"\",\"NameNew\":\"预收款\",\"PayPropty\":\"\",\"PayProptyNew\":\"1\",\"OperFlg\":\"\",\"PayPercent\":0,\"PayPercentNew\":0,\"Remarks\":\"\",\"CurrType\":\"1\",\"CurrType_EXName\":\"人民币\",\"ExchRate\":1,\"BalPercent\":0,\"BalPercentNew\":0,\"BalAmtFc\":0,\"BalAmtFcNew\":0,\"BalAmtNew\":0,\"BalAmt\":0,\"NgRecordVer\":0,\"NGWriteSource\":0,\"Creator\":\"\",\"Editor\":\"\",\"CurOrgId\":\"\",\"PayBaseType\":\"\",\"PayBaseTypeNew\":\"1\",\"PayType\":\"0\",\"key\":null}}]},\"isChanged\":true}"));
                urlParameters.add(new BasicNameValuePair("cntcollectgridData", "{ \"table\": { \"key\": \"PhId\" } }"));
                urlParameters.add(new BasicNameValuePair("cntmodel", "1"));
                urlParameters.add(new BasicNameValuePair("bustype", "CON1"));
                urlParameters.add(new BasicNameValuePair("saveGuid", "11104347-2252-4a5b-992f-111497206f5b9997"));
                urlParameters.add(new BasicNameValuePair("imptaskid", ""));
                urlParameters.add(new BasicNameValuePair("attachOutGuid", ""));
                urlParameters.add(new BasicNameValuePair("isContinue", "false"));
                urlParameters.add(new BasicNameValuePair("attchmentGuid", "0"));
                urlParameters.add(new BasicNameValuePair("pcm3_cnt_m_paydetail", "{\"tablename\":\"pcm3_cnt_m_paydetail\",\"data\":{\"table\":{\"key\":\"phid\"}}}"));
                urlParameters.add(new BasicNameValuePair("pcm3_cnt_yy", "{\"tablename\":\"pcm3_cnt_yy\",\"data\":{\"table\":{\"key\":\"phid\"}}}"));
                urlParameters.add(new BasicNameValuePair("pcm3_cnt_terms_form", "{\"form\":{\"key\":\"user_phid\",\"newRow\":{\"user_phid\":\"\",\"user_lybzj_form\":\"\",\"user_lybzj_rate\":0,\"user_lybzj_amt\":0,\"user_is_ysk\":\"\",\"user_ysk_rate\":0,\"user_ysk_amt\":0,\"user_zlbzj_form\":\"\",\"user_zlbzj_rate\":0,\"user_zlbzj_amt\":0,\"key\":\"\"}}}"));
                urlParameters.add(new BasicNameValuePair("cnt_zbjreturn_terms", "{\"tablename\":\"cnt_zbjreturn_terms\",\"data\":{\"table\":{\"key\":\"phid\"}}}"));
                urlParameters.add(new BasicNameValuePair("ng3_logid", "315211029000006"));
                log.info("调用的urlParameters: {}", JSONObject.toJSONString(urlParameters));
                I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/PMS/PCM/CntM/save", urlParameters);
                if (!i8ReturnModel.getIsOk()) {
                    return i8ReturnModel;
                }
                return I8ResultUtil.success("销售合同新增成功");
            } else {
                //更新逻辑
                return I8ResultUtil.success("销售合同更新成功");
            }
        } catch (Exception e) {
            return I8ResultUtil.error(e.getMessage());
        }
    }

    @Override
    public I8ReturnModel changeSalesContract(SalesContractChangeModel data) {
        return I8ResultUtil.success("合同变更成功");
    }
}
