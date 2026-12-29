package com.newgrand.utils;


import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.databind.ObjectMapper;

/**
 * @author ZhaoFengjie
 * @version 1.0
 * @date 2022/11/20 15:47
 */
public class JSONValid {

//    public static boolean isJSON2(String str) {
//        try {
//            Object object = JacksonUtil.toJsonNode(str);
//            if (object instanceof Json) {
//                return true;
//            }
//            return object instanceof JSONArray;
//        } catch (Exception ex) {
//            return false;
//        }
//    }

    public static boolean isJsonStrByGson(String str) {
        try {
            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.readTree(str);
            return true;
        } catch (Exception e) {
            //字符串解析异常
            return false;
        }
    }

    public static boolean isNotJSON2(String str) {
        try {
            Object object = JSON.parse(str);
            if (object instanceof JSONObject) {
                return false;
            }
            return !(object instanceof JSONArray);
        } catch (Exception ex) {
            return true;
        }
    }
}
