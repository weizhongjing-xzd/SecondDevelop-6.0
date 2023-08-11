package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.I8CodeToNcCode;
import com.newgrand.model.PFormI8NccAsstypeRel;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zhanglixin
 * @Data: 2022/9/18 18:12
 * @Description: TODO
 */
@Resource
@Mapper
public interface PFormI8NccAsstypeRelMapper extends BaseMapper<PFormI8NccAsstypeRel> {


    @Select("SELECT * FROM ( ${querysql} ) temp where temp.i8code=#{i8code}")
    List<I8CodeToNcCode> dynamicSql(@Param("querysql") String querysql, @Param("i8code") String i8code);
}
