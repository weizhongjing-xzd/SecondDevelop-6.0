package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.domain.dbo.PFormPurchaseOrderDEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 *
 * @author zbs
 * @date 2022-11-17 22:15:10
 */
@Mapper
public interface PFormPurchaseOrderDMapper extends BaseMapper<PFormPurchaseOrderDEntity> {


    int updateStatusList(@Param("list") List<Long> list);
}
