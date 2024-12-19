package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.AttachmentRecord;
import org.apache.ibatis.annotations.Mapper;

import javax.annotation.Resource;

/**
 * @Author: zhanglixin
 * @Data: 2024/8/19 23:43
 * @Description: TODO
 */
@Resource
@Mapper
public interface AttachmentRecordMapper extends BaseMapper<AttachmentRecord> {
}
