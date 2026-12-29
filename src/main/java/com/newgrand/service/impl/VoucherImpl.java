package com.newgrand.service.impl;

import com.alibaba.druid.util.StringUtils;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.newgrand.domain.model.*;
import com.newgrand.mapper.*;
import com.newgrand.service.VoucherService;
import com.newgrand.utils.CompletableFutureUtil;
import com.newgrand.utils.EtonUtil;
import com.newgrand.utils.i8util.I8ResultUtil;
import com.newgrand.utils.i8util.StringHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.lang.reflect.Method;
import java.math.BigDecimal;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Service
@Slf4j
@RequiredArgsConstructor
public class VoucherImpl implements VoucherService {

    final UipLog uipLog;
    final Fg3OrglistMapper fg3OrglistMapper;
    final Gl3VoucherMapper gl3VoucherMapper;
    final Gl3ExtendBillsMapper gl3ExtendBillsMapper;
    final Fg3UserMapper fg3UserMapper;
    final GlVoucherDetMapper glVoucherDetMapper;
    final Fg3AccoMapper fg3AccoMapper;
    final PformGlExtendConfMapper pformGlExtendConfMapper;
    final Fg3EnterpriseMapper fg3EnterpriseMapper;
    private final CompletableFutureUtil completableFutureUtil;
    final EtonUtil etonUtil;
    final AccObjMapper accObjMapper;
    final Gl3CashFlowItemMapper gl3CashFlowItemMapper;
    final JdbcTemplate jdbcTemplate;
    final FgFcurMapper fgFcurMapper;

