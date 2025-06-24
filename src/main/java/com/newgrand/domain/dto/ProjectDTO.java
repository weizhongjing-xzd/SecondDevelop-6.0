package com.newgrand.domain.dto;

import com.alibaba.fastjson2.annotation.JSONField;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class ProjectDTO implements Serializable {

    @JsonProperty("pcNo")
    @JSONField(name = "pcNo")
    private String pcNo;//项目编号

    @JsonProperty("projectName")
    @JSONField(name = "projectName")
    private String projectName;//项目名称

    @JsonProperty("projectAddress")
    @JSONField(name = "projectAddress")
    private String projectAddress;//项目地址

    @JsonProperty("countryid")
    @JSONField(name = "countryid")
    private String countryid = "1";//国家  默认中国

    @JsonProperty("provinceid")
    @JSONField(name = "provinceid")
    private String provinceid;//省份

    @JsonProperty("cityId")
    @JSONField(name = "cityId")
    private String cityId;//市

    @JsonProperty("regionId")
    @JSONField(name = "regionId")
    private String regionId;//区县

    @JsonProperty("longitude")
    @JSONField(name = "longitude")
    private String longitude;//经度

    @JsonProperty("latitude")
    @JSONField(name = "latitude")
    private String latitude;//纬度

    @JsonProperty("msunit")
    @JSONField(name = "msunit")
    private String msunit;//建筑面积单位

    @JsonProperty("ocode")
    @JSONField(name = "ocode")
    private String ocode;//组织

    @JsonProperty("fillPsn")
    @JSONField(name = "fillPsn")
    private String fillPsn;//录入人

    @JsonProperty("billDt")
    @JSONField(name = "billDt")
    private String billDt;//创建时间

    @JsonProperty("projectManager")
    @JSONField(name = "projectManager")
    private String projectManager;//项目负责人

    @JsonProperty("fiOcode")
    @JSONField(name = "fiOcode")
    private String fiOcode;//所属施工组织

    @JsonProperty("company")
    @JSONField(name = "company")
    private String company;//客户

    @JsonProperty("type")
    @JSONField(name = "type")
    private String type;

    @JsonProperty("startDate")
    @JSONField(name = "startDate")
    private String startDate;//开工日期

    @JsonProperty("endDate")
    @JSONField(name = "endDate")
    private String endDate;//竣工日期

    @JsonProperty("qygs")
    @JSONField(name = "qygs")
    private String qygs;//签约公司

    @JsonProperty("ywbk")
    @JSONField(name = "ywbk")
    private String ywbk;//业务板块

    @JsonProperty("htlx")
    @JSONField(name = "htlx")
    private String htlx;//合同类型

    @JsonProperty("htzje")
    @JSONField(name = "htzje")
    private Double htzje;//合同总金额

    @JsonProperty("khmc")
    @JSONField(name = "khmc")
    private String khmc;//客户名称

    @JsonProperty("from")
    @JSONField(name = "from")
    private String from;//客户名称

}
