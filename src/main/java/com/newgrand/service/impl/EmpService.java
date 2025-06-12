package com.newgrand.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
import com.newgrand.utils.ChangeChinesePinyin;
import com.newgrand.utils.DateUtil;
import com.newgrand.utils.i8util.*;
import lombok.extern.slf4j.Slf4j;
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
 * @Data: 2022/9/5 14:52
 * @Description: TODO
 */
@Service
@Slf4j
public class EmpService{

    @Autowired
    private FgOrglistMapper fgOrglistMapper;

    @Autowired
    private HrEpmMainMapper hrEpmMainMapper;

    @Autowired
    private HrEpmBaseMapper hrEpmBaseMapper;

    @Autowired
    private HrEpmLinkMapper hrEpmLinkMapper;

    @Autowired
    private Fg3UserMapper fg3UserMapper;

    @Autowired
    private CPfcBillnoRuleMMapper cPfcBillnoRuleMMapper;
    @Autowired
    private EASTokenHelper easTokenHelper;
    @Autowired
    private I8Request i8Request;
    @Autowired
    private UipLog uipLog;
    @Autowired
    private UIPCommonMapper uipCommonMapper;
    @Autowired
    private EntityConverter entityConverter;

    private static final String epmMstformData ="{\"form\":{\"key\":\"PhId\",\"newRow\":{\"CNo\":\"\",\"CName\":\"\",\"PetName\":\"\",\"ShortName\":\"\",\"SexNo\":\"1\",\"CardType\":\"101\",\"CardNo\":\"\",\"Birthday\":\"\",\"Dept\":\"\",\"CBoo\":\"\",\"Station\":\"\",\"Position\":\"\",\"Pgrand\":\"\",\"Plevel\":\"\",\"CDt\":\"\",\"EmpType\":\"1022\",\"EmpStatus\":\"32\",\"LawTest\":\"\",\"Lawno\":\"\",\"Mobile1\":\"\",\"HomeTell\":\"\",\"Tell2\":\"\",\"Email\":\"\",\"LinkMan\":\"\",\"LinkManMobile\":\"\",\"ProjRolesPhid\":\"\",\"Seq\":\"\",\"DimissDt\":\"\",\"Issecuser\":\"1\",\"SyNetCall\":\"1\",\"IsWeChat\":\"0\",\"FreeShow\":\"1\",\"IsBuyOperator\":\"0\",\"IsOperator\":\"0\",\"Projectmanager\":\"0\",\"BoPoMoFo\":\"\",\"PhId\":\"\",\"Creator\":\"\",\"Editor\":\"\",\"CurOrgId\":\"\",\"NgInsertDt\":\"\",\"NgUpdateDt\":\"\",\"NgRecordVer\":\"\",\"Py\":\"\",\"CompanyMobile\":\"\",\"BasePhId\":\"\",\"LinkPhId\":\"\",\"StationPhId\":\"\",\"BaseNgRecordVer\":\"\",\"LinkNgRecordVer\":\"\",\"StationNgRecordVer\":\"\",\"StationBdt\":\"\",\"PositionGrade\":\"\",\"ImageType\":\"\",\"EmpId\":\"\",\"IsCur\":\"\",\"BillType\":\"\",\"CheckInPhId\":\"\",\"key\":\"\"}}}";

    @Value("${oa.url}")
    private String oaUrl;
    @Value("${eas.url}")
    private String easUrl;
    @Autowired
    private FgOgmStationMapper fgOgmStationMapper;

    @Autowired
    private HrEpmStationMapper hrEpmStationMapper;

    @Value("${sync-enabled:false}")
    private boolean syncEnabled;


    @Async("asyncServiceExecutor")
    @Scheduled(cron = "0 0 12,23 * * ?")
    public void SyncDataScheduled(){
        if (!syncEnabled) {
            // 可以打印日志以供调试
            System.out.println("定时任务 SyncDataScheduled 已禁用");
            return;
        }
        SyncData("");
    }

    /**
     * 用于同步数据用
     */