    public I8ReturnModel VoucherPush(String phids) throws Exception{
        log.info("推送凭证phids:"+phids);
        String[] phidList = phids.split(",");
        List<KingDeeVoucher> voucherList = new ArrayList<>();
        for(String phid : phidList){
            log.info("推送凭证1:"+phid);

            KingDeeVoucher voucherDto = new KingDeeVoucher();
            voucherDto.setId(phid);
//            voucherDto.setBillstatus("B");
            List<KingDeeVoucher.Entry> entryList = new ArrayList<>();

            Gl3Voucher gl3Voucher = gl3VoucherMapper.selectById(phid);

            // 存在交工系统删除后，重新推送的情况，先不控制
//            if(!StringUtils.isEmpty(gl3Voucher.getUser_fhid())){
//                throw new Exception("选择的凭证存在已推送的凭证，请检查");
//            }

            FgOrglist org = fg3OrglistMapper.selectById(gl3Voucher.getPhidOrg());
            if(null == org.getUser_jgorgid() || StringUtils.isEmpty(org.getUser_jgorgid())){
                throw new Exception("选择的凭证组织对应交工组织为空");
            }
            voucherDto.setOrg_number(org.getUser_jgorgid());
            voucherDto.setCico_srcsystem_number("jgytxt");
            voucherDto.setBooktype_number("100001");
            String periodNumber = gl3Voucher.getUyear() + gl3Voucher.getAccper();
            if(periodNumber.length()<6){
                periodNumber = gl3Voucher.getUyear() + "0" + gl3Voucher.getAccper();
            }
            voucherDto.setPeriod_number(periodNumber);
            String voucherNum = gl3Voucher.getTrNum();
            voucherDto.setBillno(voucherNum);
            // 凭证类型编码
            voucherDto.setVouchertype_number("01");
            voucherDto.setBizdate(gl3Voucher.getTrDate());

            voucherDto.setBookeddate(gl3Voucher.getTrDate());
            voucherDto.setAttachment(gl3Voucher.getTrBills());
            Fg3User user = fg3UserMapper.selectById(gl3Voucher.getPhidUser());
            voucherDto.setCreator_number("21006496");
            voucherDto.setSubmitter_number("21006496");
            voucherDto.setCreatetime(gl3Voucher.getProduceDate());
            voucherDto.setCico_sourcebillno(phid);

            // 凭证明细
            LambdaQueryWrapper<Gl3VoucherDet> gl3VoucherDetLambdaQueryWrapper = new LambdaQueryWrapper<>();
            gl3VoucherDetLambdaQueryWrapper.eq(Gl3VoucherDet::getPhidVoucher,phid);
            List<Gl3VoucherDet> gl3VoucherDets = glVoucherDetMapper.selectList(gl3VoucherDetLambdaQueryWrapper);
            for(int i = 0 ;i<gl3VoucherDets.size() ;i++){
                entryList.add(i,null);
            }

            for(Gl3VoucherDet gl3VoucherDet : gl3VoucherDets){
//                voucherDto.setDescription(gl3VoucherDet.getTrNote());
                String dphid = gl3VoucherDet.getPhid();
                KingDeeVoucher.Entry voucherEntry = new KingDeeVoucher.Entry();

                BigDecimal amt = new BigDecimal(0);

                if(org.getUser_jgorgid().equals("13004129")){
                    voucherEntry.setDebitori(gl3VoucherDet.getTrDe()==null? BigDecimal.ZERO:gl3VoucherDet.getTrDe());
                    voucherEntry.setDebitlocal(gl3VoucherDet.getTrDe()==null? BigDecimal.ZERO:gl3VoucherDet.getTrDe());
                    voucherEntry.setCreditori(gl3VoucherDet.getTrCr()==null? BigDecimal.ZERO:gl3VoucherDet.getTrCr());
                    voucherEntry.setCreditlocal(gl3VoucherDet.getTrCr()==null? BigDecimal.ZERO:gl3VoucherDet.getTrCr());
                }else{
                    voucherEntry.setDebitori(gl3VoucherDet.getTrDeFc()==null? BigDecimal.ZERO:gl3VoucherDet.getTrDeFc());
                    voucherEntry.setDebitlocal(gl3VoucherDet.getTrDeFc()==null? BigDecimal.ZERO:gl3VoucherDet.getTrDeFc());
                    voucherEntry.setCreditori(gl3VoucherDet.getTrCrFc()==null? BigDecimal.ZERO:gl3VoucherDet.getTrCrFc());
                    voucherEntry.setCreditlocal(gl3VoucherDet.getTrCrFc()==null? BigDecimal.ZERO:gl3VoucherDet.getTrCrFc());

                }

                if(null!=gl3VoucherDet.getTrDe()){
                    voucherEntry.setEntrydc("1");
                    if(org.getUser_jgorgid().equals("13004129")) {
                        amt = gl3VoucherDet.getTrDe();
                    }else{
                        amt = gl3VoucherDet.getTrDeFc();
                    }
                }else{
                    voucherEntry.setEntrydc("-1");
                    if(org.getUser_jgorgid().equals("13004129")) {
                        amt = gl3VoucherDet.getTrCr();
                    }else{
                        amt = gl3VoucherDet.getTrCrFc();
                    }
                }

                voucherEntry.setLocalrate(BigDecimal.valueOf(1L));
                voucherEntry.setEdescription(gl3VoucherDet.getTrNote());
                voucherEntry.setId(dphid);

                FgFcur fgFcur = fgFcurMapper.selectById(gl3VoucherDet.getPhidFcur());
                voucherEntry.setCurrency_number(fgFcur.getFc_code());
                Fg3Acco acco = fg3AccoMapper.selectById(gl3VoucherDet.getPhidAcco());
                AccObjMappingView view = accObjMapper.selectById(acco.getAcCode());
                String accCode = acco.getAcCode();
                if(view != null && null != view.getEsb() && !StringUtils.isEmpty(view.getEsb())){
                    accCode = view.getEsb();
                }
                voucherEntry.setAccount_number(accCode);

                // 查询辅助项
                List<Gl3ExtendBills> glExtendBills = new ArrayList<>();
                LambdaQueryWrapper<Gl3ExtendBills> gl3ExtendBillsLambdaQueryWrapper = new LambdaQueryWrapper<>();
                gl3ExtendBillsLambdaQueryWrapper.eq(Gl3ExtendBills::getPhidVoucherDet,dphid);
                glExtendBills = gl3ExtendBillsMapper.selectList(gl3ExtendBillsLambdaQueryWrapper);
                log.info("查询辅助项信息记录:{}", JSONObject.toJSONString(glExtendBills));
//                uipLog.info("VoucherAdd",phids+"查询辅助项信息记录",JSONObject.toJSONString(glExtendBills));
                JSONObject assgrp = new JSONObject();
                for(Gl3ExtendBills gl3ExtendBill : glExtendBills){

                    List<String> allFields = new ArrayList<>();
                    // 在gl_extend_area维护
                    for(int k=1;k<=50;k++) {

                        String field = "extend_value";
//                        if (k != 1){
                            field += k;
//                        }
                        allFields.add(field);
                    }
                    allFields.add("phid_dept");
                    allFields.add("phid_emp");
                    allFields.add("phid_customer_ent");
                    allFields.add("phid_supply_ent");
                    allFields.add("phid_pc");
                    allFields.add("phid_cashflow");
                    for(int f=0;f<allFields.size();f++){
                        String fieldName = allFields.get(f);
                        String field = allFields.get(f);
                        if(field.contains("extend_value")){
                            fieldName = "extendValue" + (f+1);
                        }
//                        uipLog.info("VoucherAdd",phids+"查询辅助项对应字段","fieldName:"+fieldName);
                        String extendValue = getFieldValueByName(fieldName,gl3ExtendBill).toString();
                        log.info(phids+"查询辅助项对应字段（"+fieldName+"):{}",extendValue);
//                        uipLog.info("VoucherAdd",phids+"查询辅助项对应字段（"+fieldName+")",extendValue);
                        if(!StringUtils.isEmpty(extendValue)){
                            LambdaQueryWrapper<PformGlExtendConf> warp = new LambdaQueryWrapper<>();
                            warp.eq(PformGlExtendConf::getExtendCode,field);
                            PformGlExtendConf pformGlExtendConf = pformGlExtendConfMapper.selectOne(warp);
                            if(null != pformGlExtendConf){
                                // 区分
                                if(field.equals("phid_cashflow")){
                                    log.info(voucherNum + "查询主表项目信息-"+pformGlExtendConf.getName()+":{}", JSONObject.toJSONString(pformGlExtendConf));
                                    log.info(voucherNum + "查询主表项目信息-"+field+":{}", extendValue);
                                    Gl3CashflowItem gl3CashflowItem = gl3CashFlowItemMapper.selectById(extendValue);
                                    BigDecimal xmAmt = amt;

                                    // 方向不一致则推相反金额
                                    if((gl3CashflowItem.getBala().equals("1") && voucherEntry.getEntrydc().equals("1")) || (gl3CashflowItem.getBala().equals("2") && voucherEntry.getEntrydc().equals("-1"))){
                                        xmAmt = xmAmt.multiply(new BigDecimal(-1));
                                    }
                                    String rtnMsg = generateMainfassgrp(pformGlExtendConf,voucherEntry,extendValue,field,dphid,xmAmt);
                                    if(!StringUtils.isEmpty(rtnMsg)) return I8ResultUtil.error(rtnMsg);
                                }else{
                                    log.info(voucherNum + "查询辅助核算信息-"+pformGlExtendConf.getName()+":{}", JSONObject.toJSONString(pformGlExtendConf));
                                    log.info(voucherNum + "查询辅助核算信息-"+field+":{}", extendValue);
                                    String rtnMsg = generateAss(pformGlExtendConf,assgrp,extendValue,field,dphid);
                                    if(!StringUtils.isEmpty(rtnMsg)) return I8ResultUtil.error(rtnMsg);
                                }
                            }else{
//                                assgrp.put(field,numberObj(extendValue));
                                throw new RuntimeException(field+"未配置凭证辅助项取值");
                            }

                        }

                    }
                }
                voucherEntry.setAssgrp(assgrp);
                log.info("当前lineid:{}",gl3VoucherDet.getLineid());
                int lineId = gl3VoucherDet.getLineid()-1;
                entryList.set(lineId,voucherEntry);

            }
            voucherDto.setEntries(entryList);
            voucherList.add(voucherDto);

        }
        Integer successRows = 0;
        Integer errorRows = 0;
        List<String> errorList = new ArrayList<>();
        /*
        CompletableFuture[] futureList = new CompletableFuture[voucherList.size()];
        for (int i = 0 ;i<voucherList.size() ;i++) {
            KingDeeVoucher voucher = voucherList.get(i);
            List<KingDeeVoucher> vouchers = new ArrayList<>();
            vouchers.add(voucher);
            CompletableFuture<I8ReturnModel> future = completableFutureUtil.supplyAsync(() -> etonUtil.postVoucherToESB(vouchers));
            futureList[i] = future;
        }
        CompletableFuture.allOf(futureList).join();

        for(CompletableFuture<I8ReturnModel> future: futureList){
            I8ReturnModel ret = future.get();
            if(ret.getIsOk()){
                successRows += 1;
            }else{
                errorRows += 1;
                errorList.add(ret.getMessage());
            }
        }
        */
        CompletableFuture<List<I8ReturnModel>> finalFuture = postVouchersInOrder(voucherList);
        // 同步等待异步任务完成并获取结果
        List<I8ReturnModel> results = finalFuture.get(); // 这里会阻塞，直到异步任务完成

        log.info("推送完成，共推送{}条记录", results.size());
        for (I8ReturnModel ret : results) {
            if (ret.getIsOk()) {
                successRows++;
            } else {
                errorRows++;
                errorList.add(ret.getMessage());
            }
        }
        log.info("推送凭证最终结果：成功"+successRows+"条，失败" + (phidList.length -successRows) + "条");
        log.info("失败结果：{}",JSONObject.toJSONString(errorList));
        if(errorRows.equals(0)){
            return I8ResultUtil.success("推送成功");
        }else{
            return I8ResultUtil.error("推送凭证出错：成功"+successRows+"条，失败" + (phidList.length -successRows) + "条", errorList);
        }

    }

