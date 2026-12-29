package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.domain.model.I8CodeToOtherCode;
import com.newgrand.domain.model.PformGlExtendConf;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;
import java.util.Map;

@Mapper
public interface PformGlExtendConfMapper extends BaseMapper<PformGlExtendConf> {

    @Select("SELECT * FROM ( ${querysql} ) temp where temp.i8=#{i8code}")
    List<I8CodeToOtherCode> execSql(@Param("querysql") String querysql, @Param("i8code") String i8code);

    @Select("SELECT ispush FROM ( ${sql} ) temp ")
    List<Map<String,String>> execIsPushSql(@Param("sql") String sql);

}
