package com.newgrand.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * 交工 Wise-HR 人员接口（易通特基拉取）
 */
@Data
@Component
@ConfigurationProperties(prefix = "jg.wise-hr")
public class JgWiseHrProperties {

    /**
     * 如 http://10.10.13.83:9000/jg-api
     */
    private String baseUrl = "";

    /**
     * Header Authorization
     */
    private String authorization = "";

    /**
     * GET 人员基本信息
     */
    private String findAllPersonInfoPath = "/wise-hr/external/findAllPersonInfo";
    private String findAllWorkExperiencePath = "/wise-hr/external/findAllWorkExperience";
    private String findAllEducationalPath = "/wise-hr/external/findAllEducational";
    private String findAllProfessionalPath = "/wise-hr/external/findAllProfessional";
    private String findAllSkillLevelPath = "/wise-hr/external/findAllSkillLevel";
    private String findAllPoliticalPath = "/wise-hr/external/findAllPolitical";

    /**
     * 每页条数（第一期默认 10）
     */
    private int pageSize = 10;

    /**
     * 同步最多拉取页数，0 表示不限制
     */
    private int maxPages = 0;
}