    public static JSONObject numberObj(String value){
        JSONObject obj = new JSONObject();
        obj.put("number",value);
        return obj;
    }


    private String generateAss(PformGlExtendConf conf,JSONObject ass,String i8code,String field,String phid) {

        // 校验是否需要传空值，根据凭证id判断
        if(null != conf.getIsPushSql() && !StringUtils.isEmpty(conf.getIsPushSql())){
            String sql = conf.getIsPushSql();
            if(sql.contains("@id")){
                sql = sql.replace("@id", phid);
//                return field+"对应的判断传空sql语句未包含@id.";
            }
            List<Map<String,String>> mapList = pformGlExtendConfMapper.execIsPushSql(sql);
            if(mapList==null||mapList.size()==0){
                // 没有值还是继续
            }else{
                // 如果value=1则推，=0不推，空值也推
                Map<String,String> value = mapList.get(0);
                String pushValue = StringHelper.nullToEmpty(value.get("ispush"));
                if(!StringUtils.isEmpty(pushValue) && pushValue.equals("0")){
                    return "";
                }
            }
        }

        // sql配置推送生成辅助项数据
        if(conf.getType().equals("sql")){
            String querySql = conf.getQuerySql();//查出 转换NCC辅助项编码取数sql
            if(StringUtils.isEmpty(querySql)) return conf.getName()+"未维护查询语句.";
            List<I8CodeToOtherCode> nccMapList = pformGlExtendConfMapper.execSql(querySql,i8code);
            if(nccMapList==null||nccMapList.size()==0){
                return "辅助项："+conf.getName()+"的编码"+i8code+"未查询到取值sql数据.";
            }else{
                I8CodeToOtherCode i8CodeToU8Code = nccMapList.get(0);
                String pushValue = StringHelper.nullToEmpty(i8CodeToU8Code.getValue());
                if(StringUtils.isEmpty(pushValue)){
                    return field+"对应的sql语句取值为空.";
                }
                log.info("查询辅助核算信息转换后值-"+conf.getName()+":{}", numberObj(pushValue));
                ass.put(conf.getName(),numberObj(pushValue));
            }
        }

        // 原值推送
        if(conf.getType().equals("ori")){
            ass.put(conf.getName(),numberObj(i8code));
        }

        return "";
    }

