package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.UipQuery;
import org.apache.ibatis.annotations.Mapper;

/**
 * @author ZhaoFengjie
 * @version 1.0
 * @date 2022/9/8 10:47
 */
@Mapper
public interface UipQueryMapper extends BaseMapper<UipQuery> {

//    UipQuery getItemByBillNo(String billNo);
//
//    List<UipQuery> getItemByPPhid(String pPhid);
}
