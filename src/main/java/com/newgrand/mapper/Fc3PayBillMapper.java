package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.Fc3PayBill;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/27 21:07
 * @Description: TODO
 */
@Resource
@Mapper
public interface Fc3PayBillMapper extends BaseMapper<Fc3PayBill> {
}
