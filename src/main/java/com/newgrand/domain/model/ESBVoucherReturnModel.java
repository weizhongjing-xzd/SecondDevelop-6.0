package com.newgrand.domain.model;

import com.alibaba.fastjson.JSONObject;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Data;

import java.util.List;

@Data
@JsonIgnoreProperties(ignoreUnknown = true)
public class ESBVoucherReturnModel {


    private String errorCode;

    private String message;

    private boolean status;

    private DataE data;

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DataE{
        private String successCount;
        private String failCount;
        private List<DataEntry> result;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class DataEntry{
        private Integer billIndex;
        private boolean billStatus;
        private String id;
        private JSONObject keys;
        private String number;
        private String type;
        private List<Error> errors;
    }

    @Data
    @JsonIgnoreProperties(ignoreUnknown = true)
    public static class Error{
        private String entityKey;
        private List<String> rowMsg;
    }
}
