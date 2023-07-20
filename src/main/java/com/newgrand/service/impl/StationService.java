package com.newgrand.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.domain.dbo.StationInfo;
import com.newgrand.mapper.*;
import com.newgrand.model.*;
import com.newgrand.service.HROrgDeptSerice;
import com.newgrand.service.HRStationSerice;
import com.newgrand.utils.i8util.EASTokenHelper;
import com.newgrand.utils.i8util.EntityConverter;
import com.newgrand.utils.i8util.HttpHelper;
import com.newgrand.utils.i8util.I8Request;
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
 * @Data: 2023/7/12 13:37
 * @Description: TODO
 */
@Service
public class StationService {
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
    private FgOgmStationMapper fgOgmStationMapper;

    @Autowired
    private Fg3EnterpriseMapper fg3EnterpriseMapper;

    private static  String stationMstFormStr = "{\"form\":{\"key\":\"PhId\",\"newRow\":{\"CNo\":\"\",\"CName\":\"\",\"OtherCName\":\"\",\"StationKind\":\"\",\"PositionCode\":\"\",\"Cboo\":\"\",\"StationLevel\":\"\",\"Actor\":\"\",\"StationEmp\":\"\",\"PCode\":\"\",\"ChildPhId\":\"\",\"JobClass\":\"0\",\"Profession\":\"0\",\"CDescript\":\"\",\"PositionGrade_Name\":\"\",\"PositionLevel_Name\":\"\",\"StationLevelForPos_Name\":\"\",\"PhId\":\"\",\"EnableFlg\":\"1\",\"Usesta\":\"0\",\"CStatus\":\"\",\"CUser\":\"\",\"OldActor\":\"\",\"Attachment\":\"\",\"key\":\"\"}}}";


    @Value("${oa.url}")
    private String oaUrl;

    @Value("${eas.url}")
    private String easUrl;
    @Value("${i8.PositionCode}")
    private String PositionCode;

    @Autowired
    private HRStationSerice hrStationSerice;

    @Autowired
    private HRStationMapper hrStationMapper;
    @Autowired
    private EASTokenHelper easTokenHelper;

    @Async("asyncServiceExecutor")
    @Scheduled(cron = "0 0 12,23 * * ?")
    public void SyncDataScheduled(){
        SyncData("");
    }


