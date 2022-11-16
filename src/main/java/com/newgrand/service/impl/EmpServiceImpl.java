package com.newgrand.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.UpdateWrapper;
import com.newgrand.domain.model.*;
import com.newgrand.mapper.*;
import com.newgrand.utils.DateUtil;
import com.newgrand.utils.i8util.EntityConverter;
import com.newgrand.utils.i8util.I8Request;
import lombok.extern.slf4j.Slf4j;
import org.apache.http.NameValuePair;
import org.apache.http.message.BasicNameValuePair;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;

/**
 * @Author: zhanglixin
 * @Data: 2022/9/5 14:52
 * @Description: TODO
 */
@Service
@Slf4j
public class EmpServiceImpl{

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
    private I8Request i8Request;

    @Autowired
    private EntityConverter entityConverter;

    private static final String epmMstformData ="{\"form\":{\"key\":\"PhId\",\"newRow\":{\"CNo\":\"\",\"CName\":\"\",\"PetName\":\"\",\"ShortName\":\"\",\"SexNo\":\"1\",\"CardType\":\"101\",\"CardNo\":\"\",\"Birthday\":\"\",\"Dept\":\"\",\"CBoo\":\"\",\"Station\":\"\",\"Position\":\"\",\"Pgrand\":\"\",\"Plevel\":\"\",\"CDt\":\"\",\"EmpType\":\"1022\",\"EmpStatus\":\"32\",\"LawTest\":\"\",\"Lawno\":\"\",\"Mobile1\":\"\",\"HomeTell\":\"\",\"Tell2\":\"\",\"Email\":\"\",\"LinkMan\":\"\",\"LinkManMobile\":\"\",\"ProjRolesPhid\":\"\",\"Seq\":\"\",\"DimissDt\":\"\",\"Issecuser\":\"1\",\"SyNetCall\":\"1\",\"IsWeChat\":\"0\",\"FreeShow\":\"1\",\"IsBuyOperator\":\"0\",\"IsOperator\":\"0\",\"Projectmanager\":\"0\",\"BoPoMoFo\":\"\",\"PhId\":\"\",\"Creator\":\"\",\"Editor\":\"\",\"CurOrgId\":\"\",\"NgInsertDt\":\"\",\"NgUpdateDt\":\"\",\"NgRecordVer\":\"\",\"Py\":\"\",\"CompanyMobile\":\"\",\"BasePhId\":\"\",\"LinkPhId\":\"\",\"StationPhId\":\"\",\"BaseNgRecordVer\":\"\",\"LinkNgRecordVer\":\"\",\"StationNgRecordVer\":\"\",\"StationBdt\":\"\",\"PositionGrade\":\"\",\"ImageType\":\"\",\"EmpId\":\"\",\"IsCur\":\"\",\"BillType\":\"\",\"CheckInPhId\":\"\",\"key\":\"\"}}}";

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
            if (hrEpmMainList.size() > 0) {//更新
                HrEpmMain hrEpmMain = hrEpmMainList.get(0);
                //更新员工表
                UpdateWrapper<HrEpmMain> updateEmpWrapper = new UpdateWrapper<>();
                updateEmpWrapper.set("cname",empModel.cname).set("ng_update_dt", DateUtil.dateToString(now,"yyyy-MM-dd HH:mm:ss"));
                updateEmpWrapper.set("sexno",empModel.sexno).
                        set("cboo",deptOrgPhid).set("dept",deptPhid).
                        set("cardno",empModel.cardno).set("empstatus",empModel.empstatus).
                        eq("cno",empModel.cno);
                hrEpmMainMapper.update(null,updateEmpWrapper);
                //更新联系人表
                UpdateWrapper<HrEpmLink> updateLinkWrapper = new UpdateWrapper<>();
                updateLinkWrapper.set("mobile1",empModel.mobile).set("ng_update_dt", DateUtil.dateToString(now,"yyyy-MM-dd HH:mm:ss"));
                updateLinkWrapper.set("email",empModel.email).
                        eq("must_phid",hrEpmMain.getPhid());
                hrEpmLinkMapper.update(null,updateLinkWrapper);
                //更新操作员表
                UpdateWrapper<Fg3User> updateUserWrapper = new UpdateWrapper<>();
                updateUserWrapper.set("username",empModel.cname).set("ng_update_dt", DateUtil.dateToString(now,"yyyy-MM-dd HH:mm:ss"));
                updateUserWrapper.set("email",empModel.email).set("mobileno",empModel.mobile).
                        set("deptid",deptPhid).
                        eq("userno",empModel.cno);
                fg3UserMapper.update(null,updateUserWrapper);
                //更新基础表
                UpdateWrapper<HrEpmBase> updateBaseWrapper = new UpdateWrapper<>();
                updateBaseWrapper.set("birthday",empModel.birthday).set("ng_update_dt", DateUtil.dateToString(now,"yyyy-MM-dd HH:mm:ss"));
                updateBaseWrapper.eq("must_phid",hrEpmMain.getPhid());
                hrEpmBaseMapper.update(null,updateBaseWrapper);


                i8ReturnModel.setMessage("新增成功.");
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
                mapInfo.put("CardType", "101");
                mapInfo.put("CardNo", empModel.cardno);
                mapInfo.put("Dept", deptPhid);
                mapInfo.put("CBoo", deptOrgPhid);
                mapInfo.put("Mobile1", empModel.mobile);
                mapInfo.put("Email", empModel.email);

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
}
