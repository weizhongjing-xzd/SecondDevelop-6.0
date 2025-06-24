package com.newgrand.service.impl;

import cn.hutool.http.HttpRequest;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.newgrand.domain.dto.ContractCorrespondModel;
import com.newgrand.domain.dto.SalesContractChangeModel;
import com.newgrand.domain.dto.SalesContractModel;
import com.newgrand.domain.dto.SaveTheRefundRequestFormModel;
import com.newgrand.domain.model.Fg3Enterprise;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.po.FgOrglist;
import com.newgrand.domain.po.PFormHTGX;
import com.newgrand.domain.po.Pcm3CntM;
import com.newgrand.domain.po.ProjectTable;
import com.newgrand.mapper.Fg3EnterpriseMapper;
import com.newgrand.mapper.FgOrglistMapper;
import com.newgrand.mapper.ProjectTableMapper;
import com.newgrand.service.ContractService;
import com.newgrand.service.ReceiveService;
import com.newgrand.service.mp.PFormHTGXService;
import com.newgrand.service.mp.Pcm3CntChangeMService;
import com.newgrand.service.mp.Pcm3CntMService;
import com.newgrand.service.mp.ProjectTableService;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.TimeUtils;
import com.newgrand.utils.fujiaCRM.FujiaUtil;
import com.newgrand.utils.i8util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ContractServiceImpl implements ContractService {

    @Autowired
    private UipLog uipLog;

    @Value("${fujia.appId}")
    private String appId;

    @Value("${fujia.appSecret}")
    private String appSecret;

    @Value("${fujia.permanentCode}")
    private String permanentCode;

    @Value("${fujia.getTokenUrl}")
    private String getTokenUrl;

    @Value("${fujia.getUserIdUrl}")
    private String getUserIdUrl;

    @Value("${fujia.pushToFujiaUrl}")
    private String pushToFujiaUrl;

    private final ProjectTableService projectTableService;
    private final Pcm3CntMService pcm3CntMService;
    private final PFormHTGXService pFormHTGXService;
    private final I8Request i8Request;
    private final Fg3EnterpriseMapper fg3EnterpriseMapper;
    final JdbcTemplate jdbcTemplate;
    final FgOrglistMapper fgOrglistMapper;
    final ProjectTableMapper projectTableMapper;
    final EntityConverter entityConverter;
    final GetPhIdHelper getPhIdHelper;

    //同步项目信息
    private static final String dmMain = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"PcNo\":\"cs01\",\"ProjectName\":\"测试\",\"Ab\":\"\",\"PhIdType\":\"869210512000001\",\"Stat\":\"sts\",\"StartDate\":\"\",\"EndDate\":\"\",\"FactStartDt\":\"\",\"FactEndDt\":\"\",\"LimitTime\":0,\"FactTime\":0,\"RecordManager\":\"\",\"ProjectManager\":\"\",\"DutyOfficer\":\"\",\"ApproxContractFc\":0,\"CatPhId\":\"614210413000001\",\"Descript\":\"\",\"PhIdScheme\":\"602210414000001\",\"NgRecordVer\":\"\",\"ListFilterVal\":\"\",\"QueryField1Val\":\"\",\"QueryField2Val\":\"\",\"UIMultiConfigID\":\"\",\"NGWriteSource\":\"\",\"Pc\":\"\",\"Szfx\":\"1\",\"RiskFlag\":\"\",\"user_cbfs\":\"\",\"ManageMode\":\"\",\"user_record_manager\":\"\",\"PhIdFiOcode\":\"614210413000001\",\"ProjectOrg\":\"\",\"PhIdCompany\":\"\",\"PhIdSgOrg\":\"\",\"user_supervision_comp\":\"\",\"user_design_comp\":\"\",\"VirtualFlg\":\"4\",\"GroupShare\":\"0\",\"PhidBuildType\":\"\",\"user_cnt_dept\":\"\",\"ChkFlg\":\"1\",\"PhIdApp\":\"\",\"WfFlg\":\"0\",\"DaFlg\":\"0\",\"BillFlg\":\"1\",\"PhIdOri\":0,\"PhId\":\"0\",\"IsSynchronous\":0,\"Guid\":\"\",\"ImpInfo\":\"\",\"PhidSourceMId\":\"\",\"ItemResource\":\"\",\"Py\":\"CS\",\"PointId\":\"\",\"Creator\":\"\",\"PhIdMultiCompany\":\"\",\"CatDept\":\"\",\"user_ncc_update_time\":\"\",\"user_ncc_status\":\"\",\"user_ncc_id\":\"\",\"user_yy_id\":\"\",\"user_hyxz\":\"\",\"ManagerTel\":\"\",\"user_c_text1\":\"\",\"user_c_text2\":\"\",\"user_c_text3\":\"\",\"RecordName\":\"测试\",\"ShareOrg\":\"\",\"PhidTask\":\"\",\"AsrFlg\":\"0\",\"OrgByProject\":\"0\",\"CountryId\":\"1\",\"ProvinceId\":\"\",\"CityId\":\"\",\"RegionId\":\"\",\"ProjectAddress\":\"\",\"ProjectParentId\":\"\",\"CntAmtFc\":0,\"GSituation\":\"\",\"Longitude\":0,\"Latitude\":0,\"JobTax\":\"\",\"JobPhone\":\"\",\"BuildingArea\":0,\"Msunit\":\"360210603000002\",\"user_floors\":\"\",\"user_height\":\"\",\"IsQuality\":\"\",\"IsSafety\":\"\",\"CntNo\":\"\",\"ContractType\":\"\",\"ContractorDate\":\"\",\"CurrType\":\"1\",\"ExchRate\":1,\"CntAmt\":0,\"IsClass\":\"\",\"PcClass\":\"\",\"BuildIsclass\":\"\",\"BuildClass\":\"\",\"ConRecorde\":\"\",\"WorkRecorde\":\"\",\"Deadline\":\"\",\"ManageArea\":\"\",\"user_ds\":\"\",\"user_dxs\":\"\",\"user_road_grade\":\"\",\"user_way_nums\":\"\",\"user_design_speed\":\"\",\"user_road_length\":\"\",\"CntBoqModel\":\"2\",\"BoqCtrlQuota\":\"2\",\"Boqtores\":\"0\",\"LbProjseries\":\"\",\"Tbmodel\":\"\",\"IsPcCostkz\":\"1\",\"PhidYsfl\":\"\",\"user_hs_dept\":\"\",\"user_hs_emp\":\"\",\"user_zbglfl\":\"\",\"user_qyglfl\":\"\",\"user_partner\":\"\",\"user_partner_comp\":\"\",\"user_partner_tel\":\"\",\"user_partner_id\":\"\",\"IsToPn\":0,\"UseDefaultPrc\":\"0\",\"RoleControl\":\"0\",\"ShowLeave\":\"0\",\"key\":\"0\"}}}";

    /**
     * 以下为销售合同信息需要的formData
     */
    private static final String salesContractMstformDataStr = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"BillNo\":\"test25022201\",\"Title\":\"测试合同25022201\",\"BillDt\":\"2025-05-22\",\"CntType\":\"315211117000001\",\"PhidPc\":\"823000000000019\",\"Stat\":\"new\",\"PhidRecComp\":\"823000000000001\",\"InvoiceCmp\":\"614210413000001\",\"SignDt\":\"\",\"PhidSenComp\":\"614210413000001\",\"InvoiceSen\":\"823000000000001\",\"CntOrgSumVatFc\":\"\",\"CntSumVatFc\":24.98,\"ChSumAmtVatFc\":\"\",\"PayName\":\"\",\"user_ori_vat_amt_fc\":\"\",\"SenEmp\":\"\",\"user_changed_vat_amt_fc\":\"\",\"PhidSenEmp\":\"\",\"user_plan_start_date\":\"\",\"user_plan_end_date\":\"\",\"user_plan_gq\":\"\",\"PhidSchComp\":\"614210413000001\",\"PhidOcode\":\"614210413000001\",\"PhidDept\":\"\",\"PhidPm\":\"0\",\"StartDt\":\"\",\"EndDt\":\"\",\"BRPcNo\":\"XE240030\",\"Remarks\":\"\",\"user_old_start_date\":\"\",\"CntSumVat\":24.98,\"PhidCm\":\"\",\"BillType\":\"1\",\"InvType\":\"\",\"PrintCount\":\"\",\"ListFilterVal\":\"\",\"QueryField1Val\":\"\",\"QueryField2Val\":\"\",\"UIMultiConfigID\":\"\",\"Py\":\"CSHT25022201\",\"PhId\":\"\",\"ChkFlg\":\"0\",\"PhidChkPsn\":\"\",\"DaFlg\":\"\",\"WfFlg\":\"\",\"NgRecordVer\":\"\",\"NGWriteSource\":\"\",\"PhidSchemeId\":\"645210414000003\",\"ImpInfo\":\"\",\"CntSum\":\"22.92\",\"PhidCheckupId\":\"\",\"PhidXyId\":\"\",\"ItemResource\":\"\",\"PhidKg\":\"\",\"CntTemplate\":\"\",\"PhIdEntOrgId1\":\"\",\"PhIdEntOrgId2\":\"614210413000001\",\"PointId\":\"\",\"CntOrgSumVat\":\"\",\"ChSumAmtVat\":\"\",\"Creator\":\"315211029000006\",\"NgInsertDt\":\"2025-05-22 09:50:28\",\"user_po_orderno\":\"\",\"user_old_end_date\":\"\",\"user_old_gq\":\"0\",\"user_dept\":\"\",\"user_ext_contact\":\"\",\"user_ext_phone\":\"\",\"user_amt_exc_tax\":22.92,\"user_partyc_unit\":\"\",\"user_seal_type\":\"\",\"user_manage_mode\":\"\",\"user_record_manager\":\"0\",\"ChineseAmtVatFc\":\"贰拾肆元玖角捌分\",\"CntSumFc\":22.92,\"PhidGfiOcode\":\"614210413000001\",\"user_cnt_cb_dept\":\"\",\"user_biddind_sit\":\"\",\"user_is_bm\":\"\",\"user_text1\":\"\",\"user_text2\":\"\",\"user_text3\":\"\",\"user_text4\":\"\",\"user_text5\":\"\",\"user_cntno_tx\":\"\",\"user_cntname_tx\":\"\",\"user_cntamt_tx\":\"\",\"user_yqdje_tx\":\"\",\"user_cntwcl_tx\":\"\",\"user_ywlx_tx\":\"\",\"user_jcqf_htlx\":\"\",\"user_c_pctype\":\"\",\"PhidYsfl\":\"11\",\"CurrType\":\"1\",\"PhidThdCmp\":\"\",\"ThdEmp\":\"\",\"ExchRate\":1,\"Zfbl\":1,\"PhidSeater\":\"\",\"PhidParentId\":\"\",\"PhidPe\":\"\",\"CsenEmp\":\"\",\"PhidWbs\":\"\",\"StampsControl\":\"\",\"PhidStampsitem\":\"\",\"RecordStat\":\"0\",\"RecordDt\":\"\",\"Iscb\":\"0\",\"PhidTask\":\"\",\"user_is_seal\":\"\",\"AsrFlg\":\"0\",\"NeedRecord\":\"0\",\"IsFixPriceCon\":\"0\",\"IsAmtCon\":\"0\",\"ToSeat\":\"0\",\"StampsFlg\":\"0\",\"IsCntChild\":\"0\",\"IsPayFix\":\"0\",\"key\":\"\"}}}";
    private static final String salesContractCntdgridDataStr = "[{\"row\":{\"PhId\":\"\",\"Lineid\":1,\"PPhId\":\"\",\"ItemNo\":\"1\",\"ItemName\":\"测试合同清单1\",\"PhidBoq\":\"\",\"PhidBoq_EXName\":\"\",\"PhidBoqD\":\"\",\"PhidActid\":\"\",\"PhidActid_EXName\":\"\",\"Spec\":\"\",\"Unit\":\"360210603000011\",\"Unit_EXName\":\"元\",\"PhidItemId\":\"\",\"PhidItemId_EXName\":\"\",\"Qty\":0.917,\"Prc\":12,\"PrcVat\":13.08,\"PrcFc\":12,\"PrcVatFc\":13.08,\"Amt\":11,\"AmtVat\":11.99,\"AmtFc\":11,\"AmtVatFc\":11.99,\"TaxRate\":0.09,\"TaxAmt\":0.99,\"TimeType\":\"\",\"PhidWbs\":\"\",\"PhidWbs_EXName\":\"\",\"PhidCbs\":\"\",\"PhidCbs_EXName\":\"\",\"PhidProjType\":\"\",\"PhidProjType_EXName\":\"\",\"Character\":\"\",\"Demand\":\"\",\"PhidZbCnt\":\"\",\"PhidZbCnt_EXName\":\"\",\"FzQty\":0,\"QtyOri\":0,\"PrcOri\":0,\"PrcOriVat\":0,\"PrcOriFc\":0,\"PrcOriVatFc\":0,\"OriAmtFc\":0,\"OriAmtVatFc\":0,\"OriAmt\":0,\"OriAmtVat\":0,\"PhidSourceMId\":\"\",\"PhidSourceId\":\"\",\"ItemResource\":\"freeadd\",\"Remarks\":\"\",\"NgRecordVer\":0,\"NGWriteSource\":0,\"Creator\":\"\",\"Editor\":\"\",\"CurOrgId\":\"\",\"LevelId\":\"0\",\"PhidFbfw\":\"\",\"PhidFbfw_EXName\":\"\",\"PhidPc\":\"823000000000019\",\"OperFlg\":\"cnt\",\"PhidCntChg\":\"\",\"ImpInfo\":\"\",\"RestQty\":0,\"RestAmtVat\":0,\"RestAmtVatFc\":0,\"RestAmt\":0,\"RestAmtFc\":0,\"ControlQty\":0,\"ControlAmtVat\":0,\"ControlAmtVatFc\":0,\"ControlAmt\":0,\"ControlAmtFc\":0,\"AuxItems1\":\"\",\"AuxItems3\":\"\",\"AuxItems2\":\"\",\"PhidItemdata\":\"\",\"PhidResBs\":\"\",\"ResPropertys\":\"\",\"CurrType\":\"1\",\"ExchRate\":1,\"Days\":0,\"PhidPc_EXName\":\"上海奥莱德机房改造项目(XE240030)\",\"PhidAssetType\":\"\",\"PhidYsfl\":\"\",\"PhidAssetType_EXName\":\"\",\"MustInputCol\":\"\",\"jcqd\":\"\",\"PhidAsset\":\"\",\"IsFarmProduce\":0,\"VendorPrc\":\"\",\"MonthPrcFc\":0,\"MonthPrcVatFc\":0,\"MonthPrc\":0,\"MonthPrcVat\":0,\"OriMonthPrcFc\":0,\"OriMonthPrcVatFc\":0,\"OriMonthPrc\":0,\"OriMonthPrcVat\":0,\"CompStartDt\":0,\"OriCompStartDt\":0,\"Months\":0,\"OriMonths\":0,\"OriMonthsAmt\":0,\"OriMonthsAmtVat\":0,\"OriMonthsAmtFc\":0,\"OriMonthsAmtVatFc\":0,\"MonthsAmt\":0,\"MonthsAmtVat\":0,\"MonthsAmtFc\":0,\"MonthsAmtVatFc\":0,\"MonthsTaxAmt\":0,\"MonthsTaxAmtFc\":0,\"OriMonthsTaxAmtFc\":0,\"OriMonthsTaxAmt\":0,\"ChangePaydDiffAmtVatFc\":0,\"ChangePaydDiffAmtVat\":0,\"ChangePaydDiffAmt\":0,\"ChangePaydDiffAmtFc\":0,\"PhidNonmsunit\":\"\",\"OutSource\":\"\",\"OutSourceId\":\"\",\"OutSourceCode\":\"\",\"ResMasterData\":\"\",\"ItemDataNo\":\"\",\"BoqCode\":\"\",\"NonMsunit\":\"\",\"Area\":0,\"UmConvAm\":0,\"Weight\":\"\",\"Vol\":\"\",\"CBSAmt\":0,\"CBSAmtVat\":0,\"CBSBalance\":0,\"CBSQty\":0,\"CBSRestQty\":0,\"CBSCntSumAmt\":0,\"CBSBalanceVat\":0,\"CBSCntTypeBalance\":0,\"IMPSourceTbl\":\"\",\"ListModelNo\":\"\",\"BoqLevelName\":\"\",\"ResOtherName\":\"\",\"ResDescript\":\"\",\"CurrType_Name\":\"人民币\",\"ResourceName\":\"\",\"PhidFeeType\":\"\",\"PhidFeeType_EXName\":\"\",\"MBillType\":\"\",\"Cglx\":\"\",\"AssetProp\":\"\",\"AssetCode\":\"\",\"AssetName\":\"\",\"XYCntAmt\":0,\"TotalSumUnVat\":0,\"SumTaxrate\":0,\"RefQty\":0,\"RefAmtVatFc\":0,\"PlanPrc\":0,\"PhidResBs_EXCode\":\"\",\"PhidResBs_EXName\":\"\",\"user_lwgys_tx_name\":\"\",\"user_lwgys_tx\":\"\",\"key\":null}}]";

    private static final String cntitemparamgridStr = "[{\"row\":{\"PhId\":\"\",\"PhidCnt\":\"\",\"PhidChg\":\"\",\"PhidRelItem\":\"\",\"PhidItem\":\"\",\"PhidItem_EXName\":\"\",\"PhidItemNew\":\"\",\"Name\":\"\",\"NameNew\":\"\",\"Content\":\"\",\"ContentNew\":\"\",\"OperFlg\":\"\",\"Creator\":\"\",\"Editor\":\"\",\"CurOrgId\":\"\",\"user_bh\":\"1\",\"user_sktj\":\"2\",\"user_yjwcsj\":\"\",\"user_xskje\":0,\"user_skbl\":\"\",\"key\":null}}]";
    /**
     * 以下为销售合同变更需要的formData
     */
    private static final String changeSalesContractMstformDataStr = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"BillNo\":\"20250522-0001\",\"Title\":\"测试销售合同变更25022201\",\"BillDt\":\"2025-05-22\",\"PhidCnt\":\"823000000000014\",\"CntTitle\":\"测试合同25022201\",\"PhidCntType\":\"315211117000001\",\"user_bglx\":\"1\",\"PhidPc\":\"823000000000019\",\"PhidOCode\":\"614210413000001\",\"RecCompName\":\"823000000000001\",\"SenCompName\":\"614210413000001\",\"CntSumAmtOld\":24.98,\"RestPriceAvt\":1255.98,\"PayName\":\"\",\"CntRemarks\":\"\",\"OriCntTitle\":\"测试合同25022201\",\"PhidChgType\":\"\",\"OriPhidDept\":\"0\",\"PhidDept\":\"0\",\"OriPhidGfiOcode\":\"614210413000001\",\"NewPhidGfiOcode\":\"614210413000001\",\"CntSumAmtOldBb\":24.98,\"AmtVatFc\":1231,\"ChSumAmtVat\":1231,\"ChSumAmtVatFc\":1231,\"PrintCount\":\"\",\"PayNameOld\":\"\",\"IsFillSettle\":\"\",\"Remarks\":\"\",\"Cycle\":\"\",\"OriCsenEmp\":\"\",\"CurrType\":\"1\",\"ExchRate\":1,\"ZfblNew\":1,\"PhidSeater\":\"\",\"AmtVat\":1231,\"ChgCsenEmp\":\"\",\"BRPcNo\":\"XE240030\",\"BRCntNo\":\"test25022201\",\"InvoiceCmpS\":\"614210413000001\",\"InvoiceCmpN\":\"614210413000001\",\"InvoiceSenOld\":\"823000000000001\",\"InvoiceSenNow\":\"823000000000001\",\"InvType\":\"0\",\"Creator\":\"315211029000006\",\"NgInsertDt\":\"2025-05-22 17:19:37\",\"ListFilterVal\":\"\",\"QueryField1Val\":\"\",\"QueryField2Val\":\"\",\"UIMultiConfigID\":\"\",\"PhidChkPsn\":\"\",\"CntTemplate\":\"\",\"CntOldTemplate\":\"\",\"PhId\":\"\",\"PhidSchemeId\":\"645210414000004\",\"ImpInfo\":\"\",\"NgRecordVer\":\"\",\"NGWriteSource\":\"\",\"RestPriceAvtBb\":\"\",\"Amt\":\"1129.36\",\"AmtFc\":\"1129.36\",\"PhidSourcemid\":\"\",\"ItemResource\":\"\",\"WfFlg\":\"\",\"DaFlg\":\"\",\"ChkDt\":\"\",\"ChkFlg\":\"0\",\"CntOrgAmtVatFc\":24.98,\"CntOrgAmtVat\":24.98,\"LevelCode\":\"\",\"BillType\":\"1\",\"UserType\":\"\",\"IsPayChange\":\"\",\"PhidPay\":\"\",\"PhidPayId\":\"\",\"PhidKg\":\"\",\"PhidOldKg\":\"\",\"PointId\":\"\",\"PhidYsfl\":\"11\",\"SeperateType\":\"0\",\"user_ori_vat_amt_fc\":\"\",\"user_changed_vat_amt_fc\":\"\",\"user_po_orderno\":\"\",\"user_old_start_date\":\"\",\"user_change_start_date\":\"\",\"user_po_orderno_new\":\"\",\"user_realori_vat_amt_fc\":\"\",\"user_start_date\":\"\",\"user_old_end_date\":\"\",\"user_change_end_date\":\"\",\"user_old_gq\":\"\",\"user_change_gq\":\"\",\"user_sen_comp\":\"614210413000001\",\"user_amt_exc_tax\":0,\"user_cnt_cb_dept\":\"\",\"user_biddind_sit\":\"\",\"user_is_bm\":\"\",\"user_cnt_cb_dept_old\":\"\",\"user_biddind_sit_old\":\"\",\"user_is_bm_old\":\"\",\"user_manage_mode\":\"\",\"user_c_pctype\":\"\",\"user_c_qd_dt_old\":\"\",\"user_c_qd_dt_chn\":\"\",\"user_c_old_reccomp\":\"823000000000001\",\"user_c_chg_reccomp\":\"823000000000001\",\"OriPhidPm\":\"0\",\"PhidPm\":\"0\",\"OriPhidPe\":\"0\",\"PhidPe\":\"0\",\"OriPhidCm\":\"0\",\"PhidCm\":\"0\",\"OriCntRemarks\":\"\",\"PhidTask\":\"\",\"ToSeat\":\"0\",\"AsrFlg\":\"0\",\"user_is_seal\":\"\",\"key\":\"\"}}}";
    private static final String changeSalesContractCntdgridDataStr = "[{\"row\":{\"PhId\":\"\",\"PPhId\":\"\",\"Lineid\":1,\"ItemNo\":\"1\",\"ItemName\":\"测试合同清单1\",\"PhidBoq\":\"\",\"PhidBoq_EXName\":\"\",\"PhidBoqD\":\"\",\"PhidActId\":\"\",\"PhidActId_EXName\":\"\",\"Unit\":\"360210603000011\",\"Unit_EXName\":\"元\",\"PhidItemId\":\"\",\"PhidItemId_EXName\":\"\",\"PhidWbs\":\"\",\"PhidWbs_EXName\":\"\",\"PhidWbsNew\":\"\",\"PhidWbsNew_EXName\":\"\",\"PhidCbs\":\"\",\"PhidCbs_EXName\":\"\",\"PhidCbsNew\":\"\",\"PhidCbsNew_EXName\":\"\",\"PhidProjType\":\"\",\"PhidProjType_EXName\":\"\",\"PhidProjTypeNew\":\"\",\"PhidProjTypeNew_EXName\":\"\",\"Character\":\"\",\"Demand\":\"\",\"PhidCnt\":\"\",\"PhidCntD\":\"\",\"PhidZbCnt\":\"\",\"PhidZbCnt_EXName\":\"\",\"SpecOld\":\"\",\"SpecNew\":\"\",\"FzQty\":0,\"FzQtyOld\":0,\"QtyOld\":0,\"QtyChg\":1.001,\"QtyNew\":1.001,\"PrcOld\":0,\"PrcOldFc\":0,\"PrcOldVat\":0,\"PrcOldVatFc\":0,\"PrcChg\":0,\"PrcChgFc\":0,\"PrcChgVat\":0,\"PrcChgVatFc\":0,\"PrcNew\":1128.44,\"PrcNewFc\":1128.44,\"PrcNewVat\":1230,\"PrcNewVatFc\":1230,\"AmtOld\":0,\"AmtOldFc\":0,\"AmtOldVat\":0,\"AmtOldVatFc\":0,\"AmtChg\":0,\"AmtChgFc\":0,\"AmtChgVat\":0,\"AmtChgVatFc\":0,\"AmtNew\":1129.36,\"AmtNewFc\":1129.36,\"AmtNewVat\":1231,\"AmtNewVatFc\":1231,\"TaxrateOri\":0,\"TimeType\":\"\",\"TaxrateChg\":0,\"Taxrate\":0.09,\"TaxamtOri\":0,\"TaxamtChg\":0,\"Taxamt\":101.64,\"Addtype\":\"0\",\"ItemResource\":\"freeadd\",\"NgRecordVer\":0,\"NGWriteSource\":0,\"Creator\":\"\",\"Editor\":\"\",\"CurOrgId\":\"\",\"Remarks\":\"\",\"RemarksNew\":\"\",\"PhidFbfw\":\"\",\"PhidFbfw_EXName\":\"\",\"PhidFbfwNew\":\"\",\"PhidFbfwNew_EXName\":\"\",\"LevelId\":\"0\",\"PhidSourceMId\":\"\",\"PhidSourceId\":\"\",\"ImpInfo\":\"\",\"RestQty\":0,\"RestAmtVat\":0,\"RestAmtVatFc\":0,\"RestAmt\":0,\"RestAmtFc\":0,\"ControlQty\":0,\"ControlAmtVat\":0,\"ControlAmtVatFc\":0,\"ControlAmt\":0,\"ControlAmtFc\":0,\"AuxItems1\":\"\",\"AuxItems3\":\"\",\"AuxItems2\":\"\",\"PhidItemdata\":\"\",\"PhidResBs\":\"\",\"ResPropertys\":\"\",\"CurrType\":\"1\",\"ExchRate\":1,\"AsrFlg\":\"\",\"PhidPc\":\"823000000000019\",\"PhidPc_EXName\":\"上海奥莱德机房改造项目(XE240030)\",\"PhidFeeType\":\"\",\"PointId\":\"\",\"Days\":0,\"OldDays\":0,\"PhidAssetType\":\"\",\"PhidAssetType_EXName\":\"\",\"jcqd\":\"\",\"PhidAsset\":\"\",\"IsFarmProduce\":0,\"RefQty\":0,\"RefAmtVatFc\":0,\"PlanPrc\":0,\"MonthPrcFcNew\":0,\"MonthPrcVatFcNew\":0,\"MonthPrcNew\":0,\"MonthPrcVatNew\":0,\"OriMonthPrcFc\":0,\"OriMonthPrcVatFc\":0,\"OriMonthPrc\":0,\"OriMonthPrcVat\":0,\"CompStartDtNew\":0,\"OriCompStartDt\":0,\"MonthsNew\":0,\"OriMonths\":0,\"OriMonthsAmt\":0,\"OriMonthsAmtVat\":0,\"OriMonthsAmtFc\":0,\"OriMonthsAmtVatFc\":0,\"MonthsAmtNew\":0,\"MonthsAmtVatNew\":0,\"MonthsAmtFcNew\":0,\"MonthsAmtVatFcNew\":0,\"MonthsTaxAmtNew\":0,\"MonthsTaxAmtFcNew\":0,\"OriMonthsTaxAmtFc\":0,\"OriMonthsTaxAmt\":0,\"PhidCntType\":\"\",\"ChangePaydDiffAmtVatFc\":0,\"ChangePaydDiffAmtVat\":0,\"ChangePaydDiffAmt\":0,\"ChangePaydDiffAmtFc\":0,\"OriChangePaydDiffAmtVatFc\":0,\"OriChangePaydDiffAmtVat\":0,\"OriChangePaydDiffAmt\":0,\"OriChangePaydDiffAmtFc\":0,\"QtyPayd\":0,\"AmtPaydFc\":0,\"AmtPaydVatFc\":0,\"AmtPaydVat\":0,\"AmtPayd\":0,\"PhidSettle\":\"\",\"IsFillSettle\":\"\",\"MonthPrcChg\":0,\"MonthPrcChgVat\":0,\"MonthPrcChgFc\":0,\"MonthPrcChgVatFc\":0,\"MonthsAmtChgFc\":0,\"MonthsAmtChgVatFc\":0,\"MonthsAmtChgVat\":0,\"MonthsAmtChg\":0,\"PhidNonmsunit\":\"\",\"PhidNonmsunitOld\":\"\",\"OutSource\":\"\",\"OutSourceId\":\"\",\"OutSourceCode\":\"\",\"ResMasterData\":\"\",\"ItemDataNo\":\"\",\"BoqCode\":\"\",\"NonMsunit\":\"\",\"Area\":\"\",\"Weight\":\"\",\"Vol\":\"\",\"UmConvAm\":0,\"CBSAmt\":0,\"CBSAmtVat\":0,\"CBSBalance\":0,\"CBSBalanceVat\":0,\"CBSQty\":0,\"CBSRestQty\":0,\"CBSCntSumAmt\":0,\"CBSCntTypeBalance\":0,\"IMPSourceTbl\":\"\",\"ResOtherName\":\"\",\"ResDescript\":\"\",\"CurrType_Name\":\"人民币\",\"Guid\":\"\",\"ResourceName\":\"\",\"PhidFeeType_EXName\":\"\",\"MBillType\":\"1\",\"AssetProp\":\"\",\"AssetCode\":\"\",\"AssetName\":\"\",\"XYCntAmt\":0,\"OldXYCntAmt\":0,\"NewXYCntAmt\":0,\"OldXYCntUnVatAmt\":0,\"NewXYCntUnVatAmt\":0,\"OldXYCntTaxrate\":0,\"NewXYCntTaxrate\":0,\"PhidCntType_EXName\":\"\",\"PhidResBs_EXCode\":\"\",\"PhidResBs_EXName\":\"\",\"user_chg_prc\":1128.44,\"user_chg_vat_fc\":1230,\"user_chg_amt_fc\":1129.36,\"user_chg_amt_vat_fc\":1231,\"key\":null}}]";

    /**
     * 以下为合同清单对应关系需要的formData
     */
    private static final String contractCorrespondMstformStr = "{\"form\":{\"key\":\"phid\",\"newRow\":{\"fillpsn\":\"315211026000006\",\"u__id\":\"testId25022801\",\"u_bjdzt\":\"0\",\"u_bjrq\":\"2025-05-28\",\"u_bjyxq\":\"1\",\"u_cjsj\":\"2025-05-28\",\"u_fbsm\":\"非标说明\",\"u_fkfs\":\"付款方式\",\"u_fzrbm\":\"负责人所在部门\",\"u_hq\":\"2\",\"u_hth\":\"测试合同号25022801\",\"u_jhfs\":\"交货方式\",\"u_km\":\"823000000000001\",\"u_sfzfbjd\":\"0\",\"u_sj\":\"商机\",\"u_sjbjry\":\"实际报价人员\",\"u_sr\":\"1\",\"u_sxrq\":\"2025-05-28\",\"u_zbq\":\"质保期\",\"u_zfyy\":\"作废原因\",\"code\":\"\",\"ocode\":\"614210413000001\",\"phid\":\"\",\"is_wf\":\"\",\"ischeck\":\"\",\"checkpsn\":\"\",\"blobdocid\":\"\",\"tr_date\":\"\",\"voucher_flag\":\"\",\"tr_num\":\"\",\"tr_type\":\"\",\"da_flg\":\"\",\"asr_flg\":\"\",\"bill_no\":\"\",\"bill_dt\":\"2025-05-28\",\"s_task_flg\":\"\",\"ng_record_ver\":\"\",\"phid_schemeid\":\"\",\"imp_info\":\"\",\"key\":\"\"}}}";
    private static final String pFormHtgxDStr = "[{\"row\":{\"u_htqd\":\"合同清单1\",\"u__id\":\"合同清单1-id\",\"u_cpmc\":\"合同清单1-产品名称\",\"u_zkdxj\":\"合同清单1-总折扣小计\",\"u_ewzk\":\"合同清单1-额外折扣\",\"u_sl\":\"1\",\"u_ph\":\"合同清单1-品牌\",\"u_czglkh\":\"合同清单1-查找关联客户\",\"u_dw\":\"合同清单1-单位\",\"u_cpkh\":\"合同清单1-产品科号\",\"u_bjdbh\":\"合同清单1-报价单编号\",\"u_bjdmxbm\":\"合同清单1-报价单明细编码\",\"u_cpbh\":\"合同清单1-产品编号\",\"u_bz\":\"合同清单1-备注\",\"u_cpbs\":\"合同清单1-产品标识\",\"u_cpgg\":\"合同清单1-产品规格\",\"u_cpsbh\":\"合同清单1-产品识别号\",\"asr_guid\":\"\",\"code\":\"\",\"creator\":\"\",\"cur_orgid\":\"\",\"editor\":\"\",\"imp_info\":\"\",\"lineid\":0,\"m_code\":\"\",\"ng_insert_dt\":null,\"ng_orgid_original\":\"\",\"ng_phid_bp\":\"\",\"ng_phid_cu\":\"\",\"ng_phid_org\":\"\",\"ng_phid_original\":\"\",\"ng_phid_ui_scheme\":\"\",\"ng_record_ver\":0,\"ng_sd_search_key\":\"\",\"ng_share_sign\":0,\"ng_sv_search_key\":\"\",\"ng_update_dt\":null,\"ng_write_source\":0,\"phid\":\"\",\"rel_key1\":\"\",\"itemid\":\"\",\"itemno\":\"\",\"phid_itemdata\":\"\",\"phid_resbs\":\"\",\"res_propertys\":\"\",\"res_masterdata\":\"\",\"s_groupfield\":\"\",\"s_tree_id\":\"\",\"s_tree_pid\":\"\",\"key\":null}}]";

    /**
     * 以下为销售合同收款需要的formData
     */
    private static final String TheRefundRequestformDataStr = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"BillNo\":\"20250604-0004\",\"Title\":\"测试\",\"BillDt\":\"2025-06-04\",\"PhidCnt\":\"823000000000014\",\"CntTitle\":\"测试合同25022201\",\"Paytype\":\"2\",\"PhidPc\":\"823000000000019\",\"PhidRecComp\":\"823000000000001\",\"PhidSenComp\":\"614210413000001\",\"PhidBankId\":\"\",\"BankNo\":\"\",\"ShouldAmtVatFc\":\"\",\"PayApplyAmtVatFc\":0,\"AppAmtVatFc\":100,\"ActAmtVatFc\":100,\"SumAll\":100,\"user_rest_dec\":\"\",\"Remarks\":\"\",\"PhidOcode\":\"614210413000001\",\"PhidTrOcode\":\"614210413000001\",\"user_should_rec_amt\":\"\",\"user_apply_js_amt\":\"\",\"Payway\":\"\",\"user_cnt_amt\":\"\",\"user_rec_js_amt\":\"\",\"user_rec_js_rate\":\"\",\"user_unrec_js_amt\":\"\",\"user_unrec_js_rate\":\"\",\"PhidDept\":\"0\",\"PrintCount\":\"\",\"CurrType\":\"1\",\"ExchRate\":1,\"ShouldAmtVat\":\"\",\"PayApplyAmtVat\":0,\"AppAmtVat\":100,\"ActAmtVat\":100,\"AuxName1\":\"\",\"AuxName2\":\"\",\"AuxName3\":\"\",\"Zfbl\":1,\"BRPcNo\":\"XE240030\",\"BRCntNo\":\"test25022201\",\"ListFilterVal\":\"\",\"QueryField1Val\":\"\",\"QueryField2Val\":\"\",\"UIMultiConfigID\":\"\",\"BillType\":\"1\",\"IsAllot\":\"1\",\"PhidBal\":\"\",\"PhidChkpsn\":\"\",\"PhidSchemeId\":\"645210414000007\",\"ImpInfo\":\"\",\"BackFillAmt\":\"\",\"AppAmt\":\"0\",\"AppAmtFc\":\"0\",\"PayApplyAmt\":\"0\",\"PayApplyAmtFc\":\"0\",\"ActAmt\":\"0\",\"ActAmtFc\":\"0\",\"DaFlg\":\"\",\"WfFlg\":\"\",\"ChkFlg\":\"0\",\"PhidSourcemid\":\"\",\"ItemResource\":\"\",\"PhId\":\"\",\"NgRecordVer\":\"\",\"NGWriteSource\":\"\",\"CntSumVatFc\":\"24.98\",\"SumNotAll\":\"0\",\"AuxItems1\":\"\",\"AuxItems2\":\"\",\"AuxItems3\":\"\",\"TrFlg\":\"0\",\"PointId\":\"\",\"IsToPlan\":\"\",\"Creator\":\"315211029000006\",\"NgInsertDt\":\"2025-06-04 17:02:12\",\"user_rgf\":\"\",\"user_manage_mode\":\"\",\"PhidCntType\":\"315211117000001\",\"user_actcom_amt\":\"\",\"user_pay_name\":\"\",\"user_ljkp\":\"\",\"user_c_pctype\":\"\",\"PayDt\":\"\",\"BillTime\":\"\",\"FinPsn\":\"\",\"ShouldPercent\":\"\",\"PayPurpose\":\"\",\"PhidTask\":\"\",\"AsrFlg\":\"0\",\"FinMsgFlg\":\"0\",\"key\":\"\"}}}";
    private static final String TheRefundRequestdgridDataStr = "[{\"row\":{\"PhId\":\"\",\"Pphid\":\"\",\"Lineid\":1,\"Type\":\"5\",\"Posotion\":\"0\",\"Amt\":100,\"AmtVat\":100,\"AmtFc\":100,\"AmtVatFc\":100,\"PayApplyAmt\":0,\"PayApplyAmtVat\":0,\"PayApplyAmtFc\":0,\"PayApplyAmtVatFc\":0,\"PhidPc\":\"\",\"PhidPc_EXName\":\"\",\"Zfbl\":0,\"TotolZfbl\":0,\"PhidCountAge\":\"\",\"PhidCountAge_EXName\":\"\",\"CountAgeDt\":null,\"Taxrate\":0,\"Taxamt\":0,\"PhidItem\":\"\",\"PayPropty\":\"0\",\"GhDt\":null,\"PhidSchemeId\":\"\",\"ImpInfo\":\"\",\"PhidSourcemId\":\"\",\"PhidSourceId\":\"\",\"NgRecordVer\":0,\"NGWriteSource\":0,\"Creator\":\"\",\"Editor\":\"\",\"CurOrgId\":\"\",\"RestAmtVat\":0,\"RestAmtVatFc\":0,\"RestAmt\":0,\"RestAmtFc\":0,\"ControlAmtVat\":0,\"ControlAmtVatFc\":0,\"ControlAmt\":0,\"ControlAmtFc\":0,\"CurrType\":\"1\",\"ExchRate\":1,\"PhidCbs\":\"\",\"PhidCbs_EXName\":\"\",\"ItemResource\":\"\",\"StartDescAmtFc\":0,\"StartDescAmt\":0,\"DescCount\":0,\"Remarks\":\"\",\"StopStat\":\"\",\"BillAmtVatFc\":0,\"PayAmtVatFc\":0,\"TotolAmtVatFc\":100,\"TotolAmt\":0,\"Source\":\"\",\"PhidItem_Name\":\"\",\"IMPSourceTbl\":\"\",\"CurrType_Name\":\"人民币\",\"TotalParamAmt\":0,\"TotalParamAmtAndThis\":100,\"ResourceName\":\"\",\"PayBaseType\":\"\",\"CntControlAmt\":\"\",\"BalPercent\":\"\",\"user_acc_age\":0,\"user_should_rec_date\":null,\"user_phid_paydetail_zc_name\":\"\",\"user_phid_paydetail_zc\":\"\",\"key\":null}}]";

    @Override
    public I8ReturnModel saveSalesContract(SalesContractModel data) {
        uipLog.info("saveSalesContract","调用销售合同信息时的传入参数",JSONObject.toJSONString(data));
        try {

            // 先生成项目信息
            HashMap<String, Object> projInfo = new HashMap<>();
            List<Map<String, Object>> list = jdbcTemplate.queryForList("select * from project_table where bill_flg=1 and pc_no = ? ", data.getBillNo());
            String phidOcode = "614210413000001";
            if (list.isEmpty()) {//新增
                projInfo.put("BillNo", data.getBillNo());
                projInfo.put("PcNo", data.getBillNo());
                projInfo.put("ProjectName", data.getBillName());
                projInfo.put("PhidCountry", "1");
                projInfo.put("PhidOcode", phidOcode);
                projInfo.put("PhIdType", "869210512000001");
//                mapInfo.put("BillDt", StringUtils.isNotEmpty(projectDTO.getBillDt()) ? projectDTO.getBillDt() : TimeUtils.getDateStr("yyyy-MM-dd"));
                projInfo.put("user_ywbk", data.getUserCrmYwbk());
                projInfo.put("user_from", "CRM");

                List<NameValuePair> projParameters = new ArrayList<>();
                projParameters.add(new BasicNameValuePair("dmMain", entityConverter.SetFieldForm(dmMain, projInfo)));
                projParameters.add(new BasicNameValuePair("dmCorrect", "{\"table\":{\"key\":\"PhId\",\"newRow\":[{\"row\":{\"PhId\":\"\",\"Code\":\"01\",\"Pc\":\"\",\"TypeCode\":1,\"IsYsbreak\":\"\",\"NgRecordVer\":\"\",\"PcId\":\"\",\"PhidBsYs\":\"315211101000001\",\"PhidBsYs_EXName\":\"标前预算\",\"PhidBsYs_EXName_Flag\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"\",\"Code\":\"02\",\"Pc\":\"\",\"TypeCode\":2,\"IsYsbreak\":\"\",\"NgRecordVer\":\"\",\"PcId\":\"\",\"PhidBsYs\":\"11\",\"PhidBsYs_EXName\":\"中标预算\",\"PhidBsYs_EXName_Flag\":\"1\",\"key\":null}},{\"row\":{\"PhId\":\"\",\"Code\":\"06\",\"Pc\":\"\",\"TypeCode\":3,\"IsYsbreak\":\"\",\"NgRecordVer\":\"\",\"PcId\":\"\",\"PhidBsYs\":\"101\",\"PhidBsYs_EXName\":\"施工图预算\",\"PhidBsYs_EXName_Flag\":\"1\",\"key\":null}},{\"row\":{\"PhId\":\"\",\"Code\":\"04\",\"Pc\":\"\",\"TypeCode\":4,\"IsYsbreak\":\"\",\"NgRecordVer\":\"\",\"PcId\":\"\",\"PhidBsYs\":\"14\",\"PhidBsYs_EXName\":\"目标成本\",\"PhidBsYs_EXName_Flag\":\"1\",\"key\":null}}]},\"isChanged\":true}"));
                projParameters.add(new BasicNameValuePair("dmEmployee", "{\"table\":{\"key\":\"PhId\"}}"));
                projParameters.add(new BasicNameValuePair("bustype", "ProjectTable"));
                projParameters.add(new BasicNameValuePair("dmPcmap", "{\"table\":{\"key\":\"PhId\"}}"));
                projParameters.add(new BasicNameValuePair("project_table_i8cinneracc", "{\"tablename\":\"project_table_i8cinneracc\",\"data\":{\"table\":{\"key\":\"phid\"}}}"));
                projParameters.add(new BasicNameValuePair("project_table_cjcomp", "{\"table\":{\"key\":\"PhId\"}}"));
                I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/PMS/PC/ProjectTable/save", projParameters);
                uipLog.info("project_table", "CRM传入合同保存项目信息", "参数：" + projParameters, "i8返回：" + i8ReturnModel);
                if(!i8ReturnModel.getIsOk()){
                    uipLog.error("saveSalesContract", "CRM传入合同保存项目信息失败", "参数：" + projParameters, "i8返回：" + i8ReturnModel);
                }
            } else {//更新
                LambdaUpdateWrapper<ProjectTable> projectWrapper = new LambdaUpdateWrapper<>();
                projectWrapper.eq(ProjectTable::getPc_no, data.getBillNo())
                        .eq(ProjectTable::getBill_flg,"1")
                        .set(ProjectTable::getProject_name, data.getBillName())
                        .set(ProjectTable::getUser_ywbk, data.getUserCrmYwbk())
                        .set(ProjectTable::getNg_update_dt, TimeUtils.getDateStr("yyyy-MM-dd"));
                projectTableMapper.update(null, projectWrapper);
                uipLog.info("saveSalesContract", "CRM传入合同更新项目信息成功","更新项目编号：" +data.getBillNo());
            }


            LambdaQueryWrapper<ProjectTable> queryProjectWrapper = new LambdaQueryWrapper<>();
            queryProjectWrapper.eq(ProjectTable::getPc_no, data.getBillNo());
            List<ProjectTable> projectTableList = projectTableService.list(queryProjectWrapper);
            if (projectTableList.isEmpty()) {
                throw new RuntimeException("匹配项目信息失败");
            }
            ProjectTable projectTable = projectTableList.get(0);

            LambdaQueryWrapper<Pcm3CntM> queryPcmMWrapper = new LambdaQueryWrapper<>();
            queryPcmMWrapper.eq(Pcm3CntM::getBillNo, data.getBillNo());
            List<Pcm3CntM> pcm3CntMList = pcm3CntMService.list(queryPcmMWrapper);
            if (pcm3CntMList.isEmpty()) {
                uipLog.info("saveSalesContract","新增销售合同信息",JSONObject.toJSONString(data));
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

                String salesContractCntdgridData = "{ \"table\": { \"key\": \"PhId\" } }";
                if (null != data.getSalesContractDetails()) {
                    List<SalesContractModel.DetailList> salesContractDetails = data.getSalesContractDetails();
                    int lineId = 1;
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
                    salesContractCntdgridData = I8Converter.SetTableRow(salesContractCntdgridDataStr, detailInfoList);
                }
                String recPlanCntdgridData = "{ \"table\": { \"key\": \"PhId\" } }";
                if (null != data.getRecPlanDetails()) {
                    List<SalesContractModel.RecPlanList> recPlanDetails = data.getRecPlanDetails();
                    int recPlanLineId = 1;
                    ArrayList<HashMap<String, Object>> recPlanList = new ArrayList<>();
                    for (SalesContractModel.RecPlanList recPlan :recPlanDetails) {
                        HashMap<String, Object> recPlanInfo = new HashMap<>();
                        recPlanInfo.put("Lineid", recPlanLineId);
                        recPlanInfo.put("user_yjwcsj", recPlan.getUserYjwcsj());
                        recPlanInfo.put("user_bh", recPlan.getUserBh());
                        recPlanInfo.put("user_sktj", recPlan.getUserSktj());
                        recPlanInfo.put("user_skbl", recPlan.getUserSkbl());
                        recPlanInfo.put("user_xskje", recPlan.getUserXskje());

                        recPlanList.add(recPlanInfo);
                        recPlanLineId++;
                    }
                    recPlanCntdgridData = I8Converter.SetTableRow(cntitemparamgridStr, recPlanList);
                }
                uipLog.info("saveSalesContract","新增销售合同信息","2");
                urlParameters.add(new BasicNameValuePair("mstformData", salesContractMstformData));
                urlParameters.add(new BasicNameValuePair("cntdgridData", salesContractCntdgridData));
                urlParameters.add(new BasicNameValuePair("cntLeveData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("cntitemparamgridData", recPlanCntdgridData));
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
                uipLog.info("saveSalesContract","调用销售合同信息时的i8传参",JSONObject.toJSONString(urlParameters));
                I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/PMS/PCM/CntM/save", urlParameters);
                if (!i8ReturnModel.getIsOk()) {
                    return i8ReturnModel;
                }
                return I8ResultUtil.success("销售合同新增成功");
            } else {
                //更新逻辑
                List<NameValuePair> queryParameters = new ArrayList<>();
                String phid = pcm3CntMList.get(0).getPhid();
                uipLog.info("saveSalesContract","销售合同修改:id",phid);
                queryParameters.add(new BasicNameValuePair("id", phid));
                I8ReturnModel cntFormRet = i8Request.sendPost("/PMS/PCM/CntM/GetCntMInfoFirst", queryParameters);

                Object retString = cntFormRet.getData();
                ObjectMapper objectMapper = new ObjectMapper();
                JsonNode retTree = objectMapper.readTree(retString.toString());
                JsonNode formStr = objectMapper.readTree(retTree.get("form").textValue());
                JsonNode dataNode = formStr.get("Data");
                String editFormStr = "{ \"form\": { \"key\": \"PhId\", \"modifiedRow\": " + dataNode.toString() + " } }";
                System.out.println(editFormStr);
                uipLog.info("saveSalesContract","销售合同修改editFormStr",editFormStr);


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
                mapInfo.put("key", phid);

                String editContractMstformData = I8Converter.SetField(editFormStr, mapInfo);

                uipLog.info("saveSalesContract","销售合同修改editContractMstformData",editContractMstformData);

                String salesContractCntdgridData = "{ \"table\": { \"key\": \"PhId\" } }";
                if (null != data.getSalesContractDetails()) {
                    List<SalesContractModel.DetailList> salesContractDetails = data.getSalesContractDetails();
                    int lineId = 1;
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
                    salesContractCntdgridData = I8Converter.SetTableRow(salesContractCntdgridDataStr, detailInfoList);
                }
                String recPlanCntdgridData = "{ \"table\": { \"key\": \"PhId\" } }";
                if (null != data.getRecPlanDetails()) {
                    List<SalesContractModel.RecPlanList> recPlanDetails = data.getRecPlanDetails();
                    ArrayList<HashMap<String, Object>> recPlanList = new ArrayList<>();
                    for (SalesContractModel.RecPlanList recPlan :recPlanDetails) {
                        HashMap<String, Object> recPlanInfo = new HashMap<>();
                        recPlanInfo.put("user_yjwcsj", recPlan.getUserYjwcsj());
                        recPlanInfo.put("user_bh", recPlan.getUserBh());
                        recPlanInfo.put("user_sktj", recPlan.getUserSktj());
                        recPlanInfo.put("user_skbl", recPlan.getUserSkbl());
                        recPlanInfo.put("user_xskje", recPlan.getUserXskje());

                        recPlanList.add(recPlanInfo);
                    }
                    recPlanCntdgridData = I8Converter.SetTableRow(cntitemparamgridStr, recPlanList);
                }
                uipLog.info("saveSalesContract","销售合同修改","4");
                urlParameters.add(new BasicNameValuePair("mstformData", editContractMstformData));
                urlParameters.add(new BasicNameValuePair("cntdgridData", salesContractCntdgridData));
                urlParameters.add(new BasicNameValuePair("cntLeveData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("cntitemparamgridData", recPlanCntdgridData));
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
                uipLog.info("saveSalesContract","调用更新销售合同信息时的i8传参: {}", JSONObject.toJSONString(urlParameters));
                I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/PMS/PCM/CntM/save", urlParameters);
                if (!i8ReturnModel.getIsOk()) {
                    return i8ReturnModel;
                }

                return I8ResultUtil.success("销售合同更新成功");

            }
        } catch (Exception e) {
            return I8ResultUtil.error(e.getMessage());
        }
    }

    @Override
    public I8ReturnModel changeSalesContract(SalesContractChangeModel data) {
        log.info("调用销售合同变更时的传入参数: {}", JSONObject.toJSONString(data));
        try {
            LambdaQueryWrapper<ProjectTable> queryProjectWrapper = new LambdaQueryWrapper<>();
            queryProjectWrapper.eq(ProjectTable::getPc_no, data.getPhidPc());
            List<ProjectTable> projectTableList = projectTableService.list(queryProjectWrapper);
            if (projectTableList.isEmpty()) {
                throw new RuntimeException("匹配项目信息失败");
            }
            ProjectTable projectTable = projectTableList.get(0);

            LambdaQueryWrapper<Pcm3CntM> queryPcmMWrapper = new LambdaQueryWrapper<>();
            queryPcmMWrapper.eq(Pcm3CntM::getBillNo, data.getBillNo());
            List<Pcm3CntM> list = pcm3CntMService.list(queryPcmMWrapper);
            if (list.isEmpty()) {
                throw new RuntimeException("编号为: " + data.getBillNo() + "的合同信息不存在");
            }
            Pcm3CntM pcm3CntM = list.get(0);

            List<NameValuePair> urlParameters = new ArrayList<>();
            HashMap<String, Object> mapInfo = new HashMap<>();
            mapInfo.put("BillNo", data.getBillNo());
            mapInfo.put("Title", data.getBillName());

            LocalDate currentDate = LocalDate.now();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String formattedDate = currentDate.format(formatter);
            mapInfo.put("BillDt", formattedDate);

            mapInfo.put("PhidCnt", pcm3CntM.getPhid());
            mapInfo.put("CntTitle", pcm3CntM.getTitle());
            mapInfo.put("PhidCntType", pcm3CntM.getCntType());

            mapInfo.put("user_bglx", data.getUserBglx());
            mapInfo.put("PhidPc", projectTable.getPhid());
            mapInfo.put("user_crm_ywbk", data.getUserCrmYwbk());
            mapInfo.put("RecCompName", data.getRecCompName());
            String changeSalesContractMstformData = I8Converter.SetField(changeSalesContractMstformDataStr, mapInfo);

            List<SalesContractChangeModel.ChangeDetailList> salesContractChangeDetails = data.getSalesContractChangeDetails();
            int lineId = 1;
            if (salesContractChangeDetails.isEmpty()) {
                urlParameters.add(new BasicNameValuePair("cntchangedgridData", "{\"table\":{\"key\":\"PhId\"}}"));
            } else {
                ArrayList<HashMap<String, Object>> detailInfoList = new ArrayList<>();
                for (SalesContractChangeModel.ChangeDetailList salesContractChangeDetail : salesContractChangeDetails) {
                    HashMap<String, Object> detailInfo = new HashMap<>();
                    detailInfo.put("Lineid", lineId);
                    detailInfo.put("ItemNo", salesContractChangeDetail.getBillNo());
                    detailInfo.put("ItemName", salesContractChangeDetail.getItemName());
                    detailInfo.put("QtyChg", salesContractChangeDetail.getQtyNew());
                    detailInfo.put("QtyNew", salesContractChangeDetail.getQtyNew());
                    detailInfo.put("PrcNewVat", salesContractChangeDetail.getPrcNewVatFc());
                    detailInfo.put("PrcNewVatFc", salesContractChangeDetail.getPrcNewVatFc());
                    detailInfo.put("user_chg_amt_fc", salesContractChangeDetail.getUserChgAmtVatFc());
                    detailInfo.put("user_chg_amt_vat_fc", salesContractChangeDetail.getUserChgAmtVatFc());
                    detailInfoList.add(detailInfo);
                    lineId++;
                }
                String changeSalesContractCntdgridData = I8Converter.SetTableRow(changeSalesContractCntdgridDataStr, detailInfoList);
                urlParameters.add(new BasicNameValuePair("cntchangedgridData", changeSalesContractCntdgridData));
            }

            urlParameters.add(new BasicNameValuePair("mstformData", changeSalesContractMstformData));
            urlParameters.add(new BasicNameValuePair("cntLeveData", "{\"table\":{\"key\":\"PhId\"}}"));
            urlParameters.add(new BasicNameValuePair("cntptypeparamgridData", "{ \"table\": { \"key\": \"PhId\" } }"));
            urlParameters.add(new BasicNameValuePair("cntdescparamgridData", "{ \"table\": { \"key\": \"PhId\" } }"));
            urlParameters.add(new BasicNameValuePair("cntitemparamgridData", "{ \"table\": { \"key\": \"PhId\" } }"));
            urlParameters.add(new BasicNameValuePair("cntboqbillgridData", "{\"table\":{\"key\":\"PhId\"}}"));
            urlParameters.add(new BasicNameValuePair("cntmodel", "1"));
            urlParameters.add(new BasicNameValuePair("bustype", "CNT_CH1"));
            urlParameters.add(new BasicNameValuePair("imptaskid", ""));
            urlParameters.add(new BasicNameValuePair("attachOutGuid", ""));
            urlParameters.add(new BasicNameValuePair("isContinue", "false"));
            urlParameters.add(new BasicNameValuePair("attchmentGuid", "0"));
            urlParameters.add(new BasicNameValuePair("pcm3_cnt_yy", "{\"tablename\":\"pcm3_cnt_yy\",\"data\":{\"table\":{\"key\":\"phid\"}}}"));
            urlParameters.add(new BasicNameValuePair("ng3_logid", "315211029000006"));

            log.info("调用销售合同变更时的i8传参: {}", JSONObject.toJSONString(urlParameters));
            I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/PMS/PCM/CntChangeM/save", urlParameters);
            if (!i8ReturnModel.getIsOk()) {
                return i8ReturnModel;
            }
            return I8ResultUtil.success("合同信息变更同步成功");
        } catch (Exception e) {
            return I8ResultUtil.error(e.getMessage());
        }
    }

    @Override
    public I8ReturnModel saveContractCorrespond(ContractCorrespondModel data) {
        log.info("传入合同对应关系时的data为: {}", JSONObject.toJSONString(data));
        try {
            LambdaQueryWrapper<PFormHTGX> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(PFormHTGX::getU_id, data.getBillNo());
            List<PFormHTGX> list = pFormHTGXService.list(queryWrapper);
            String compId =  getPhIdHelper.GetPhIdByCode("fg3_enterprise", "user_crm_id", data.getUKm());
            if (list.isEmpty()) {
                //新增
                List<NameValuePair> urlParameters = new ArrayList<>();
                HashMap<String, Object> mapInfo = new HashMap<>();
                mapInfo.put("u__id", data.getBillNo());
                mapInfo.put("u_bjdzt", data.getUBjdzt());
                mapInfo.put("u_bjrq", data.getUBjrq());
                mapInfo.put("u_bjyxq", data.getUBjyxq());
                mapInfo.put("u_cjsj", data.getUCjsj());
                mapInfo.put("u_fbsm", data.getUFbsm());
                mapInfo.put("u_fkfs", data.getUFkfs());
                mapInfo.put("u_fzrbm", data.getUFzrbm());
                mapInfo.put("u_hq", data.getUHq());
                mapInfo.put("u_hth", data.getUHth());
                mapInfo.put("u_jhfs", data.getUJhfs());
                mapInfo.put("u_km", compId);
                mapInfo.put("u_sfzfbjd", data.getUSfzfbjd());
                mapInfo.put("u_sj", data.getUSj());
                mapInfo.put("u_sjbjry", data.getUSjbjry());
                mapInfo.put("u_sr", data.getUSr());
                mapInfo.put("u_sxrq", data.getUSxrq());
                mapInfo.put("u_zbq", data.getUZbq());
                mapInfo.put("u_zfyy", data.getUZfyy());
                String mstform = I8Converter.SetField(contractCorrespondMstformStr, mapInfo);

                List<ContractCorrespondModel.ContractCorrespondDetail> contractCorrespondDetails = data.getContractCorrespondDetails();
                if (contractCorrespondDetails.isEmpty()) {
                    urlParameters.add(new BasicNameValuePair("p_form_htgx_d", "{\"table\":{\"key\":\"PhId\"}}"));
                } else {
                    ArrayList<HashMap<String, Object>> detailInfoList = new ArrayList<>();
                    for (ContractCorrespondModel.ContractCorrespondDetail contractCorrespondDetail : contractCorrespondDetails) {
                        HashMap<String, Object> detailInfo = new HashMap<>();
                        detailInfo.put("u_htqd", contractCorrespondDetail.getUHtqd());
                        detailInfo.put("u__id", contractCorrespondDetail.getU_id());
                        detailInfo.put("u_cpmc", contractCorrespondDetail.getUCpmc());
                        detailInfo.put("u_zkdxj", contractCorrespondDetail.getUZkdxj());
                        detailInfo.put("u_ewzk", contractCorrespondDetail.getUEwzk());
                        detailInfo.put("u_sl", contractCorrespondDetail.getUSl());
                        detailInfo.put("u_ph", contractCorrespondDetail.getUPh());
                        detailInfo.put("u_czglkh", contractCorrespondDetail.getUCzglkh());
                        detailInfo.put("u_dw", contractCorrespondDetail.getUDw());
                        detailInfo.put("u_cpkh", contractCorrespondDetail.getUCpkh());
                        detailInfo.put("u_bjdbh", contractCorrespondDetail.getUBjdbh());
                        detailInfo.put("u_bjdmxbm", contractCorrespondDetail.getUBjdmxbm());
                        detailInfo.put("u_cpbh", contractCorrespondDetail.getUCpbh());
                        detailInfo.put("u_bz", contractCorrespondDetail.getUBz());
                        detailInfo.put("u_cpbs", contractCorrespondDetail.getUCpbs());
                        detailInfo.put("u_cpgg", contractCorrespondDetail.getUCpgg());
                        detailInfo.put("u_cpsbh", contractCorrespondDetail.getUCpsbh());
                        detailInfoList.add(detailInfo);
                    }
                    String pFormHtgxD = I8Converter.SetTableRow(pFormHtgxDStr, detailInfoList);
                    urlParameters.add(new BasicNameValuePair("p_form_htgx_d", pFormHtgxD));
                }

                urlParameters.add(new BasicNameValuePair("otype", "add"));
                urlParameters.add(new BasicNameValuePair("customColName", "{\"p_form_htgx\":\"fillpsn,u__id,u_bjdzt,u_bjrq,u_bjyxq,u_cjsj,u_fbsm,u_fkfs,u_fzrbm,u_hq,u_hth,u_jhfs,u_km,u_sfzfbjd,u_sj,u_sjbjry,u_sr,u_sxrq,u_zbq,u_zfyy,code,ocode,phid,is_wf,ischeck,checkpsn,da_flg,asr_flg,bill_no,bill_dt,ng_record_ver,phid_schemeid,imp_info,check_dt,ng_write_source\",\"p_form_htgx_d\":\"u_htqd,u__id,u_cpmc,u_zkdxj,u_ewzk,u_sl,u_ph,u_czglkh,u_dw,u_cpkh,u_bjdbh,u_bjdmxbm,u_cpbh,u_bz,u_cpbs,u_cpgg,u_cpsbh,asr_guid,code,creator,cur_orgid,editor,imp_info,lineid,m_code,ng_insert_dt,ng_orgid_original,ng_phid_bp,ng_phid_cu,ng_phid_org,ng_phid_original,ng_phid_ui_scheme,ng_record_ver,ng_sd_search_key,ng_share_sign,ng_sv_search_key,ng_update_dt,ng_write_source,phid,rel_key1\"}"));
                urlParameters.add(new BasicNameValuePair("isContinue", "0"));
                urlParameters.add(new BasicNameValuePair("imp_taskid", ""));
                urlParameters.add(new BasicNameValuePair("mstform", mstform));
                urlParameters.add(new BasicNameValuePair("phidtemplate", ""));
                urlParameters.add(new BasicNameValuePair("phidtask", ""));
                urlParameters.add(new BasicNameValuePair("p_form_htgx_d_AllData", ""));
                urlParameters.add(new BasicNameValuePair("extendParam", ""));
                urlParameters.add(new BasicNameValuePair("BillNoStatus", "1"));
                urlParameters.add(new BasicNameValuePair("ng3_logid", "315211026000006"));
                urlParameters.add(new BasicNameValuePair("customBusCode", "EFORM9000000032"));
                urlParameters.add(new BasicNameValuePair("operateKey", "0e24a1ef-12b4-4514-a838-cd672650ab4d"));

                log.info("调用新增合同对应关系时的i8传参: {}", JSONObject.toJSONString(urlParameters));
                I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/SUP/CustomPC/save", urlParameters);
                if (!i8ReturnModel.getIsOk()) {
                    return i8ReturnModel;
                }
                return I8ResultUtil.success("合同关系清单新增完毕: id--" + data.getBillNo());
            } else {
                //更新
                return I8ResultUtil.success("合同关系清单更新完毕: id--" + data.getBillNo());
            }
        } catch (Exception e) {
            return I8ResultUtil.error(e.getMessage());
        }
    }

    @Override
    public I8ReturnModel pushToCRM(JSONObject data) {
        log.info("传入推送信息的data为: {}", JSONObject.toJSONString(data));
        //1.先获取corpAccessToken和corpId
        JSONObject getToken = new JSONObject();
        getToken.put("appId", appId);
        getToken.put("appSecret", appSecret);
        getToken.put("permanentCode", permanentCode);
        log.info("调用corpAccessToken: {}", JSONObject.toJSONString(getToken));
        JSONObject accessTokenAndCorpId = FujiaUtil.requestCRM(getToken, getTokenUrl);
        log.info("调用结果: {}", JSONObject.toJSONString(accessTokenAndCorpId));

        //2.获取currentOpenUserId
        JSONObject getUserId = new JSONObject();
        getUserId.put("corpAccessToken", accessTokenAndCorpId.getString("corpAccessToken"));
        getUserId.put("corpId", accessTokenAndCorpId.getString("corpId"));
        getUserId.put("mobile", "15366096111");
        log.info("调用getUserId: {}", JSONObject.toJSONString(getUserId));
        JSONObject userId = FujiaUtil.requestCRM(getUserId, getUserIdUrl);
        log.info("调用结果: {}", JSONObject.toJSONString(userId));
        JSONArray empList = userId.getJSONArray("empList");
        JSONObject empInfo = empList.getJSONObject(0);
        String currentOpenUserId = empInfo.getString("openUserId");

        //3.拼接推送参数
        JSONObject pushData = new JSONObject();
        pushData.put("corpAccessToken", accessTokenAndCorpId.getString("corpAccessToken"));
        pushData.put("corpId", accessTokenAndCorpId.getString("corpId"));
        pushData.put("currentOpenUserId", currentOpenUserId);
        pushData.put("data", data);
        log.info("调用getUserId: {}", JSONObject.toJSONString(getUserId));
        JSONObject response = FujiaUtil.requestCRM(pushData, pushToFujiaUrl);
        log.info("调用结果: {}", JSONObject.toJSONString(response));

        if ("success".equals(response.getString("errorDescription"))) {
            return I8ResultUtil.success(JSONObject.toJSONString(response));
        }
        return I8ResultUtil.error(JSONObject.toJSONString(response));
    }

    //销售合同收款
    @Override
    public I8ReturnModel savTheRefundRequest(SaveTheRefundRequestFormModel data) {
        log.info("调用销售合同收款时的传入参数: {}", JSONObject.toJSONString(data));
        try {
           /* LambdaQueryWrapper<ProjectTable> queryProjectWrapper = new LambdaQueryWrapper<>();
            queryProjectWrapper.eq(ProjectTable::getPcNo, data.getPhidPc());
            List<ProjectTable> projectTableList = projectTableService.list(queryProjectWrapper);
            if (projectTableList.isEmpty()) {
                throw new RuntimeException("匹配项目信息失败");
            }
            ProjectTable projectTable = projectTableList.get(0);*/

            LambdaQueryWrapper<Pcm3CntM> queryPcmMWrapper = new LambdaQueryWrapper<>();
            queryPcmMWrapper.eq(Pcm3CntM::getBillNo, data.getName());
            List<Pcm3CntM> list = pcm3CntMService.list(queryPcmMWrapper);
            if (list.isEmpty()) {
                throw new RuntimeException("编号为: " + data.getName() + "的合同信息不存在");
            }
            Pcm3CntM pcm3CntM = list.get(0);

            List<NameValuePair> urlParameters = new ArrayList<>();
            HashMap<String, Object> mapInfo = new HashMap<>();
            mapInfo.put("PhidCnt", pcm3CntM.getPhid());
            mapInfo.put("CntTitle", pcm3CntM.getTitle());
            mapInfo.put("BillDt", data.getField_PaymentDate__c());
            mapInfo.put("phidPc", pcm3CntM.getPhid_pc());

            LambdaQueryWrapper<Fg3Enterprise> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Fg3Enterprise::getCompname, data.getField_372v0__c());
            List<Fg3Enterprise> fg3EnterpriseList = fg3EnterpriseMapper.selectList(queryWrapper);
            if (list.isEmpty()) {
                throw new RuntimeException("编号为: " + data.getName() + "的合同信息不存在");
            }
            mapInfo.put("PhidRecComp", fg3EnterpriseList.get(0).getPhid());
            mapInfo.put("user_crm_ywbk", data.getField_54mt6__c());
            mapInfo.put("ShouldAmtVatFc", data.getField_4vfhN__c());
            mapInfo.put("PayApplyAmtVatFc", data.getField_4vfhN__c());
            mapInfo.put("AppAmtVatFc", data.getField_4vfhN__c());
            mapInfo.put("ActAmtVatFc", data.getField_4vfhN__c());
            mapInfo.put("Paytype", '2');
            String theRefundRequestformData = I8Converter.SetField(TheRefundRequestformDataStr, mapInfo);

            List<SaveTheRefundRequestFormModel.TheRefundRequestFormChangeDetailList> theRefundRequestFormChangeDetails = data.getSaveTheRefundRequestFormChangeDetails();
            int lineId = 1;
            if (theRefundRequestFormChangeDetails.isEmpty()) {
                urlParameters.add(new BasicNameValuePair("cntchangedgridData", "{\"table\":{\"key\":\"PhId\"}}"));
            } else {
                ArrayList<HashMap<String, Object>> detailInfoList = new ArrayList<>();
                for (SaveTheRefundRequestFormModel.TheRefundRequestFormChangeDetailList theRefundRequestFormChangeDetailList : theRefundRequestFormChangeDetails) {
                    HashMap<String, Object> detailInfo = new HashMap<>();
                    detailInfo.put("Type", "1".equals(theRefundRequestFormChangeDetailList.getField_CategoryOfPayment__c()) ? "5" : "4");
                    detailInfo.put("Posotion","1".equals(theRefundRequestFormChangeDetailList.getField_CategoryOfPayment__c()) ? "0" : "1");
                    detailInfo.put("user_crm_bchx", theRefundRequestFormChangeDetailList.getField_1tx1B__c());
                    detailInfo.put("user_fpid", theRefundRequestFormChangeDetailList.getField_InvoiceNumber__c());
                    detailInfo.put("AmtVatFc", data.getField_4vfhN__c());
                    detailInfo.put("PayApplyAmtVatFc",data.getField_4vfhN__c());
                    detailInfoList.add(detailInfo);
                    lineId++;
                }
                String theRefundRequestdgridData = I8Converter.SetTableRow(TheRefundRequestdgridDataStr, detailInfoList);
                urlParameters.add(new BasicNameValuePair("cntprojbalDgridData", theRefundRequestdgridData));
            }

            urlParameters.add(new BasicNameValuePair("mstformData", TheRefundRequestformDataStr));
            urlParameters.add(new BasicNameValuePair("invoiceInfogridData", "{\"table\":{\"key\":\"PhId\"}}"));
            urlParameters.add(new BasicNameValuePair("fundInfofromData", "{\"form\":{\"key\":\"PhId\",\"newRow\":{}}}"));
            urlParameters.add(new BasicNameValuePair("fundInfogridData", "{ \"table\": { \"key\": \"PhId\" } }"));
            urlParameters.add(new BasicNameValuePair("cntmodel", "1"));
            urlParameters.add(new BasicNameValuePair("bustype", "BAL1"));
            urlParameters.add(new BasicNameValuePair("istoplan", "0"));
            urlParameters.add(new BasicNameValuePair("payplanphid", ""));
            urlParameters.add(new BasicNameValuePair("imptaskid", ""));
            urlParameters.add(new BasicNameValuePair("isContinue", "true"));
            urlParameters.add(new BasicNameValuePair("attchmentGuid", "0"));
            urlParameters.add(new BasicNameValuePair("p_form_invo_info_d", "{\"tablename\":\"p_form_invo_info_d\",\"data\":{\"table\":{\"key\":\"phid\"}}}"));


            log.info("调用销售合同收款时的i8传参: {}", JSONObject.toJSONString(urlParameters));
            I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/PMS/PCM/CntProjBal/save", urlParameters);
            if (!i8ReturnModel.getIsOk()) {
                return i8ReturnModel;
            }
            return I8ResultUtil.success("合同收款同步成功");
        } catch (Exception e) {
            return I8ResultUtil.error(e.getMessage());
        }
    }

    //销售合同预收款
    public I8ReturnModel savYskTheRefundRequest(SaveTheRefundRequestFormModel data) {
        log.info("调用销售合同预收款时的传入参数: {}", JSONObject.toJSONString(data));
        try {
           /* LambdaQueryWrapper<ProjectTable> queryProjectWrapper = new LambdaQueryWrapper<>();
            queryProjectWrapper.eq(ProjectTable::getPcNo, data.getPhidPc());
            List<ProjectTable> projectTableList = projectTableService.list(queryProjectWrapper);
            if (projectTableList.isEmpty()) {
                throw new RuntimeException("匹配项目信息失败");
            }
            ProjectTable projectTable = projectTableList.get(0);*/

            LambdaQueryWrapper<Pcm3CntM> queryPcmMWrapper = new LambdaQueryWrapper<>();
            queryPcmMWrapper.eq(Pcm3CntM::getBillNo, data.getField_Cjkf5__c());
            List<Pcm3CntM> list = pcm3CntMService.list(queryPcmMWrapper);
            if (list.isEmpty()) {
                throw new RuntimeException("编号为: " + data.getName() + "的合同信息不存在");
            }
            Pcm3CntM pcm3CntM = list.get(0);

            List<NameValuePair> urlParameters = new ArrayList<>();
            HashMap<String, Object> mapInfo = new HashMap<>();
            mapInfo.put("PhidCnt", pcm3CntM.getPhid());
            mapInfo.put("CntTitle", pcm3CntM.getTitle());
            mapInfo.put("BillDt", data.getField_PaymentDate__c());
            mapInfo.put("phidPc", pcm3CntM.getPhid_pc());

            LambdaQueryWrapper<Fg3Enterprise> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Fg3Enterprise::getCompname, data.getField_372v0__c());
            List<Fg3Enterprise> fg3EnterpriseList = fg3EnterpriseMapper.selectList(queryWrapper);
            if (list.isEmpty()) {
                throw new RuntimeException("编号为: " + data.getName() + "的合同信息不存在");
            }
            mapInfo.put("PhidRecComp", fg3EnterpriseList.get(0).getPhid());
            mapInfo.put("user_xsdd", data.getField_9tGj3__c());
            mapInfo.put("ShouldAmtVatFc", data.getField_Advancepaymentamountinlocal__c());
            mapInfo.put("PayApplyAmtVatFc", data.getField_Advancepaymentamountinlocal__c());
            mapInfo.put("AppAmtVatFc", data.getField_Advancepaymentamountinlocal__c());
            mapInfo.put("ActAmtVatFc", data.getField_Advancepaymentamountinlocal__c());
            mapInfo.put("Paytype", '3');
            String theRefundRequestformData = I8Converter.SetField(TheRefundRequestformDataStr, mapInfo);

           /* List<SaveTheRefundRequestFormModel.TheRefundRequestFormChangeDetailList> theRefundRequestFormChangeDetails = data.getSaveTheRefundRequestFormChangeDetails();
            int lineId = 1;
            if (theRefundRequestFormChangeDetails.isEmpty()) {
                urlParameters.add(new BasicNameValuePair("cntchangedgridData", "{\"table\":{\"key\":\"PhId\"}}"));
            } else {
                ArrayList<HashMap<String, Object>> detailInfoList = new ArrayList<>();
                for (SaveTheRefundRequestFormModel.TheRefundRequestFormChangeDetailList theRefundRequestFormChangeDetailList : theRefundRequestFormChangeDetails) {
                    HashMap<String, Object> detailInfo = new HashMap<>();
                    detailInfo.put("Type", "1".equals(theRefundRequestFormChangeDetailList.getField_CategoryOfPayment__c()) ? "5" : "2");
                    detailInfo.put("Posotion","1".equals(theRefundRequestFormChangeDetailList.getField_CategoryOfPayment__c()) ? "0" : "2");
                    detailInfo.put("user_crm_bchx", theRefundRequestFormChangeDetailList.getField_1tx1B__c());
                    detailInfo.put("user_fpid", theRefundRequestFormChangeDetailList.getField_InvoiceNumber__c());
                    detailInfo.put("AmtVatFc", data.getField_4vfhN__c());
                    detailInfo.put("PayApplyAmtVatFc",data.getField_4vfhN__c());
                    detailInfoList.add(detailInfo);
                    lineId++;
                }
                String theRefundRequestdgridData = I8Converter.SetTableRow(TheRefundRequestdgridDataStr, detailInfoList);
                urlParameters.add(new BasicNameValuePair("cntprojbalDgridData", "{\"table\":{\"key\":\"PhId\"}}"));
            }*/

            urlParameters.add(new BasicNameValuePair("mstformData", TheRefundRequestformDataStr));
            urlParameters.add(new BasicNameValuePair("cntprojbalDgridData", "{\"table\":{\"key\":\"PhId\"}}"));
            urlParameters.add(new BasicNameValuePair("invoiceInfogridData", "{\"table\":{\"key\":\"PhId\"}}"));
            urlParameters.add(new BasicNameValuePair("fundInfofromData", "{\"form\":{\"key\":\"PhId\",\"newRow\":{}}}"));
            urlParameters.add(new BasicNameValuePair("fundInfogridData", "{ \"table\": { \"key\": \"PhId\" } }"));
            urlParameters.add(new BasicNameValuePair("cntmodel", "1"));
            urlParameters.add(new BasicNameValuePair("bustype", "BAL1"));
            urlParameters.add(new BasicNameValuePair("istoplan", "0"));
            urlParameters.add(new BasicNameValuePair("payplanphid", ""));
            urlParameters.add(new BasicNameValuePair("imptaskid", ""));
            urlParameters.add(new BasicNameValuePair("isContinue", "true"));
            urlParameters.add(new BasicNameValuePair("attchmentGuid", "0"));
            urlParameters.add(new BasicNameValuePair("p_form_invo_info_d", "{\"tablename\":\"p_form_invo_info_d\",\"data\":{\"table\":{\"key\":\"phid\"}}}"));


            log.info("调用销售合同预收款时的i8传参: {}", JSONObject.toJSONString(urlParameters));
            I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/PMS/PCM/CntProjBal/save", urlParameters);
            if (!i8ReturnModel.getIsOk()) {
                return i8ReturnModel;
            }
            return I8ResultUtil.success("合同预收款同步成功");
        } catch (Exception e) {
            return I8ResultUtil.error(e.getMessage());
        }
    }

}