    public void SyncData(String modified){
        try {
            SimpleDateFormat bartDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            if(StringUtils.isEmpty(modified)){
                Date now = new Date();
                Calendar cal = Calendar.getInstance();
                cal.setTime(now);
                cal.add(Calendar.DATE,-3);
                modified = bartDateFormat.format(cal.getTime());
            }
            JSONObject queryParams = new JSONObject();
            JSONArray dataJA = new JSONArray();
            queryParams.put("api","OrgFacade-getPerson");
            queryParams.put("data",dataJA);
            StringEntity entity = new StringEntity(queryParams.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("empsync", "同步人员","token:"+token);
            String subcompanyUrl = easUrl+"/easportal/openapi/api?token="+token;
            String subcompanyMsg = HttpHelper.Post(subcompanyUrl,entity,headers);
            uipLog.info("empsync", "同步人员","token:"+token+",返回:"+subcompanyMsg);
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
                        String flastUpdateTime = item.getString("flastUpdateTime");
                        //只同步对应更新日期之后的数据
                        Date modifiedDate = bartDateFormat.parse(modified);
                        SimpleDateFormat bartDateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
                        Date flastUpdateDate = bartDateFormat2.parse(flastUpdateTime);
                        if(flastUpdateDate.before(modifiedDate)){
                            continue;
                        }
                        EmpModel empModel = new EmpModel();
                        String sex = item.getString("sex");
                        empModel.cno = item.getString("loginid");
                        String cdt = item.getString("enterDate");
                        if(!StringUtils.isEmpty(cdt)&&cdt.length()>10){
                            empModel.cdt = cdt.substring(0,10);
                        }
                        String departmentid = item.getString("dept_id");
                        String eas_loginid = item.getString("eas_loginid");
                        QueryWrapper<FgOrglist> queryDeptWrapper = new QueryWrapper<>();
                        queryDeptWrapper.eq("user_easid",departmentid);
                        List<FgOrglist> deptList = fgOrglistMapper.selectList(queryDeptWrapper);
                        if(deptList==null||deptList.size()==0){
                            continue;
                        }
                        String status = item.getString("status");// 状态: 1启用，2禁用
                        if("2".equals(status)){
                            //处理下之前同步的数据问题
                            //清空手机号和身份证号
                            QueryWrapper<HrEpmMain> queryEmpWrapper = new QueryWrapper<>();
                            queryEmpWrapper.eq("cno",empModel.cno);
                            List<HrEpmMain> hrEpmMainList = hrEpmMainMapper.selectList(queryEmpWrapper);
                            if(hrEpmMainList==null||hrEpmMainList.size()==0){
                                continue;
                            }
                            HrEpmMain hrEpmMain = hrEpmMainList.get(0);
                            UpdateWrapper updateWrapper = new UpdateWrapper();
                            updateWrapper.set("cardno","");
                            updateWrapper.set("empstatus","35");
                            updateWrapper.set("user_easloginid",eas_loginid);
                            updateWrapper.eq("phid",hrEpmMain.getPhid());
                            hrEpmMainMapper.update(null,updateWrapper);

                            UpdateWrapper updateUserWrapper = new UpdateWrapper();
                            updateUserWrapper.set("mobileno","");
                            updateUserWrapper.set("status","2");
                            updateUserWrapper.set("user_easloginid",eas_loginid);
                            updateUserWrapper.eq("hrid",hrEpmMain.getPhid());
                            fg3UserMapper.update(null,updateUserWrapper);

                            UpdateWrapper updateLinkWrapper = new UpdateWrapper();
                            updateLinkWrapper.set("mobile1","");
                            updateLinkWrapper.eq("must_phid",hrEpmMain.getPhid());
                            hrEpmLinkMapper.update(null,updateLinkWrapper);

                            continue;
                        }

                        if("2".equals(status)){
                            empModel.empstatus = "35";
                        }else{
                            empModel.empstatus = "32";
                        }
                        FgOrglist deptFO = deptList.get(0);
                        String deptPhid = deptFO.getPhid();
                        String mobilecall = item.getString("mobile");
                        String cname = item.getString("username");
                        String cardno = item.getString("idCardNO");
                        if(StringUtils.isEmpty(cardno)){
                            empModel.cardno = empModel.cno;
                            empModel.cardtype = "113";
                        }else{
                            empModel.cardno = cardno;
                            empModel.cardtype = "101";
                        }
                        if(StringUtils.isEmpty(mobilecall)) continue;
                        empModel.cname = cname;

                        empModel.mobile = mobilecall;
                        empModel.dept = deptFO.getOcode();
                        empModel.sexno = sex;

                        I8ReturnModel codeMsg = saveEmp(empModel);
                        if("S".equals(codeMsg.getErrorCode())){
                            String easuser_id = item.getString("easuser_id");
                            UpdateWrapper updateWrapper = new UpdateWrapper();
                            updateWrapper.eq("cno", empModel.cno);
                            updateWrapper.set("user_easid",easuser_id);
                            updateWrapper.set("user_easloginid",eas_loginid);
                            hrEpmMainMapper.update(null,updateWrapper);

                            UpdateWrapper updateUserWrapper = new UpdateWrapper();
                            updateUserWrapper.set("user_easloginid",eas_loginid);
                            updateUserWrapper.eq("userno",empModel.cno);
                            fg3UserMapper.update(null,updateUserWrapper);
                        }
                        uipLog.info("empsync", "同步人员","cno:"+empModel.cno+",名称:"+empModel.cname+",同步返回:"+JSON.toJSONString(codeMsg));

                    }
                }
            }
        }catch (Exception ex){
            uipLog.error("empsync", "同步人员","同步异常:"+ex.getMessage());
        }

    }
    public I8ReturnModel saveEmp(EmpModel empModel) {
        I8ReturnModel i8ReturnModel = new I8ReturnModel();
        try {
            //检测是否启用单据编码规则设置  启用了不进行数据同步
            QueryWrapper<CPfcBillnoRuleM> queryCodeRuleWrapper = new QueryWrapper<>();
            queryCodeRuleWrapper.eq("c_btype","EPMMAIN")
                    .eq("codemode","1")
                    .eq("user_mod_flg","1")
                    .eq("sysflg","1");
            Long codeRule = cPfcBillnoRuleMMapper.selectCount(queryCodeRuleWrapper);
            if(codeRule>0){
                i8ReturnModel.setMessage("人员启用了单据编码规则生成,接口不进行同步数据.");
                i8ReturnModel.setIsOk(false);
                i8ReturnModel.setCode("1");
                i8ReturnModel.setErrorCode("E");
                return i8ReturnModel;
            }
            String deptPhid = "";
            String deptOrgPhid = "";
            String dept = empModel.dept;
            if (!StringUtils.isEmpty(dept)) {
                QueryWrapper<FgOrglist> queryDeptIsExistWrapper = new QueryWrapper<>();
                queryDeptIsExistWrapper.eq("ocode",dept);
                List<FgOrglist> rowData = fgOrglistMapper.selectList(queryDeptIsExistWrapper);
                if (rowData.size() == 0) {
                    //部门归属组织未找到
                    i8ReturnModel.setMessage("部门编码: " + dept + " 未找到.");
                    i8ReturnModel.setIsOk(false);
                    i8ReturnModel.setCode("1");
                    i8ReturnModel.setErrorCode("E");
                    return i8ReturnModel;
                } else {
                    deptPhid = rowData.get(0).getPhid();
                    deptOrgPhid = rowData.get(0).getParentOrgid();
                }
            }

            QueryWrapper<HrEpmMain> queryIsExistWrapper = new QueryWrapper<>();
            queryIsExistWrapper.eq("cno",empModel.cno);
            List<HrEpmMain> hrEpmMainList = hrEpmMainMapper.selectList(queryIsExistWrapper);
            Date now = new Date();
            if (hrEpmMainList.size() > 0)
            {//更新
                HrEpmMain hrEpmMain = hrEpmMainList.get(0);
                String status = "1";
                if("35".equals(empModel.empstatus)){
                    //离职人员将身份证号、手机号字段清空 状态更新
                    empModel.cardno = "";
                    empModel.mobile = "";
                    status = "2";
                }
                //更新员工表
                UpdateWrapper<HrEpmMain> updateEmpWrapper = new UpdateWrapper<>();
                updateEmpWrapper.set("cname",empModel.cname).set("ng_update_dt",now);
                updateEmpWrapper.set("sexno",empModel.sexno).set("cdt",empModel.cdt).
                        set("cboo",deptOrgPhid).set("dept",deptPhid).
                        set("cardno",empModel.cardno).set("empstatus",empModel.empstatus).
                        eq("cno",empModel.cno);
                hrEpmMainMapper.update(null,updateEmpWrapper);
                //uipCommonMapper.dynamicSql("update hr_epm_main set cname='"+empModel.cname+"',sexno='"+empModel.sexno+"',cboo='"+deptOrgPhid+"',dept='"+deptPhid+"',cardno='"+empModel.cardno+"',empstatus='"+empModel.empstatus+"',ng_update_dt=to_date('"+DateUtil.dateToString(now,"yyyy-MM-dd HH:mm:ss")+"','yyyy-MM-dd hh24:mi:ss') where cno='"+empModel.cno+"'");
                //更新联系人表
                UpdateWrapper<HrEpmLink> updateLinkWrapper = new UpdateWrapper<>();
                updateLinkWrapper.set("mobile1",empModel.mobile).set("ng_update_dt",now);
                updateLinkWrapper.set("email",empModel.email).
                        eq("must_phid",hrEpmMain.getPhid());
                hrEpmLinkMapper.update(null,updateLinkWrapper);
                //uipCommonMapper.dynamicSql("update hr_epm_link set mobile1='"+empModel.mobile+"',ng_update_dt=to_date('"+DateUtil.dateToString(now,"yyyy-MM-dd HH:mm:ss")+"','yyyy-MM-dd hh24:mi:ss') where must_phid='"+hrEpmMain.getPhid()+"'");
                //更新操作员表
                UpdateWrapper<Fg3User> updateUserWrapper = new UpdateWrapper<>();
                updateUserWrapper.set("username",empModel.cname).set("ng_update_dt",now);
                updateUserWrapper.set("email",empModel.email).set("mobileno",empModel.mobile).set("status",status).
                        set("deptid",deptPhid).
                        eq("userno",empModel.cno);
                fg3UserMapper.update(null,updateUserWrapper);
                //uipCommonMapper.dynamicSql("update fg3_user set username='"+empModel.cname+"',mobileno='"+empModel.mobile+"',deptid='"+deptPhid+"',ng_update_dt=to_date('"+DateUtil.dateToString(now,"yyyy-MM-dd HH:mm:ss")+"','yyyy-MM-dd hh24:mi:ss')  where userno='"+empModel.cno+"'");
                //更新基础表
                UpdateWrapper<HrEpmBase> updateBaseWrapper = new UpdateWrapper<>();
                updateBaseWrapper.set("ng_update_dt",now);
                updateBaseWrapper.eq("must_phid",hrEpmMain.getPhid());
                hrEpmBaseMapper.update(null,updateBaseWrapper);


                i8ReturnModel.setMessage("更新成功.");
                i8ReturnModel.setIsOk(true);
                i8ReturnModel.setCode("0");
                i8ReturnModel.setErrorCode("S");
                return i8ReturnModel;

            } else {//新增
                List<NameValuePair> urlParameters = new ArrayList<>();
                HashMap<String, Object> mapInfo = new HashMap<String, Object>();
                mapInfo.put("CNo", empModel.cno);
                mapInfo.put("CName", empModel.cname);
                mapInfo.put("ShortName", "");
                mapInfo.put("EmpStatus", empModel.empstatus);
                mapInfo.put("SexNo", empModel.sexno);
                mapInfo.put("CardType", empModel.cardtype);
                mapInfo.put("CardNo", empModel.cardno);
                mapInfo.put("Dept", deptPhid);
                mapInfo.put("CBoo", deptOrgPhid);
                mapInfo.put("Mobile1", empModel.mobile);
                mapInfo.put("Email", empModel.email);
                mapInfo.put("CDt",empModel.cdt);

                urlParameters.add(new BasicNameValuePair("mstformData", entityConverter.SetFieldForm(epmMstformData, mapInfo)));

                urlParameters.add(new BasicNameValuePair("flag", "0"));
                urlParameters.add(new BasicNameValuePair("busguid", ""));
                urlParameters.add(new BasicNameValuePair("id", "-1"));
                urlParameters.add(new BasicNameValuePair("asr_fid", ""));
                urlParameters.add(new BasicNameValuePair("asr_guid", ""));
                urlParameters.add(new BasicNameValuePair("ng3_logid", "0"));
                String i8rv = i8Request.PostFormSync("/HR/Emp/HrEpmMain/save", urlParameters);
                JSONObject i8rvJson = JSON.parseObject(i8rv);
                System.out.println("人员i8返回："+i8rvJson.toString());
                if (i8rvJson != null && i8rvJson.getJSONObject("mainbase").getString("Status").toLowerCase().equals("success")) {

                    //更新操作员表
                    UpdateWrapper<Fg3User> updateUserWrapper = new UpdateWrapper<>();
                    updateUserWrapper.set("mucpwd","0").
                            eq("userno",empModel.cno);
                    fg3UserMapper.update(null,updateUserWrapper);

                    i8ReturnModel.setMessage("新增成功.");
                    i8ReturnModel.setIsOk(true);
                    i8ReturnModel.setCode("0");
                    i8ReturnModel.setErrorCode("S");
                    return i8ReturnModel;
                } else {
                    i8ReturnModel.setMessage("新增失败:"+i8rv);
                    i8ReturnModel.setIsOk(false);
                    i8ReturnModel.setCode("1");
                    i8ReturnModel.setErrorCode("E");
                    return i8ReturnModel;
                }
            }
        }catch (Exception ex){
            i8ReturnModel.setMessage("新增异常:"+ex.getMessage());
            i8ReturnModel.setIsOk(false);
            i8ReturnModel.setCode("1");
            i8ReturnModel.setErrorCode("E");
            return i8ReturnModel;
        }
    }

    public void SyncStation(String modified) {
        try {
            SimpleDateFormat bartDateFormat = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss");
            if(StringUtils.isEmpty(modified)){
                Date now = new Date();

                Calendar cal = Calendar.getInstance();
                cal.setTime(now);
                cal.add(Calendar.DATE,-3);
                modified = bartDateFormat.format(cal.getTime());
            }
            JSONObject queryParams = new JSONObject();
            JSONArray dataJA = new JSONArray();
            queryParams.put("api","OrgFacade-getPersonPosition");
            queryParams.put("data",dataJA);
            StringEntity entity = new StringEntity(queryParams.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("empstationsync", "同步人员","token:"+token);
            String subcompanyUrl = easUrl+"/easportal/openapi/api?token="+token;
            String subcompanyMsg = HttpHelper.Post(subcompanyUrl,entity,headers);
            uipLog.info("empstationsync", "同步人员","token:"+token+",返回:"+subcompanyMsg);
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
                        String isprimary = item.getString("isprimary");//0：兼职，1：主要任职，3：无
                        if(!"1".equals(isprimary)) continue;

                        String flastUpdateTime = item.getString("flastUpdateTime");
                        //只同步对应更新日期之后的数据
                        Date modifiedDate = bartDateFormat.parse(modified);
                        SimpleDateFormat bartDateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
                        Date flastUpdateDate = bartDateFormat2.parse(flastUpdateTime);
                        if(flastUpdateDate.before(modifiedDate)){
                            continue;
                        }

                        String position_id = item.getString("position_id");
                        String user_id = item.getString("user_id");

                        QueryWrapper<FgOgmStation> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("user_easid", position_id);
                        List<FgOgmStation> fgOgmStations = fgOgmStationMapper.selectList(queryWrapper);
                        if (fgOgmStations == null || fgOgmStations.size() == 0) {
                            uipLog.info("empstationsync", "同步人员","position_id:"+position_id+",岗位不存在");
                            continue;
                        }
                        QueryWrapper<HrEpmMain> hrEpmMainQueryWrapper = new QueryWrapper<>();
                        hrEpmMainQueryWrapper.eq("user_easid",user_id);
                        List<HrEpmMain> hrEpmMainList = hrEpmMainMapper.selectList(hrEpmMainQueryWrapper);
                        if(hrEpmMainList==null||hrEpmMainList.size()==0){
                            uipLog.info("empstationsync", "同步人员","user_id:"+user_id+",人员不存在");
                            continue;
                        }
                        HrEpmMain hrEpmMain = hrEpmMainList.get(0);
                        FgOgmStation fgOgmStation = fgOgmStations.get(0);
                        String stationPhid = fgOgmStation.getPhid();
                        String isrespposition = fgOgmStation.getUserIsrespposition();//负责人岗位
                        String isdeput = "0";
                        if("1".equals(isrespposition)){
                            //更新部门负责人
                            isdeput = "1";
                            //更新部门数据
                            String deptPhid = fgOgmStation.getCboo();//部门phid
                            UpdateWrapper<FgOrglist> updateWrapper = new UpdateWrapper<>();
                            updateWrapper.set("empcode",hrEpmMain.getPhid()).
                                    eq("phid",deptPhid);
                            fgOrglistMapper.update(null,updateWrapper);
                        }

                        QueryWrapper<HrEpmStation> hrEpmStationQueryWrapper = new QueryWrapper<>();
                        hrEpmStationQueryWrapper.eq("assigntype","0")
                                .eq("must_phid",hrEpmMain.getPhid())
                                .eq("station",stationPhid);
                        List<HrEpmStation> hrEpmStationList = hrEpmStationMapper.selectList(hrEpmStationQueryWrapper);
                        if(hrEpmStationList==null||hrEpmStationList.size()==0){
                            JSONArray phidMstJA = i8Request.GetPhids("phid","hr_epm_station","1");
                            if(phidMstJA==null){
                                //未获取到主键信息
                                uipLog.info("empstationsync", "同步人员","user_id:"+user_id+",未获取到主表主键信息");
                                continue;
                            }
                            String phidMst = phidMstJA.getString(0);
                            HrEpmStation hrEpmStation = HrEpmStation.builder()
                                    .phid(phidMst).ccode(hrEpmMain.getPhid()).must_phid(hrEpmMain.getPhid())
                                    .systype("0").assigntype("0").station(stationPhid).lineid("1").bdt(hrEpmMain.getCdt()).position(fgOgmStation.getPhid())
                                    .dept(hrEpmMain.getDept()).cur_orgid(hrEpmMain.getCboo()).creator("0").editor("0").ng_insert_dt(new Date()).ng_update_dt(new Date())
                                    .ng_record_ver("1").cboo(hrEpmMain.getCboo()).isdeput(isdeput)
                                    .build();
                            hrEpmStationMapper.insert(hrEpmStation);
                        }else {
                            HrEpmStation hrEpmStation = hrEpmStationList.get(0);

                            UpdateWrapper<HrEpmStation> updateEmpWrapper = new UpdateWrapper<>();
                            updateEmpWrapper.set("station",stationPhid)
                                    .set("position",fgOgmStation.getPhid())
                                    .set("dept",hrEpmMain.getDept()).set("cboo",hrEpmMain.getCboo())
                                    .set("isdeput",isdeput).
                                    eq("phid",hrEpmStation.getPhid());
                            hrEpmStationMapper.update(null,updateEmpWrapper);
                        }

                        UpdateWrapper<HrEpmBase> updateBaseWrapper = new UpdateWrapper<>();
                        updateBaseWrapper.set("station",stationPhid)
                                .set("position",fgOgmStation.getPhid())
                                 .eq("must_phid",hrEpmMain.getPhid());
                        hrEpmBaseMapper.update(null,updateBaseWrapper);
                    }
                }
            }
        }catch (Exception ex){
            uipLog.error("empstationsync", "同步人员","同步异常:"+ex.getMessage());
        }
    }

    @Async("asyncServiceExecutor")
    @Scheduled(cron = "0 0 12,23 * * ?")
    public void SyncEmpStationDataScheduled(){
        if (!syncEnabled) {
            // 可以打印日志以供调试
            System.out.println("定时任务 SyncDataScheduled 已禁用");
            return;
        }
        SyncStation("");
    }

}