    private String generateMainfassgrp(PformGlExtendConf conf,KingDeeVoucher.Entry entry,String i8code,String field,String phid,BigDecimal amt) {

        // 校验是否需要传空值，根据凭证id判断
        if(null != conf.getIsPushSql() && !StringUtils.isEmpty(conf.getIsPushSql())){
            String sql = conf.getIsPushSql();
            if(sql.contains("@id")){
                sql = sql.replace("@id", phid);
//                return field+"对应的判断传空sql语句未包含@id.";
            }
            List<Map<String,String>> mapList = pformGlExtendConfMapper.execIsPushSql(sql);
            if(mapList==null||mapList.size()==0){
                // 没有值还是继续
            }else{
                // 如果value=1则推，=0不推，空值也推
                Map<String,String> value = mapList.get(0);
                String pushValue = StringHelper.nullToEmpty(value.get("ispush"));
                if(!StringUtils.isEmpty(pushValue) && pushValue.equals("0")){
                    return "";
                }
            }
        }

        // sql配置推送生成辅助项数据
        if(conf.getType().equals("sql")){
            String querySql = conf.getQuerySql();//查出 转换NCC辅助项编码取数sql
            if(StringUtils.isEmpty(querySql)) return conf.getName()+"未维护查询语句.";
            List<I8CodeToOtherCode> nccMapList = pformGlExtendConfMapper.execSql(querySql,i8code);
            if(nccMapList==null||nccMapList.size()==0){
                return "辅助项："+conf.getName()+"的编码"+i8code+"未查询到取值sql数据.";
            }else{
                I8CodeToOtherCode i8CodeToU8Code = nccMapList.get(0);
                String pushValue = StringHelper.nullToEmpty(i8CodeToU8Code.getValue());
                if(StringUtils.isEmpty(pushValue)){
                    return field+"对应的sql语句取值为空.";
                }
                log.info("查询辅助核算信息转换后值-"+conf.getName()+":{}", numberObj(pushValue));
                entry.setMaincfitem_number(pushValue);

                entry.setMaincfamount(amt);
            }
        }

        // 原值推送
        if(conf.getType().equals("ori")){
            entry.setMaincfitem_number(i8code);
            entry.setMaincfamount(amt);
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



    public CompletableFuture<List<I8ReturnModel>> postVouchersInOrder(List<KingDeeVoucher> voucherList) {

        List<KingDeeVoucher> sortedVouchers = voucherList.stream()
                .sorted(Comparator.comparing(KingDeeVoucher::getBillno))
                .collect(Collectors.toList());

        CompletableFuture<List<I8ReturnModel>> chain = CompletableFuture.completedFuture(new ArrayList<>());

        for (KingDeeVoucher voucher : sortedVouchers) {
            List<KingDeeVoucher> singleVoucherList = Collections.singletonList(voucher);
            String billNo = voucher.getBillno();
            // 最终不推送我们的凭证号
            voucher.setBillno(null);
            // 使用 thenCompose 确保链式执行
            chain = chain.thenCompose(results -> {

                if (!results.isEmpty() && !results.get(results.size() - 1).getIsOk()) {
                    log.info("检测到前一个凭证推送失败，终止后续推送");
                    return CompletableFuture.completedFuture(results);
                }

                // 执行当前任务
                return completableFutureUtil.supplyAsync(() -> etonUtil.postVoucherToESB(singleVoucherList))
                        .thenApply(result -> {
                            // 将当前结果添加到列表中（无论成功还是失败）
                            results.add(result);

                            // 判断是否失败
                            if (!result.getIsOk()) {
                                log.info(voucher.getId() + " 凭证 " + billNo + " 推送失败");
                            }

                            return results;
                        })
                        .exceptionally(ex -> {
                            log.error("凭证 " + billNo + " 推送异常: " + ex.getMessage(), ex);

                            I8ReturnModel failedResult = I8ResultUtil.error("凭证号"+billNo+"推送失败"+ex.getMessage());
                            results.add(failedResult);
                            return results;
                        });
            });
        }

        return chain;
    }

    public I8ReturnModel deleteVoucherTemp(){
        List<Map<String, Object>> list = jdbcTemplate.queryForList("select phid from gl3_import_tempvoucher m where exists(select 1 from  project_table p where p.bill_no=m.phid_pc_code and p.bill_flg=1  and p.user_zdxm=9 and is_transfer=0 )");
        int count = list.size();
        jdbcTemplate.execute("delete from gl3_import_tempvoucher m where exists(select 1 from  project_table p where p.bill_no=m.phid_pc_code and p.bill_flg=1  and p.user_zdxm=9 and is_transfer=0 )");
        return I8ResultUtil.success("删除成功,本次删除"+count+"行");
    }

}
