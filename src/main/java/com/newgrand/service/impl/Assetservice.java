package com.newgrand.service.impl;

import com.newgrand.model.Asset;
import com.newgrand.model.TransformRecord;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class Assetservice {
    public final JdbcTemplate jdbcTemplate;

    public Assetservice(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Asset getInfo(Object[] param){
        //设备信息查询
        String sql = "select m.phid,m.bill_no '设备编号',l.name '设备来源',mc.name '设备名称',zl.name '设备种类',\n" +
                "m.u_gg '规格',m.u_cj '生产厂家',\n" +
                "convert(varchar(100), m.u_ccrq, 23) '出厂日期',m.u_yz '原值',zt.c_name '状态',zk.c_name '状况',\n" +
                "pt.project_name '当前使用项目',\n" +
                "convert(varchar(100), m.u_jcrq, 23) '进场日期',pta.project_name '资产所属项目'\n" +
                "\n" +
                "from p_form0000700065_m m\n" +
                "left join eam3_asset_source l on l.phid=m.u_ly\n" +
                "left join pc_sbmc mc on mc.zhbm=m.u_sbmc\n" +
                "left join eam3_asset_prop zl  on zl.code=cast(m.u_lx as varchar(255))\n" +
                "left join fg_simple_data zt on zt.phid=m.u_zt\n" +
                "left join fg_simple_data zk on zk.phid=m.u_zk\n" +
                "left join project_table pt on pt.phid=m.pc\n" +
                "left join project_table pta on pta.phid=m.u_cq where m.bill_no=?";

        Asset device =jdbcTemplate.queryForObject(sql,param,(rs, rowNum) -> {
            Asset asset = new Asset();
            asset.setBill_no(rs.getString("设备编号"));
            asset.setU_ly(rs.getString("设备来源"));
            asset.setU_sbmc(rs.getString("设备名称"));
            asset.setU_lx(rs.getString("设备种类"));
            asset.setU_gg(rs.getString("规格"));
            asset.setU_cj(rs.getString("生产厂家"));
            asset.setU_ccrq(rs.getString("出厂日期"));
            asset.setU_yz(rs.getDouble("原值"));
            asset.setU_zt(rs.getString("状态"));
            asset.setU_zk(rs.getString("状况"));
            asset.setPc(rs.getString("当前使用项目"));
            asset.setU_jcrq(rs.getString("进场日期"));
            asset.setU_cq(rs.getString("资产所属项目"));
            return asset;
        });

        return device;
    }

    public List<TransformRecord> getRecord(Object[] param){
        // 调拨记录查询
        String sql = "select m.phid,m.bill_no '设备编号',convert(varchar(100), d.u_dbrq, 23) '调拨日期',  d.remarks\n" +
                "from p_form0000700065_d d" +
                " left join p_form0000700065_m m on d.m_code=m.phid where m.bill_no = ?";
        List<TransformRecord> transformRecords = jdbcTemplate.query(sql,param,(rs, rowNum) -> {
            TransformRecord transformRecord = new TransformRecord();
            transformRecord.setBill_no(rs.getString("设备编号"));
            transformRecord.setDbrq(rs.getString("调拨日期"));
            transformRecord.setRemarks(rs.getString("remarks"));
            return transformRecord;
        });

        return transformRecords;
    }
}
