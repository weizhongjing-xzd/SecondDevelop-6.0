package com.newgrand.service.impl;

import cn.hutool.core.collection.CollectionUtil;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONObject;
import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.newgrand.domain.dbo.UipQuery;
import com.newgrand.domain.model.I8ReturnModel;
import com.newgrand.domain.po.PFormTSJK;
import com.newgrand.mapper.ComSqlMapper;
import com.newgrand.mapper.PFormTSJKMapper;
import com.newgrand.mapper.UipQueryMapper;
import com.newgrand.service.ComPushService;
import com.newgrand.utils.ComHelper;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.filter.JsonValueFilter;
import com.newgrand.utils.i8util.I8ResultUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ComPushImpl extends ComHelper implements ComPushService {

    private final PFormTSJKMapper pFormTSJKMapper;

    @Override
    public I8ReturnModel push(String sign, String phid) {
        if (StringUtils.isEmpty(phid)) {
            return I8ResultUtil.error("单据phid字段不能为空或者null");
        }
        List<PFormTSJK> mainList = pFormTSJKMapper.selectList(Wrappers.lambdaQuery(PFormTSJK.class).eq(PFormTSJK::getBill_no, sign));
        if (mainList.isEmpty()) {
            return I8ResultUtil.error("sign:{" + sign + "}对应配置不存在");
        }
        //取得主体配置
        PFormTSJK main = mainList.get(0);
        //取得主体查询语句
        String sql = main.getU_qssql();
        if (StringUtils.isEmpty(sql)) {
            return I8ResultUtil.error();
        }
        List<Map<String, Object>> mainDataList = GetList(phid, sql);
        if (mainDataList.isEmpty()) {
            return I8ResultUtil.success();
        }
        //取得表体配置
        List<PFormTSJK> detailList = pFormTSJKMapper.selectList(Wrappers.lambdaQuery(PFormTSJK.class).eq(PFormTSJK::getU_glzb, main.getPhid()));
        //取得主体json化数据
        PFormTSJK pFormJkqs = detailList.get(0);
        String asDName = pFormJkqs.getU_bm();
        List<Map<String, Object>> detailDataList = GetList(phid, pFormJkqs.getU_qssql());

        for (Map<String, Object> stringObjectMap : mainDataList) {
            JSONObject mainData = JSON.parseObject(JSON.toJSONString(stringObjectMap, new JsonValueFilter()));
            for (Map<String, Object> objectMap : detailDataList) {
                Long dphidLong = (Long) objectMap.get("phid");
                String dphid = dphidLong.toString();
                Long billnumberLong = mainData.getLong("billNumber");
                String billnumber = billnumberLong.toString();
                if (dphid.equals(billnumber)) {
                    List<Map<String, Object>> detaiList = new ArrayList<>();
                    detaiList.add(objectMap);
                    mainData.put(asDName, detaiList);

                    String serviceName = main.getU_servicename();
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("type", serviceName);
                    jsonObject.put("data", CollectionUtil.toList(mainData));
                }
            }
        }
        return I8ResultUtil.success("推送成功");
    }
}
