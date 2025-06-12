package com.newgrand.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Service;

import java.util.List;

@Mapper
public interface EnterprisePhidMapper {

    @Select(" SELECT phid FROM fg3_enterprise WHERE auditflg = '1' AND (user_ncc IS NULL OR user_ncc = '') AND auditdt > '2025-06-09 00:00:00.000' AND (user_push_flag is null or user_push_flag='')")
    List<String> selectPhids();
}
