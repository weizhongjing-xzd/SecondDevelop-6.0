package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.EccLoanDetail;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/9/27 17:36
 * @Description: TODO
 */
@Resource
@Mapper
public interface EccLoanDetailMapper extends BaseMapper<EccLoanDetail> {
}
