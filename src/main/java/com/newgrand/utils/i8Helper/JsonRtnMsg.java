package com.newgrand.utils.i8Helper;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

/**
 * @author JiaMinquan
 * @version 1.0
 * @description: TODO 三方接口ESB返回体封装
 * @date 2023/11/15 21:22
 */
@Slf4j
@Service
public class JsonRtnMsg {

    /**
    * @Description: TODO 三方接口ESB返回体封装
    * @Param: [RESULT, DESC, PUUID, DATAINFO_val]
    * @return: com.alibaba.fastjson.JSONObject
    * @Author: JiaMinquan
    * @Date: 2023/11/15 21:24
    */
    public JSONObject ESBBackMsg(String RESULT, String DESC, String PUUID, JSONArray DATAINFO_val) {
        JSONObject ESB = new JSONObject();
        ESB.put("RESULT", RESULT);//S（成功）或者E（失败）
        ESB.put("DESC", DESC);//数据处理情况的描述
        JSONObject DATA = new JSONObject();
        JSONObject DATAINFOS = new JSONObject();
        DATAINFOS.put("PUUID", PUUID);//当前批数据UUID
        DATA.put("DATAINFOS", DATAINFOS);

        JSONArray DATAINFO = DATAINFO_val;
        //JSONObject datas = new JSONObject();
        //datas.put("CODE","主编码");
        //datas.put("UUID","数据唯一标识");
        //datas.put("SYNSTATUS","0（成功）或者1（失败）");
        //datas.put("SYNRESULT","成功或者失败原因");
        //DATAINFO.add(datas);

        DATAINFOS.put("DATAINFO", DATAINFO);
        ESB.put("DATA", DATA);
        return ESB;
    }

}
