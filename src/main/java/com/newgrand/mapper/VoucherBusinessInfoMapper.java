package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.VoucherBusinessInfo;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/1/9 20:45
 * @Description: TODO
 */
@Resource
@Mapper
public interface VoucherBusinessInfoMapper extends BaseMapper<VoucherBusinessInfo> {
}
