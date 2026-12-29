package com.newgrand.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.Map;

@Mapper
public interface ContractPushSupportMapper {

    @Select("SELECT ec.number AS number, ec.name AS name FROM fg3_enterprise e " +
            "LEFT JOIN eton_customer ec ON ec.name = e.compname WHERE e.phid = #{entPhid} LIMIT 1")
    Map<String, Object> selectEtonCustomerByEnterprisePhid(@Param("entPhid") String entPhid);

    @Select("SELECT es.number AS number, es.name AS name FROM fg3_enterprise e " +
            "LEFT JOIN eton_supply es ON es.name = e.compname WHERE e.phid = #{entPhid} LIMIT 1")
    Map<String, Object> selectEtonSupplyByEnterprisePhid(@Param("entPhid") String entPhid);

    @Select("SELECT imposetype FROM project_table WHERE phid = #{projectPhid} LIMIT 1")
    String selectProjectImposetype(@Param("projectPhid") String projectPhid);

    @Select("SELECT phid, asr_fid, asr_code, asr_table, asr_name, asr_fillname, asr_size, asr_filldt, approved " +
            "FROM attachment_record WHERE asr_code = #{asrCode} AND asr_table = 'pcm3_cnt_m' " +
            "AND LOWER(asr_name) LIKE '%.pdf' ORDER BY asr_filldt DESC LIMIT 1")
    Map<String, Object> selectLatestPdfAttachment(@Param("asrCode") String asrCode);

    @Select("SELECT phid, asr_fid, asr_code, asr_table, asr_name, asr_fillname, asr_size, asr_filldt " +
            "FROM attachment_record WHERE asr_code = #{asrCode} AND asr_table = 'pcm3_cnt_change_m' " +
            "AND LOWER(asr_name) LIKE '%.pdf' ORDER BY asr_filldt DESC LIMIT 1")
    Map<String, Object> selectLatestPdfAttachmentForChange(@Param("asrCode") String asrCode);

    @Select("SELECT u_name FROM p_form_bs_date_s WHERE pphid = #{pphid} AND u_bz = #{uBz} LIMIT 1")
    String selectTypeDataUNameByCntType(@Param("pphid") String pphid, @Param("uBz") String uBz);

}