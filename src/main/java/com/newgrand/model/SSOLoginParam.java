package com.newgrand.model;

import lombok.Getter;
import lombok.Setter;

/**
 * @Author: zhanglixin
 * @Data: 2024/12/23 20:56
 * @Description: TODO
 */
@Setter
@Getter
public class SSOLoginParam {
    private String usercode;
    private String thirdsysClientSecurity;
    private String thirdsysClientId;
    private String datasource;
    private String busicentercode;
}