    public void SyncData(String modified) {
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
            //查询金蝶的岗位信息 金蝶返回的数据不是按上下级排序返回的
            uipCommonMapper.dynamicSql("TRUNCATE TABLE hrstation");//先清空中间表数据
            JSONObject queryParams = new JSONObject();
            JSONArray dataJA = new JSONArray();
            queryParams.put("api","OrgFacade-getPosition");
            queryParams.put("data",dataJA);
            StringEntity entity = new StringEntity(queryParams.toJSONString(), Charset.forName("UTF-8"));
            entity.setContentType("application/json");
            Header[] headers = new Header[]{
                    new BasicHeader("Content-Type","application/json")
            };
            String token = easTokenHelper.GetToken().replaceAll("\\n","");
            uipLog.info("stationsync", "同步岗位","token:"+token);
            String subcompanyUrl = easUrl+"/easportal/openapi/api?token="+token;
            String subcompanyMsg = HttpHelper.Post(subcompanyUrl,entity,headers);
            uipLog.info("stationsync", "同步岗位","token:"+token+",返回:"+subcompanyMsg);
            if(!StringUtils.isEmpty(subcompanyMsg)){
                JSONObject subcompanyJO = JSONObject.parseObject(subcompanyMsg);
                if("0".equals(subcompanyJO.getString("errCode"))){
                    String data = subcompanyJO.getString("data");
                    //data = data.replace("\\","");
                    JSONObject dataJO = JSONObject.parseObject(data);
                    JSONArray resultJA = dataJO.getJSONArray("result");
                    int count = resultJA.size();
                    List<HRStation> hrStationList = new ArrayList<>();
                    for(int i=0;i<count;i++){
                        JSONObject item = resultJA.getJSONObject(i);
                        String parent_id = item.getString("parent_id");
                        String eas_id = item.getString("eas_id");
                        if(StringUtils.isEmpty(parent_id)||parent_id.equals(eas_id)){
                            parent_id = "";
                        }
                        String deletedstatus = item.getString("deletedstatus");
                        String isactive = "1".equals(deletedstatus)?"1":"0";
                        String isrespposition = item.getString("isrespposition");
                        String flastUpdateTime = item.getString("fLastUpdateTime");
                        HRStation hrStation = HRStation.builder()
                                .uuid(UUID.randomUUID().toString())
                                .pk(item.getString("eas_id"))
                                .code(item.getString("fnumber"))
                                .name(item.getString("Name"))
                                .deptid(item.getString("dept_id"))
                                .pkfather(parent_id).isactive(isactive).isrespposition(isrespposition).flastUpdateTime(flastUpdateTime)
                                .build();

                        hrStationList.add(hrStation);
                    }
                    hrStationSerice.saveBatch(hrStationList);
                }
            }

            List<HRStation> hrStationList = hrStationMapper.getData("select * from hrstationtree");
            if(hrStationList!=null&&hrStationList.size()>0){
                int count = hrStationList.size();
                for(int i=0;i<count;i++){
                    HRStation hrStation = hrStationList.get(i);
                    StationInfo stationInfo = new StationInfo();
                    String flastUpdateTime = hrStation.getFlastUpdateTime();
                    //只同步对应更新日期之后的数据
                    Date modifiedDate = bartDateFormat.parse(modified);
                    SimpleDateFormat bartDateFormat2 = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss.S");
                    Date flastUpdateDate = bartDateFormat2.parse(flastUpdateTime);
                    if(flastUpdateDate.before(modifiedDate)){
                        continue;
                    }
                    String usesta = "0";//1代表停用0或空代表使用
                    String c_status ="2";
                    String enableflg ="1";
                    if("1".equals(hrStation.getIsactive())){
                        stationInfo.cname = hrStation.getName();
                    }else{
                        usesta = "1";
                        c_status ="1";
                        enableflg ="0";
                        stationInfo.cname = hrStation.getName()+"[封存"+hrStation.getCode()+"]";
                        //解决同步问题： 同一部门、职位下已经存在这个岗位名称
                    }

                    stationInfo.cno = hrStation.getCode();
                    String dept_id = hrStation.getDeptid();
                    QueryWrapper<FgOrglist> queryIsExistWrapper = new QueryWrapper<>();
                    queryIsExistWrapper.eq("user_easid",dept_id);
                    List<FgOrglist> foList = fgOrglistMapper.selectList(queryIsExistWrapper);
                    if(foList==null||foList.size()==0) {
                        uipLog.info("stationsync", "同步岗位","编码:"+stationInfo.cno+",名称:"+stationInfo.cname+",部门:"+dept_id+"未找到.");
                        continue;
                    }
                    FgOrglist fgOrglist = foList.get(0);
                    stationInfo.deptcode =fgOrglist.getOcode();
                    if(StringUtils.isEmpty(hrStation.getPkfather())){
                        stationInfo.parentCode = "";
                    }else{
                        QueryWrapper<FgOgmStation> queryWrapper = new QueryWrapper<>();
                        queryWrapper.eq("user_easid", hrStation.getPkfather());
                        List<FgOgmStation> parentFo = fgOgmStationMapper.selectList(queryWrapper);
                        if (parentFo == null || parentFo.size() == 0) {
                            uipLog.info("stationsync", "同步岗位","编码:"+stationInfo.cno+",名称:"+stationInfo.cname+",上级岗位:"+hrStation.getPkfather()+"未找到.");
                            continue;
                        }
                        FgOgmStation fgOgmStation = parentFo.get(0);
                        stationInfo.parentCode = fgOgmStation.getCno();
                    }
                    CodeMsg codeMsg = SaveStation(stationInfo);

                    if("S".equals(codeMsg.code)){

                        //更新编码
                        UpdateWrapper updateWrapper = new UpdateWrapper();
                        updateWrapper.eq("cno", stationInfo.cno);
                        updateWrapper.set("user_easid",hrStation.getPk());
                        updateWrapper.set("user_isrespposition",hrStation.getIsrespposition());
                        updateWrapper.set("usesta",usesta);
                        updateWrapper.set("c_status",c_status);
                        updateWrapper.set("enableflg",enableflg);
                        fgOgmStationMapper.update(null,updateWrapper);
                    }
                    uipLog.info("stationsync", "同步岗位","编码:"+stationInfo.cno+",名称:"+stationInfo.cname+",同步返回:"+ JSON.toJSONString(codeMsg));

                }
            }



        }catch (Exception ex){
            uipLog.error("stationsync", "同步岗位","同步组织："+oname+"异常:"+ex.getMessage());
        }
    }

    public CodeMsg SaveStation(StationInfo stationInfo) {
        CodeMsg codeMsg = new CodeMsg();
        try {
            QueryWrapper<FgOrglist> queryOcodeWrapper = new QueryWrapper<>();
            queryOcodeWrapper.eq("ocode", stationInfo.deptcode);
            List<FgOrglist> parentFoList = fgOrglistMapper.selectList(queryOcodeWrapper);
            if (parentFoList == null || parentFoList.size() == 0) {
                codeMsg.code = "E";
                codeMsg.msg = "部门不存在";
                return codeMsg;
            }
            //String parentOrg = "";
            FgOrglist dept = parentFoList.get(0);
            String PCode = "";
            if(!StringUtils.isEmpty(stationInfo.getParentCode())){
                QueryWrapper<FgOgmStation> queryWrapper = new QueryWrapper<>();
                queryWrapper.eq("cno", stationInfo.getParentCode());
                List<FgOgmStation> parentFo = fgOgmStationMapper.selectList(queryWrapper);
                if (parentFo == null || parentFo.size() == 0) {
                    codeMsg.code = "E";
                    codeMsg.msg = "上级岗位不存在";
                    return codeMsg;
                }
                FgOgmStation fgOgmStation = parentFo.get(0);
                PCode = fgOgmStation.getPhid();
            }


            QueryWrapper<FgOgmStation> queryIsExistWrapper = new QueryWrapper<>();
            queryIsExistWrapper.eq("cno", stationInfo.cno);
            List<FgOgmStation> foList = fgOgmStationMapper.selectList(queryIsExistWrapper);
            if (foList == null || foList.size() == 0) {
                //新增
                List<NameValuePair> urlParameters = new ArrayList<>();
                HashMap<String, Object> mapInfo = new HashMap<>();
                mapInfo.put("CNo", stationInfo.cno);
                mapInfo.put("CName", stationInfo.cname);
                mapInfo.put("PositionCode", PositionCode);
                mapInfo.put("Cboo", dept.getPhid());
                mapInfo.put("CStatus", "2");
                mapInfo.put("PCode",PCode);
                urlParameters.add(new BasicNameValuePair("mstformData", entityConverter.SetFieldForm(stationMstFormStr, mapInfo)));
                urlParameters.add(new BasicNameValuePair("attachGuid", ""));
                String i8rv = i8Request.PostFormSync("/HR/Affairs/HrAffairsStation/save", urlParameters);
                //uipLog.info("stationsync", "同步岗位","请求参数:"+entityConverter.SetFieldForm(stationMstFormStr, mapInfo)+"i8返回:"+i8rv);
                if (org.apache.commons.lang3.StringUtils.isEmpty(i8rv)) {
                    codeMsg.code = "E";
                    codeMsg.msg = "调用i8的岗位信息接口返回为空";
                    return codeMsg;
                }
                JSONObject i8rvJson = JSONObject.parseObject(i8rv);
                if (i8rvJson.getString("Status").equals("success")) {
                    String newphId = i8rvJson.getJSONArray("KeyCodes").getString(0);
                    codeMsg.code = "S";
                    codeMsg.msg = "保存成功";
                }else{
                    codeMsg.code = "E";
                    codeMsg.msg = "保存岗位信息失败:" + i8rv;
                }

            } else {
                //更新
                UpdateWrapper<FgOgmStation> ogmStationUpdateWrapper = new UpdateWrapper<>();
                ogmStationUpdateWrapper.eq("cno", stationInfo.cno);
                ogmStationUpdateWrapper.set("ng_update_dt", new Date());
                ogmStationUpdateWrapper.set("cname", stationInfo.cname);
                ogmStationUpdateWrapper.set("pcode",PCode);
                fgOgmStationMapper.update(null, ogmStationUpdateWrapper);

                codeMsg.code = "S";
                codeMsg.msg = "修改成功";
            }
        } catch (Exception ex) {
            codeMsg.code = "E";
            codeMsg.msg = "接口异常:" + ex.getMessage();
        }
        return codeMsg;
    }

}
