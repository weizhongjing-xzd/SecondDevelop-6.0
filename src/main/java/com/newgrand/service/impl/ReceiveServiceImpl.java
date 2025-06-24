package com.newgrand.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.newgrand.domain.dto.CustomDTO;
import com.newgrand.domain.dto.PFormSjglModel;
import com.newgrand.domain.dto.ProjectDTO;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.model.PFormSjgl;
import com.newgrand.domain.po.FgOrglist;
import com.newgrand.domain.po.ProjectTable;
import com.newgrand.mapper.FgOrglistMapper;
import com.newgrand.mapper.PFormSjglMapper;
import com.newgrand.mapper.ProjectTableMapper;
import com.newgrand.service.ReceiveService;
import com.newgrand.utils.CompletableFutureUtil;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.TimeUtils;
import com.newgrand.utils.i8util.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReceiveServiceImpl implements ReceiveService {

    @Autowired
    private UipLog uipLog;
    @Autowired
    private CompletableFutureUtil completableFutureUtil;

    private final PFormSjglMapper pFormSjglMapper;
    private final I8Request i8Request;
    final JdbcTemplate jdbcTemplate;
    final FgOrglistMapper fgOrglistMapper;
    final ProjectTableMapper projectTableMapper;
    final EntityConverter entityConverter;
    final GetPhIdHelper getPhIdHelper;

    //同步资源信息
    private static final String itemDataMstformData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"ItemNo\":\"\",\"ItemName\":\"\",\"PhidResbs\":\"418210721000001\",\"ResourceType\":\"2\",\"Ab\":\"\",\"ItemNameE\":\"\",\"CheckType\":3,\"PhidMsunit\":\"\",\"Spec\":\"MTIz\",\"SpecE\":\"\",\"Ffid\":\"2\",\"PhidNonmsunit\":\"\",\"BarCode\":\"\",\"PhidItemPropGrp\":\"0\",\"PlanPrc\":\"\",\"Brand\":\"\",\"PurLead\":\"\",\"ResProp\":1,\"CommodityName\":\"\",\"PositiveDev\":0,\"NegativeDev\":0,\"Remarks\":\"\",\"RefCbsIds\":\"\",\"user_c_tax_rate\":\"\",\"PhId\":\"\",\"AsrFlg\":\"\",\"CurOrgId\":\"614210413000001\",\"AuditFlg\":\"\",\"PhidAuditpsn\":\"\",\"ResBsCode\":\"1\",\"WfFlg\":\"\",\"Creator\":\"\",\"ExternId\":\"\",\"ExternPushType\":\"\",\"PushExternState\":\"\",\"user_ncc_status\":\"\",\"user_ncc_update_time\":\"\",\"user_ncc_id\":\"\",\"user_jscs\":\"\",\"CostType\":\"\",\"key\":\"\"}}}";

    //同步供应商信息
    private static final String supplyEntpriseFormData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"CompNo\":\"\",\"CompName\":\"\",\"PersonFlg\":0,\"SimpName\":\"\",\"SimpName2\":\"\",\"HelpCode\":\"MC\",\"OldName\":\"\",\"UnisocialCredit\":\"\",\"TaxNo\":\"\",\"CardType\":\"\",\"CardNo\":\"\",\"NationId\":1,\"ProvinceId\":\"\",\"CityId\":\"\",\"RegionId\":\"0\",\"TradeTypeId\":\"\",\"ParentCompId\":\"\",\"GroupShareFlg_tmp\":1,\"IcChangeDt\":\"\",\"Remarks\":\"\",\"IsTemp_EXName\":\"\",\"IsInner_EXName\":\"\",\"IsBlackList_EXName\":\"\",\"PhId\":\"\",\"AuditFlg\":\"\",\"AuditDt\":\"\",\"AuditPsnId\":\"\",\"EstablishDate\":\"\",\"TaxPayerType\":\"\",\"TaxPayerName\":\"\",\"TaxBankId\":\"\",\"TaxBankName\":\"\",\"TaxAccountNo\":\"\",\"TaxAddress\":\"\",\"TaxTelePhone\":\"\",\"RegMoney\":\"\",\"RegDt\":\"\",\"RegScope\":\"\",\"Person\":\"\",\"TradeGradeId\":\"\",\"EnterNatureId\":\"\",\"ScaleId\":\"\",\"Url\":\"\",\"Email\":\"\",\"IsTemp\":\"0\",\"IsInner\":\"0\",\"IsBlackList_tmp\":\"0\",\"CreateCustom_tmp\":\"0\",\"key\":\"\"}}}";
    private static final String supplyFileFormData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"FsaleFlg\":1,\"SupplyRankId\":\"0\",\"DeptId\":\"\",\"EmpId\":\"\",\"OrgId\":\"154220322000001\",\"Creator\":\"154220803001001\",\"NgInsertDt\":\"\",\"AuditFlg\":\"\",\"Accstop\":\"\",\"AccstopBDt\":\"\",\"AccstopEndDt\":\"\",\"SuppClassId\":\"1000\",\"GfiCboo\":\"154220322000001\",\"BidFlag\":0,\"ServiceArea\":\"\",\"ValidityDt\":\"\",\"EntId\":\"\",\"Editor\":\"\",\"NgUpdateDt\":\"\",\"AuditPsnId\":\"\",\"AuditDt\":\"\",\"PhIdScheme\":\"\",\"ImpInfo\":\"\",\"ResourceTable\":\"\",\"PhIdResource\":\"\",\"PhId\":\"\",\"NgRecordVer\":\"\",\"GroupShareFlg\":\"1\",\"IsBlackList\":\"0\",\"CreateCustom\":\"0\",\"WfFlag\":\"\",\"key\":\"\"}}}";
    private static final String supplyCategoryGridData = "{\"table\":{\"key\":\"PhId\",\"newRow\":[{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"1\",\"CategoryNo\":\"010001\",\"CategoryName\":\"分包商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":1,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"11\",\"CategoryNo\":\"01000101\",\"CategoryName\":\"专业分包商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"12\",\"CategoryNo\":\"01000102\",\"CategoryName\":\"劳务分包商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"2\",\"CategoryNo\":\"010002\",\"CategoryName\":\"运输单位\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":1,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"3\",\"CategoryNo\":\"010003\",\"CategoryName\":\"设计院\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":1,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"4\",\"CategoryNo\":\"010004\",\"CategoryName\":\"监理单位\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":1,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"5\",\"CategoryNo\":\"010005\",\"CategoryName\":\"材料供应商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":1,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"6\",\"CategoryNo\":\"010006\",\"CategoryName\":\"其他供应商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":1,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"7\",\"CategoryNo\":\"010007\",\"CategoryName\":\"设备供应商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":1,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"9\",\"CategoryNo\":\"010008\",\"CategoryName\":\"服务供应商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":1,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"10\",\"CategoryNo\":\"010009\",\"CategoryName\":\"劳务负责人\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":0,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"8\",\"CategoryNo\":\"019999\",\"CategoryName\":\"物流公司\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":1,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"1000\",\"CategoryNo\":\"1\",\"CategoryName\":\"无类型\",\"SelectedMain\":true,\"Selected\":true,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-4-25 19:49:07\",\"NgUpdateDt\":\"2023-4-25 19:49:07\",\"NgRecordVer\":0,\"GroupShareFlg\":1,\"PhIdSupplyRank\":\"0\",\"PhIdSupplyRank_EXName\":\"\",\"key\":null}}]},\"isChanged\":true}";
    private static final String supplySettleInfoData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"BillToId\":\"\",\"PayWayId\":\"\",\"FcId\":\"1\",\"BankId\":\"\",\"AccountNo\":\"\",\"DiscType\":\"\",\"DiscRate\":\"\",\"AccountName\":\"\",\"ProvinceId\":\"\",\"CityId\":\"\",\"RegionId\":\"\",\"CreditRankId\":\"\",\"CreditDays\":\"\",\"CreditNum\":\"\",\"PayDay\":\"\",\"PayAcctId\":\"\",\"PrepayAcctId\":\"\",\"PurAcctId\":\"\",\"InAcctId\":\"\",\"PhId\":\"\",\"key\":\"\"}}}";
    private static final String supplyBusiInfoData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"OrderCyc\":\"\",\"DelDay\":\"\",\"BackPeriod\":\"\",\"BackRate\":\"\",\"PhId\":\"\",\"GoodsToId\":\"\",\"ShipTypeId\":\"\",\"SupitemBarCodeStart\":\"\",\"SupitemBarCodeLength\":\"\",\"key\":\"\"}}}";

    //同步客户信息
    private static final String customEntPriseFormData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"CompNo\":\"\",\"CompName\":\"\",\"PersonFlg\":0,\"SimpName\":\"\",\"SimpName2\":\"\",\"HelpCode\":\"\",\"OldName\":\"\",\"UnisocialCredit\":\"202305300001\",\"TaxNo\":\"\",\"CardType\":\"\",\"CardNo\":\"\",\"NationId\":1,\"ProvinceId\":\"\",\"CityId\":\"\",\"RegionId\":\"0\",\"TradeTypeId\":\"\",\"ParentCompId\":\"\",\"GroupShareFlg_tmp\":\"1\",\"IcChangeDt\":\"\",\"Remarks\":\"\",\"IsBlackList_EXName\":\"\",\"PhId\":\"\",\"AuditFlg\":\"\",\"AuditDt\":\"\",\"AuditPsnId\":\"\",\"FromType\":\"\",\"EstablishDate\":\"\",\"TaxPayerType\":\"\",\"TaxPayerName\":\"\",\"TaxBankId\":\"\",\"TaxBankName\":\"\",\"TaxAccountNo\":\"\",\"TaxAddress\":\"\",\"TaxTelePhone\":\"\",\"RegMoney\":\"\",\"RegDt\":\"\",\"Person\":\"\",\"RegScope\":\"\",\"TradeGradeId\":\"\",\"EnterNatureId\":\"\",\"ScaleId\":\"\",\"Url\":\"\",\"Email\":\"\",\"IsTemp\":\"0\",\"IsInner\":\"0\",\"IsBlackList_tmp\":\"0\",\"IsBalance_tmp\":\"0\",\"IsDirect_tmp\":\"0\",\"IsDealer_tmp\":\"0\",\"CreateSupply_tmp\":\"0\",\"key\":\"\"}}}";
    private static final String customFileFormData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"SourceId\":\"\",\"CustClassId\":\"1000\",\"CustomRankId\":\"\",\"ImportDegreeId\":\"\",\"DeptId\":\"\",\"EmpId\":\"\",\"OrgId\":\"1\",\"Creator\":\"\",\"NgInsertDt\":\"\",\"Accstop\":\"\",\"AccstopBDt\":\"\",\"AccstopEndDt\":\"\",\"ChannelTypeId\":\"\",\"ChannelRankId\":\"\",\"GfiCboo\":\"\",\"AuditFlg\":\"\",\"BranchType\":\"\",\"BranchProvince\":\"\",\"BranchCity\":\"\",\"EntId\":\"\",\"AuditDt\":\"\",\"AuditPsnId\":\"\",\"WfFlag\":\"\",\"PhIdScheme\":\"\",\"ImpInfo\":\"\",\"ResourceTable\":\"\",\"PhIdResource\":\"\",\"PhId\":\"\",\"NgRecordVer\":\"\",\"CustomAttr\":\"\",\"GroupShareFlg\":\"1\",\"IsBalance\":\"0\",\"IsDirect\":\"0\",\"IsDealer\":\"0\",\"CreateSupply\":\"0\",\"IsBlackList\":\"0\",\"key\":\"\"}}}";
    private static final String customSettleInfoData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"BilltoId\":\"\",\"PayWayId\":\"\",\"FcId\":\"1\",\"BankId\":\"\",\"AccountNo\":\"\",\"DiscType\":\"\",\"DiscRate\":\"\",\"AccountName\":\"\",\"ProvinceId\":\"\",\"CityId\":\"\",\"RegionId\":\"\",\"FinTypeId\":\"\",\"CtaxRate\":\"\",\"GatherDays\":\"\",\"Rate\":\"\",\"CreditRankId\":\"\",\"CreditDays\":\"\",\"CreditNum\":\"\",\"IsConCredit\":\"0\",\"InvoiceTypeId\":\"\",\"PrerecAcctId\":\"\",\"RecAcctId\":\"\",\"SaleAcctId\":\"\",\"InAcctId\":\"\",\"PhId\":\"\",\"key\":\"\"}}}";
    private static final String customBusiInfoData = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"SaleTypeId\":\"\",\"OrderTypeId\":\"\",\"BackPeriod\":\"\",\"BackRate\":\"\",\"GoodstoId\":\"\",\"ShipTypeId\":\"\",\"RoadNoId\":\"\",\"RelWhouseId\":\"\",\"RelCompId\":\"\",\"PhId\":\"\",\"key\":\"\"}}}";
    private static final String customCategoryGridData = "{\"table\":{\"key\":\"PhId\",\"newRow\":[{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"1\",\"CategoryNo\":\"015001\",\"CategoryName\":\"建设单位\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-5-30 09:52:22\",\"NgUpdateDt\":\"2023-5-30 09:52:22\",\"NgRecordVer\":0,\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"2\",\"CategoryNo\":\"015002\",\"CategoryName\":\"其他客户\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-5-30 09:52:22\",\"NgUpdateDt\":\"2023-5-30 09:52:22\",\"NgRecordVer\":0,\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"3\",\"CategoryNo\":\"015003\",\"CategoryName\":\"发包商\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-5-30 09:52:22\",\"NgUpdateDt\":\"2023-5-30 09:52:22\",\"NgRecordVer\":0,\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"1000\",\"CategoryNo\":\"1\",\"CategoryName\":\"无类型\",\"SelectedMain\":true,\"Selected\":true,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-5-30 09:52:22\",\"NgUpdateDt\":\"2023-5-30 09:52:22\",\"NgRecordVer\":0,\"key\":null}},{\"row\":{\"PhId\":\"0\",\"EntId\":\"0\",\"OrgId\":\"0\",\"CategoryId\":\"200\",\"CategoryNo\":\"ZBFZJG\",\"CategoryName\":\"总部/分支机构\",\"SelectedMain\":false,\"Selected\":false,\"Creator\":\"0\",\"Editor\":\"0\",\"NgInsertDt\":\"2023-5-30 09:52:22\",\"NgUpdateDt\":\"2023-5-30 09:52:22\",\"NgRecordVer\":0,\"key\":null}}]},\"isChanged\":true}";

    //同步项目信息
    private static final String dmMain = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"PcNo\":\"cs01\",\"ProjectName\":\"测试\",\"Ab\":\"\",\"PhIdType\":\"869210512000001\",\"Stat\":\"sts\",\"StartDate\":\"\",\"EndDate\":\"\",\"FactStartDt\":\"\",\"FactEndDt\":\"\",\"LimitTime\":0,\"FactTime\":0,\"RecordManager\":\"\",\"ProjectManager\":\"\",\"DutyOfficer\":\"\",\"ApproxContractFc\":0,\"CatPhId\":\"614210413000001\",\"Descript\":\"\",\"PhIdScheme\":\"602210414000001\",\"NgRecordVer\":\"\",\"ListFilterVal\":\"\",\"QueryField1Val\":\"\",\"QueryField2Val\":\"\",\"UIMultiConfigID\":\"\",\"NGWriteSource\":\"\",\"Pc\":\"\",\"Szfx\":\"1\",\"RiskFlag\":\"\",\"user_cbfs\":\"\",\"ManageMode\":\"\",\"user_record_manager\":\"\",\"PhIdFiOcode\":\"614210413000001\",\"ProjectOrg\":\"\",\"PhIdCompany\":\"\",\"PhIdSgOrg\":\"\",\"user_supervision_comp\":\"\",\"user_design_comp\":\"\",\"VirtualFlg\":\"4\",\"GroupShare\":\"0\",\"PhidBuildType\":\"\",\"user_cnt_dept\":\"\",\"ChkFlg\":\"1\",\"PhIdApp\":\"\",\"WfFlg\":\"0\",\"DaFlg\":\"0\",\"BillFlg\":\"1\",\"PhIdOri\":0,\"PhId\":\"0\",\"IsSynchronous\":0,\"Guid\":\"\",\"ImpInfo\":\"\",\"PhidSourceMId\":\"\",\"ItemResource\":\"\",\"Py\":\"CS\",\"PointId\":\"\",\"Creator\":\"\",\"PhIdMultiCompany\":\"\",\"CatDept\":\"\",\"user_ncc_update_time\":\"\",\"user_ncc_status\":\"\",\"user_ncc_id\":\"\",\"user_yy_id\":\"\",\"user_hyxz\":\"\",\"ManagerTel\":\"\",\"user_c_text1\":\"\",\"user_c_text2\":\"\",\"user_c_text3\":\"\",\"RecordName\":\"测试\",\"ShareOrg\":\"\",\"PhidTask\":\"\",\"AsrFlg\":\"0\",\"OrgByProject\":\"0\",\"CountryId\":\"1\",\"ProvinceId\":\"\",\"CityId\":\"\",\"RegionId\":\"\",\"ProjectAddress\":\"\",\"ProjectParentId\":\"\",\"CntAmtFc\":0,\"GSituation\":\"\",\"Longitude\":0,\"Latitude\":0,\"JobTax\":\"\",\"JobPhone\":\"\",\"BuildingArea\":0,\"Msunit\":\"360210603000002\",\"user_floors\":\"\",\"user_height\":\"\",\"IsQuality\":\"\",\"IsSafety\":\"\",\"CntNo\":\"\",\"ContractType\":\"\",\"ContractorDate\":\"\",\"CurrType\":\"1\",\"ExchRate\":1,\"CntAmt\":0,\"IsClass\":\"\",\"PcClass\":\"\",\"BuildIsclass\":\"\",\"BuildClass\":\"\",\"ConRecorde\":\"\",\"WorkRecorde\":\"\",\"Deadline\":\"\",\"ManageArea\":\"\",\"user_ds\":\"\",\"user_dxs\":\"\",\"user_road_grade\":\"\",\"user_way_nums\":\"\",\"user_design_speed\":\"\",\"user_road_length\":\"\",\"CntBoqModel\":\"2\",\"BoqCtrlQuota\":\"2\",\"Boqtores\":\"0\",\"LbProjseries\":\"\",\"Tbmodel\":\"\",\"IsPcCostkz\":\"1\",\"PhidYsfl\":\"\",\"user_hs_dept\":\"\",\"user_hs_emp\":\"\",\"user_zbglfl\":\"\",\"user_qyglfl\":\"\",\"user_partner\":\"\",\"user_partner_comp\":\"\",\"user_partner_tel\":\"\",\"user_partner_id\":\"\",\"IsToPn\":0,\"UseDefaultPrc\":\"0\",\"RoleControl\":\"0\",\"ShowLeave\":\"0\",\"key\":\"0\"}}}";

    private final String sjglColNames = "{\"p_form_sjgl\":\"u_bh,u_khmc,u_sjje,u_xmjb,u_xmmc,u_xnlx,code,ocode,phid,is_wf,ischeck,checkpsn,fillpsn,da_flg,asr_flg,bill_no,bill_dt,ng_record_ver,phid_schemeid,imp_info,check_dt,ng_write_source\"}";
    private final String sjglMstformData = "{\"form\":{\"key\":\"phid\",\"newRow\":{\"u_bh\":\"111\",\"u_khmc\":\"\",\"u_sjje\":\"\",\"u_xmjb\":\"\",\"u_xmmc\":\"\",\"u_xnlx\":\"\",\"code\":\"\",\"ocode\":\"614210413000001\",\"phid\":\"\",\"is_wf\":\"\",\"ischeck\":\"\",\"checkpsn\":\"\",\"fillpsn\":\"\",\"blobdocid\":\"\",\"tr_date\":\"\",\"voucher_flag\":\"\",\"tr_num\":\"\",\"tr_type\":\"\",\"da_flg\":\"\",\"asr_flg\":\"\",\"bill_no\":\"\",\"bill_dt\":\"\",\"s_task_flg\":\"\",\"ng_record_ver\":\"\",\"phid_schemeid\":\"\",\"imp_info\":\"\",\"key\":\"\"}}}";

    @Override
    public I8ReturnModel saveSjgl(PFormSjglModel pFormSjglModel){

        try{
            uipLog.info("saveSjgl","接收商机管理数据",JSONObject.toJSONString(pFormSjglModel));

            LambdaQueryWrapper<PFormSjgl> pFormSjglLambdaQueryWrapper = new LambdaQueryWrapper<>();
            pFormSjglLambdaQueryWrapper.eq(PFormSjgl::getU_bh,pFormSjglModel.getBillNo());
            PFormSjgl pFormSjgl = pFormSjglMapper.selectOne(pFormSjglLambdaQueryWrapper);

            // 新增
            if(pFormSjgl == null){
                List<NameValuePair> urlParameters = new ArrayList<>();
                HashMap<String, Object> mapInfo = new HashMap<>();
                mapInfo.put("bill_dt", TimeUtils.getDay(new Date()));
                mapInfo.put("u_bh",pFormSjglModel.getBillNo());
                mapInfo.put("u_khmc",pFormSjglModel.getCustName());
                mapInfo.put("u_xnlx",pFormSjglModel.getPcType());
                mapInfo.put("u_xmmc",pFormSjglModel.getPcName());
                mapInfo.put("u_sjje",pFormSjglModel.getAmt());
                mapInfo.put("u_xmjb",pFormSjglModel.getPcLevel());
                String a = I8Converter.SetField(sjglMstformData, mapInfo);
                urlParameters.add(new BasicNameValuePair("customColName", sjglColNames));
                urlParameters.add(new BasicNameValuePair("otype", "add"));
                urlParameters.add(new BasicNameValuePair("mstform", "{ \"table\": { \"key\": \"PhId\" } }"));
                urlParameters.add(new BasicNameValuePair("customBusCode", "EFORM9000000033"));
                urlParameters.add(new BasicNameValuePair("operateKey", ""));
                urlParameters.add(new BasicNameValuePair("BillNoStatus", ""));
                urlParameters.add(new BasicNameValuePair("extendParam", ""));
                urlParameters.add(new BasicNameValuePair("phidtask", ""));
                urlParameters.add(new BasicNameValuePair("phidtemplate", ""));
                urlParameters.add(new BasicNameValuePair("imp_taskid", ""));
                urlParameters.add(new BasicNameValuePair("isContinue", "0"));
                uipLog.info("saveSjgl","保存商机管理参数",JSONObject.toJSONString(urlParameters));
                I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/SUP/CustomPC/save", urlParameters);
                if (!i8ReturnModel.getIsOk()) {
                    return i8ReturnModel;
                }
                return I8ResultUtil.success("接收商机管理数据成功");
            }else{
                LambdaUpdateWrapper<PFormSjgl> pFormSjglLambdaUpdateWrapper = new LambdaUpdateWrapper<>();
                pFormSjglLambdaUpdateWrapper.eq(PFormSjgl::getU_bh,pFormSjglModel.getBillNo())
                        .set(PFormSjgl::getU_xmjb,pFormSjglModel.getPcLevel())
                        .set(PFormSjgl::getU_xmmc,pFormSjglModel.getPcName())
                        .set(PFormSjgl::getU_xnlx,pFormSjglModel.getPcType())
                        .set(PFormSjgl::getU_sjje,pFormSjglModel.getAmt())
                        .set(PFormSjgl::getU_khmc,pFormSjglModel.getCustName());

                pFormSjglMapper.update(null,pFormSjglLambdaUpdateWrapper);
                return I8ResultUtil.success("更新商机管理数据成功");
            }


        }catch (Exception e){
            uipLog.error("saveSjgl","接收商机管理数据失败",e.getMessage());
            return I8ResultUtil.error("接收商机管理数据失败");
        }


    }

    public I8ReturnModel saveProject(ProjectDTO projectDTO) {
        uipLog.info("project_table", "接收项目信息", "接收项目信息:" + projectDTO);
        JSONObject retObj = new JSONObject();
        try {
            HashMap<String, Object> mapInfo = new HashMap<>();
            List<Map<String, Object>> list = jdbcTemplate.queryForList("select * from project_table where bill_flg=1 and pc_no = ? ", projectDTO.getPcNo());
            LambdaQueryWrapper<FgOrglist> orgWrapper = new LambdaQueryWrapper<>();
            List<FgOrglist> orgPhids = fgOrglistMapper.selectList(orgWrapper);
            Map<String, String> fgBankMap = orgPhids.stream()
                    .collect(Collectors.toMap(FgOrglist::getOcode, FgOrglist::getPhid));
            String phidOcode = "614210413000001";
            String phIdFiOcode = "614210413000001";
            String phidCompany = getPhIdHelper.GetPhIdByCode("fg3_enterprise", "compno", projectDTO.getCompany(), "(fg3_enterprise.accstop=0 or fg3_enterprise.accstop is null)");
            String userPhid = getPhIdHelper.GetPhIdByCode("fg3_user", "userno", projectDTO.getFillPsn(), "(status='1' or status='3' or status='4')");
            if (StringUtils.isEmpty(projectDTO.getPcNo())) throw new RuntimeException("项目编码不能为空!");
            if (StringUtils.isEmpty(projectDTO.getProjectName())) throw new RuntimeException("项目名称不能为空!");
//            if (StringUtils.isEmpty(userPhid)) throw new RuntimeException("录入人AD账号错误!");
//            if (StringUtils.isEmpty(managerPhid)) throw new RuntimeException("项目负责人AD账号错误!");
//            if (StringUtils.isEmpty(user_businessmanager)) throw new RuntimeException("业务经理AD账号错误!");
            if (list.isEmpty()) {//新增
                mapInfo.put("BillNo", projectDTO.getPcNo());
                mapInfo.put("PcNo", projectDTO.getPcNo());
                mapInfo.put("ProjectName", projectDTO.getProjectName());
                mapInfo.put("PhidCountry", "1");
                mapInfo.put("PhidOcode", phidOcode);
                mapInfo.put("PhIdType", "869210512000001");
//                mapInfo.put("BillDt", StringUtils.isNotEmpty(projectDTO.getBillDt()) ? projectDTO.getBillDt() : TimeUtils.getDateStr("yyyy-MM-dd"));
                mapInfo.put("FactStartDt", TimeUtils.strTodate(projectDTO.getStartDate(), "yyyy-MM-dd"));
                mapInfo.put("FactEndDt", TimeUtils.strTodate(projectDTO.getEndDate(), "yyyy-MM-dd"));
                mapInfo.put("user_qygs", projectDTO.getQygs());
                mapInfo.put("user_ywbk", projectDTO.getYwbk());
                mapInfo.put("user_htlx", projectDTO.getHtlx());
                mapInfo.put("user_htzje", projectDTO.getHtzje());
                mapInfo.put("user_khmc", projectDTO.getKhmc());
                mapInfo.put("user_from", "CRM");

                List<NameValuePair> urlParameters = new ArrayList<>();
                urlParameters.add(new BasicNameValuePair("dmMain", entityConverter.SetFieldForm(dmMain, mapInfo)));
                urlParameters.add(new BasicNameValuePair("dmCorrect", "{\"table\":{\"key\":\"PhId\",\"newRow\":[{\"row\":{\"PhId\":\"\",\"Code\":\"01\",\"Pc\":\"\",\"TypeCode\":1,\"IsYsbreak\":\"\",\"NgRecordVer\":\"\",\"PcId\":\"\",\"PhidBsYs\":\"315211101000001\",\"PhidBsYs_EXName\":\"标前预算\",\"PhidBsYs_EXName_Flag\":\"\",\"key\":null}},{\"row\":{\"PhId\":\"\",\"Code\":\"02\",\"Pc\":\"\",\"TypeCode\":2,\"IsYsbreak\":\"\",\"NgRecordVer\":\"\",\"PcId\":\"\",\"PhidBsYs\":\"11\",\"PhidBsYs_EXName\":\"中标预算\",\"PhidBsYs_EXName_Flag\":\"1\",\"key\":null}},{\"row\":{\"PhId\":\"\",\"Code\":\"06\",\"Pc\":\"\",\"TypeCode\":3,\"IsYsbreak\":\"\",\"NgRecordVer\":\"\",\"PcId\":\"\",\"PhidBsYs\":\"101\",\"PhidBsYs_EXName\":\"施工图预算\",\"PhidBsYs_EXName_Flag\":\"1\",\"key\":null}},{\"row\":{\"PhId\":\"\",\"Code\":\"04\",\"Pc\":\"\",\"TypeCode\":4,\"IsYsbreak\":\"\",\"NgRecordVer\":\"\",\"PcId\":\"\",\"PhidBsYs\":\"14\",\"PhidBsYs_EXName\":\"目标成本\",\"PhidBsYs_EXName_Flag\":\"1\",\"key\":null}}]},\"isChanged\":true}"));
                urlParameters.add(new BasicNameValuePair("dmEmployee", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("bustype", "ProjectTable"));
                urlParameters.add(new BasicNameValuePair("dmPcmap", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("project_table_i8cinneracc", "{\"tablename\":\"project_table_i8cinneracc\",\"data\":{\"table\":{\"key\":\"phid\"}}}"));
                urlParameters.add(new BasicNameValuePair("project_table_cjcomp", "{\"table\":{\"key\":\"PhId\"}}"));
                I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/PMS/PC/ProjectTable/save", urlParameters);
                uipLog.info("project_table", "保存i8项目", "参数：" + urlParameters, "i8返回：" + i8ReturnModel);
                return i8ReturnModel;
            } else {//更新
                LambdaUpdateWrapper<ProjectTable> projectWrapper = new LambdaUpdateWrapper<>();
                projectWrapper.eq(ProjectTable::getPc_no, projectDTO.getPcNo())
                        .eq(ProjectTable::getBill_flg,"1")
                        .set(ProjectTable::getProject_name, projectDTO.getProjectName())
                        .set(ProjectTable::getUser_ywbk, projectDTO.getYwbk())
                        .set(ProjectTable::getUser_qygs, projectDTO.getQygs())
                        .set(ProjectTable::getUser_htlx, projectDTO.getHtlx())
                        .set(ProjectTable::getUser_htzje, projectDTO.getHtzje())
                        .set(ProjectTable::getUser_khmc, projectDTO.getKhmc())
                        .set(ProjectTable::getNg_update_dt, TimeUtils.getDateStr("yyyy-MM-dd"));
                if (StringUtils.isNotEmpty(projectDTO.getStartDate())) {
                    Date billDt = TimeUtils.strTodate(projectDTO.getStartDate(), "yyyy-MM-dd");
                    projectWrapper.set(ProjectTable::getFact_start_dt, billDt);
                    projectWrapper.set(ProjectTable::getStart_date, billDt);
                }
                if (StringUtils.isNotEmpty(projectDTO.getEndDate())) {
                    Date billDt = TimeUtils.strTodate(projectDTO.getEndDate(), "yyyy-MM-dd");
                    projectWrapper.set(ProjectTable::getFact_end_dt, billDt);
                    projectWrapper.set(ProjectTable::getEnd_date, billDt);
                }
                projectTableMapper.update(null, projectWrapper);
                return I8ResultUtil.success("更新商机管理数据成功");
            }
        } catch (Exception e) {
            uipLog.error("project_table", "调用项目推送接口异常", retObj.toJSONString());
            return I8ResultUtil.error("接收商机管理数据失败："+e.getMessage());
        }
    }

    public I8ReturnModel getCustom(List<CustomDTO> customList) {
        try {
            long mmpIdBegin = 0;
            while (true) {
                uipLog.info("ReceiveCustoms", "接收客户数据" + customList.size() + "条", customList.toString());
                if (customList.isEmpty() || customList.size() == 0) break;
                CompletableFuture[] futureList = new CompletableFuture[customList.size()];
                for (int i = 0 ;i<customList.size() ;i++) {
                    CustomDTO customDTO = customList.get(i);
                    CompletableFuture<I8ReturnModel> future = completableFutureUtil.supplyAsync(() -> saveCustom(customDTO));
                    futureList[i] = future;
                }
                CompletableFuture.allOf(futureList).join();
            }
        } catch (Exception e) {
            uipLog.error("Custom", "客户信息接收异常", e.getMessage());
        }
        return I8ResultUtil.success();
    }

    protected I8ReturnModel saveCustom(CustomDTO customDTO) {
        JSONObject retObj = new JSONObject();
        String compno = customDTO.getCompNo();//客户编码
        try {
            String compid = customDTO.getCompName();// 传入id
            String compname = customDTO.getCompName();//客户名称
            String unisocialcredit = customDTO.getUnisocialCredit();//统一社会信用代码
            String classId = customDTO.getClassId();//客户类型
            if (StringUtils.isEmpty(compno)) throw new RuntimeException("客户编码不能为空!");
            if (StringUtils.isEmpty(compname)) throw new RuntimeException("客户名称不能为空!");
            if (StringUtils.isEmpty(unisocialcredit)) throw new RuntimeException("统一社会信用代码不能为空!");
            if (StringUtils.isEmpty(classId)) throw new RuntimeException("客户类型不能为空!");
            HashMap<String, Object> mapInfo = new HashMap<>();
            List<Map<String, Object>> list = jdbcTemplate.queryForList("select * from FG3_ENTERPRISE where compno = ? ", compno);
            if (list.isEmpty()) {//新增
                mapInfo.put("CompNo", compno);
                mapInfo.put("CompName", compname);
                mapInfo.put("TaxPayerName", compname);
                mapInfo.put("UnisocialCredit", unisocialcredit);
                mapInfo.put("user_custclass", classId);
                mapInfo.put("user_crm_id", compid);
                mapInfo.put("NationId", 1);//默认中国
                List<NameValuePair> urlParameters = new ArrayList<>();
                urlParameters.add(new BasicNameValuePair("entpriseformData", entityConverter.SetFieldForm(customEntPriseFormData, mapInfo)));
                urlParameters.add(new BasicNameValuePair("customfileformData", customFileFormData));
                urlParameters.add(new BasicNameValuePair("addressgridData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("linkmangridData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("cardinfoData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("qualificationData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("customsettleinfoData", customSettleInfoData));
                urlParameters.add(new BasicNameValuePair("custombusiinfoData", customBusiInfoData));
                urlParameters.add(new BasicNameValuePair("custCategoryGridData", customCategoryGridData));
                urlParameters.add(new BasicNameValuePair("unitaccountData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("parentcompData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("empGridData", "{\"table\":{\"key\":\"PhId\"}}"));
                urlParameters.add(new BasicNameValuePair("busguid", ""));
                urlParameters.add(new BasicNameValuePair("operateType", ""));
                urlParameters.add(new BasicNameValuePair("refType", ""));
                urlParameters.add(new BasicNameValuePair("refId", "0"));
                urlParameters.add(new BasicNameValuePair("ocrguid", ""));
                urlParameters.add(new BasicNameValuePair("ng3_logid", "0"));
                I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/DMC/Enterprise/CustomFile/save", urlParameters);
                if (!i8ReturnModel.getIsOk()) {
                    throw new RuntimeException(i8ReturnModel.getMessage());
                }
            } else {
                //更新fg3_enterprise往来单位信息
                Date now = new Date();
                String entPhid = list.get(0).get("phid").toString();
                String sqlUpdate = "update fg3_enterprise set ng_update_dt = ?,compname = ? where phid = ?";
                Object[] params = new Object[]{
                        now, compname, entPhid
                };
                jdbcTemplate.update(sqlUpdate, params);
                //根据entPhid判断CustomFile是否需要引入数据
                List<Map<String, Object>> list2 = jdbcTemplate.queryForList("SELECT * FROM FG3_CUSTOMFILE fc  WHERE ENT_ID = ?", entPhid);
                if (list2.isEmpty()) {//引入
                    List<NameValuePair> urlParameters = new ArrayList<>();
                    urlParameters.add(new BasicNameValuePair("entid", entPhid));
                    urlParameters.add(new BasicNameValuePair("orgid", "0"));
                    urlParameters.add(new BasicNameValuePair("propertyno", "ent"));
                    urlParameters.add(new BasicNameValuePair("sharemode", "1"));
                    urlParameters.add(new BasicNameValuePair("types", "1000"));
                    urlParameters.add(new BasicNameValuePair("ng3_logid", "0"));
                    I8ReturnModel i8ReturnModel = i8Request.PostFormSync("/DMC/Enterprise/CustomFile/SaveCustomFileByImportEnt", urlParameters);
                    if (!i8ReturnModel.getIsOk()) {
                        throw new RuntimeException(i8ReturnModel.getMessage());
                    }
                }
            }
            return I8ResultUtil.success();
        } catch (Exception e) {
            uipLog.info("Custom", "客户:" + compno + "同步失败", e.getMessage());
            return I8ResultUtil.error(e.getMessage());
        }
    }


}
