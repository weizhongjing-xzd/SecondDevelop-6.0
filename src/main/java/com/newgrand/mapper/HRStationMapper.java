package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.HRStation;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zhanglixin
 * @Data: 2022/12/29 15:44
 * @Description: TODO
 */
@Resource
@Mapper
public interface HRStationMapper extends BaseMapper<HRStation> {

    @Select("select temp.* from (${tableQuery}) temp ")
    List<HRStation> getData(@Param("tableQuery") String tableQuery);

}
