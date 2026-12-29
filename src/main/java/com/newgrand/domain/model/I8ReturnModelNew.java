package com.newgrand.domain.model;

import cn.hutool.http.HttpException;
import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.JsonNode;
import com.newgrand.utils.JSONValid;
import com.newgrand.utils.JacksonUtil;
import lombok.Data;
import org.apache.commons.lang3.StringUtils;

import javax.validation.constraints.NotNull;

@Data
public class I8ReturnModelNew<T> {
    /**
     * 编码
     */
    @JsonProperty("Code")
    private String Code = "0";
    /**
     * 成功
     */
    @JsonProperty("IsOk")
    private Boolean IsOk = true;
    /**
     * 成功标识
     */
    @JsonProperty("ErrorCode")
    private String ErrorCode = "S";
    /**
     * 失败||成功返回消息
     */
    @JsonProperty("Message")
    private String Message;
    /**
     * 返回体
     */
    @JsonProperty("Data")
    private T Data;
    /**
     * 主键
     */
    @JsonProperty("PhId")
    private String PhId;


    public static <T> I8ReturnModelNew<T> success() {
        return success("成功");
    }

    public static <T> I8ReturnModelNew<T> success(String message) {
        I8ReturnModelNew<T> dataResult = new I8ReturnModelNew<>();
        dataResult.setCode("0");
        dataResult.setIsOk(true);
        dataResult.setErrorCode("S");
        dataResult.setMessage(message);
        return dataResult;
    }

    public static <T> I8ReturnModelNew<T> success(String message, T data) {
        return success(message, data, "");
    }

    public static <T> I8ReturnModelNew<T> success(String message, T data, String phId) {
        I8ReturnModelNew<T> dataResult = new I8ReturnModelNew<>();
        dataResult.setCode("0");
        dataResult.setIsOk(true);
        dataResult.setErrorCode("S");
        dataResult.setMessage(message);
        dataResult.setData(data);
        dataResult.setPhId(phId);
        return dataResult;
    }

    public static <T> I8ReturnModelNew<T> error() {
        return error("失败");
    }

    public static <T> I8ReturnModelNew<T> error(String message) {
        I8ReturnModelNew<T> dataResult = new I8ReturnModelNew<>();
        dataResult.setCode("1");
        dataResult.setIsOk(false);
        dataResult.setErrorCode("E");
        dataResult.setMessage(message);
        return dataResult;
    }

    public static <T> I8ReturnModelNew<T> error(String message, T data) {
        return error(message, data, "");
    }

    public static <T> I8ReturnModelNew<T> error(String message, T data, String id) {
        I8ReturnModelNew<T> dataResult = new I8ReturnModelNew<>();
        dataResult.setCode("1");
        dataResult.setIsOk(false);
        dataResult.setErrorCode("E");
        dataResult.setMessage(message);
        dataResult.setData(data);
        dataResult.setPhId(id);
        return dataResult;
    }

    public static <T> I8ReturnModelNew<T> errorCode(String code, String message) {
        I8ReturnModelNew<T> dataResult = new I8ReturnModelNew<>();
        dataResult.setCode(code);
        dataResult.setIsOk(false);
        dataResult.setErrorCode("E");
        dataResult.setMessage(message);
        return dataResult;
    }

    public static <T> I8ReturnModelNew<T> errorCode(String code, String message, T data) {
        I8ReturnModelNew<T> dataResult = new I8ReturnModelNew<>();
        dataResult.setCode(code);
        dataResult.setIsOk(false);
        dataResult.setErrorCode("E");
        dataResult.setMessage(message);
        dataResult.setData(data);
        return dataResult;
    }


    @NotNull
    public static I8ReturnModelNew<String> getI8Return(String result) {
        if (result.contains("错误摘要")) {
            int begin = result.indexOf("<h3>") + 4;
            int end = result.indexOf("</h3>");
            result = result.substring(begin, end).trim();
        }
        return getI8Return(result, "");
    }

    @NotNull
    public static I8ReturnModelNew<String> getI8Return(String result, String describe) {
        if (StringUtils.isEmpty(result)) {
            throw new RuntimeException("无返结果，请检查配置参数");
        }
        if (!JSONValid.isJsonStrByGson(result)) {
            throw new RuntimeException(result);
        }
        JsonNode dataRes = JacksonUtil.toJsonNode(result);
        assert dataRes != null : "返回结果解析失败";
//        if (result.contains("mainbase")) {
//            dataRes = dataRes.get("mainbase");
//        }
        if ("success".equalsIgnoreCase(dataRes.get("Status").asText()) || "OK".equalsIgnoreCase(dataRes.get("Status").asText())) {
            String phId = "";
            if (ObjectUtils.isNotNull(dataRes.get("id"))) {
                phId = dataRes.get("id").toString();
            } else if (ObjectUtils.isNotNull(dataRes.get("KeyCodes"))) {
                phId = dataRes.get("KeyCodes").get(0).toString();
            }
            return success("接收成功", "", phId);
        }
        if (ObjectUtils.isNull(dataRes.get("Msg"))) {
            throw new RuntimeException(result);
        }
        throw new RuntimeException(describe + dataRes.get("Msg"));
    }

    @NotNull
    public static I8ReturnModelNew<String> returnData(String result){
        I8ReturnModelNew<String> model = new I8ReturnModelNew<>();
        model.setCode("200");
        String main = null;
        String phid = null;
        try {
            main = (String) JSON.parseObject(JSON.parseObject(result).get("Data").toString()).get("mainbase");
        } catch (Exception e) {
            System.out.println("-----Data不是json对象------");
        }
        if(main!=null){
            phid = main;
        }else {
            phid = (String) JSON.parseObject(result).get("Data");
        }

        if(phid==null){
           throw new HttpException("not get phid");
        }
        model.setData(phid);
        model.setMessage(JSON.parseObject(result).get("Msg").toString());
        return model;
    }
    @NotNull
    public static I8ReturnModelNew<String> handleCustomResponse(String result) {
        // 解析响应内容
        JsonNode jsonNode = JacksonUtil.toJsonNode(result);

        // 检查响应状态
        String status = jsonNode.get("status").asText();
        if ("success".equalsIgnoreCase(status)) {
            String data = jsonNode.get("data").asText();
            String message = jsonNode.get("msg") != null ? jsonNode.get("msg").asText() : "成功";

            // 创建成功的响应对象
            return success(message, data);
        }
        // 处理失败的情况
        String message = jsonNode.get("msg") != null ? jsonNode.get("msg").asText() : "失败";
        return error(message);
    }
}
