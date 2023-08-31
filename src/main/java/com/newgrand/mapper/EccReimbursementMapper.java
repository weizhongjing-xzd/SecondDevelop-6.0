package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.EccReimbursement;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/31 11:03
 * @Description: TODO
 */
@Resource
@Mapper
public interface EccReimbursementMapper extends BaseMapper<EccReimbursement> {
}
