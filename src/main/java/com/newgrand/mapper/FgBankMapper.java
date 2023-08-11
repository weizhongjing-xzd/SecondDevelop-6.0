package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.FgBank;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/10 22:20
 * @Description: TODO
 */
@Resource
@Mapper
public interface FgBankMapper extends BaseMapper<FgBank> {
}
