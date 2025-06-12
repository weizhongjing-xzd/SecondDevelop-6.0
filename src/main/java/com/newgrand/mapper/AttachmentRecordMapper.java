package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.AttachmentRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import javax.annotation.Resource;
import java.util.List;

/**
 * @Author: zhanglixin
 * @Data: 2024/8/19 23:43
 * @Description: TODO
 */
@Resource
@Mapper
public interface AttachmentRecordMapper extends BaseMapper<AttachmentRecord> {

    @Select("select att.asr_code,att.asr_fid,att.asr_name,rec.cobject from ${table} rec\n" +
            "left join attachment_record att on att.asr_fid = rec.ccode where rec.asr_code = ${asr_code}")
    List<AttachmentRecord> getFileData (@Param("table")String table,@Param("asr_code") String asr_code);

    @Select("select att.phid,att.asr_code as asrCode,att.asr_name as asrName,att.asr_table as asrTable,att.asr_attach_table as asrAttachTable from attachment_record att\n" +
            "where att.phid=#{phid}")
    AttachmentRecord getFileData1 (@Param("phid")String phid);
}
