package com.newgrand.domain.dbo;

import lombok.Getter;
import lombok.Setter;

/**
 * @Author: zhanglixin
 * @Data: 2023/7/12 13:40
 * @Description: TODO
 */
@Setter
@Getter
public class StationInfo {
    public String cno;
    public String cname;
    public String deptcode;

    public String parentCode;

}
