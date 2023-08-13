package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.PFormEasConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author: zhanglixin
 * @Data: 2023/8/9 21:35
 * @Description: TODO
 */
@Resource
@Mapper
public interface PFormEasConfigMapper extends BaseMapper<PFormEasConfig> {

    @Select("select temp.* from (${tableQuery}) temp where temp.phid=#{billphid}")
    List<Map<String,Object>> getQueryData(@Param("tableQuery") String tableQuery, @Param("billphid") String billphid);

    @Select("${tableQuery}")
    List<Map<String,Object>> getQueryDataForSql(@Param("tableQuery") String tableQuery);

}
