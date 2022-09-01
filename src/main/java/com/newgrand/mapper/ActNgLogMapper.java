package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.domain.dbo.ActNgLog;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * @author ZhaoFengjie
 * @version 1.0
 * @date 2022/8/14 10:00
 */
@Repository
@Mapper
public interface ActNgLogMapper extends BaseMapper<ActNgLog> {
}
