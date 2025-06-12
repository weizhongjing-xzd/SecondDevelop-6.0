package com.newgrand.utils.ncc;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

public class DataCovertUtils {

    public static String treeMapJoin(TreeMap<String, Object> map) {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Object> entry : map.entrySet()) {
            if(entry.getValue() instanceof List){
                sb.append(entry.getKey()).append("=");
                for(Map subMap : (List<TreeMap<String, Object>>)entry.getValue()){
                    Set<Map.Entry<String, Object>> entrySet = ((TreeMap<String, Object>)subMap).entrySet();
                    for (Map.Entry<String, Object> subEntry : entrySet) {
                        sb.append(subEntry.getValue()).append(",");
                    }
                    //去掉最后,
                    String result = sb.toString();
                    result = result.substring(0, result.length() - 1).concat("|");
                    sb = new  StringBuilder(result);
                }
                //去掉最后|
                String result = sb.toString();
                result = result.substring(0, result.length() - 1);
                sb = new  StringBuilder(result).append("&");
            }else {
                sb.append(entry.getKey()).append("=").append(entry.getValue()).append("&");
            }
        }
        if(sb.toString().endsWith("&")){
            String result = sb.toString();
            result = result.substring(0, result.length() - 1);
            sb = new  StringBuilder(result);
        }
        return sb.toString();
    }

}