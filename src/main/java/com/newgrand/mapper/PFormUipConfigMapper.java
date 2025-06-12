package com.newgrand.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.newgrand.model.I8FileInfo;
import com.newgrand.model.PFormUipConfig;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import javax.annotation.Resource;
import java.util.List;
import java.util.Map;

/**
 * @Author: zhanglixin
 * @Data: 2024/4/15 19:17
 * @Description: TODO
 */
@Resource
@Mapper
public interface PFormUipConfigMapper extends BaseMapper<PFormUipConfig> {
    @Update("update ${tableQuery} set user_push_flag=#{userNcFlag},user_push_time=#{userNcTime},user_push_msg=#{userNcMsg},user_ncpk_bill=#{userNcpkBill},user_nc_billno=#{userNcBillno} where phid=#{billphid}")
    int updateSystemTabInfoByPhid(@Param("tableQuery") String tableQuery, @Param("billphid") String billphid, @Param("userNcFlag") String userNcFlag, @Param("userNcTime") String userNcTime, @Param("userNcMsg") String userNcMsg, @Param("userNcpkBill") String userNcpkBill, @Param("userNcBillno") String userNcBillno);

    @Update("update ${tableQuery} set u_push_flag=#{userNcFlag},u_push_time=#{userNcTime},u_push_msg=#{userNcMsg},u_ncpk_bill=#{userNcpkBill},u_nc_billno=#{userNcBillno} where phid=#{billphid}")
    int updatePformTabInfoByPhid(@Param("tableQuery") String tableQuery,@Param("billphid") String billphid, @Param("userNcFlag") String userNcFlag, @Param("userNcTime") String userNcTime, @Param("userNcMsg") String userNcMsg, @Param("userNcpkBill") String userNcpkBill, @Param("userNcBillno") String userNcBillno);

    @Select("select temp.* from (${tableQuery}) temp where temp.phid=#{billphid} order by temp.xh")
    List<Map<String,Object>> getQueryData(@Param("tableQuery") String tableQuery, @Param("billphid") String billphid);

    @Select("select temp.* from (${tableQuery}) temp where temp.phid=#{billphid}")
    List<Map<String,Object>> getQueryDataNoXh(@Param("tableQuery") String tableQuery, @Param("billphid") String billphid);

    @Select("select temp.* from (${tableQuery}) temp where temp.phid=#{billphid}")
    List<I8FileInfo> getQueryFileData(@Param("tableQuery") String tableQuery, @Param("billphid") String billphid);

    @Update("update ${tableQuery} set user_nc_approvestatus=#{approvestatus},user_nc_billstatus=#{billstatus},user_nc_settleflag=#{settleflag} where user_nc_billno=#{ncbillno}")
    int updateSystemQueryDataByBillno(@Param("tableQuery") String tableQuery,@Param("ncbillno") String ncbillno,@Param("billstatus") String billstatus,@Param("approvestatus") String approvestatus,@Param("settleflag") String settleflag);

    @Update("update ${tableQuery} set u_nc_approvestatus=#{approvestatus},u_nc_billstatus=#{billstatus},u_nc_settleflag=#{settleflag} where u_nc_billno=#{ncbillno}")
    int updatePFormQueryDataByBillno(@Param("tableQuery") String tableQuery,@Param("ncbillno") String ncbillno,@Param("billstatus") String billstatus,@Param("approvestatus") String approvestatus,@Param("settleflag") String settleflag);

    @Update("update ${tableQuery} set user_nc_billno=null,user_push_flag=null,user_push_time=null,user_ncpk_bill=null,user_push_msg=null where phid=#{phid}")
    int updateSystemPushDataByPhid(@Param("tableQuery") String tableQuery,@Param("phid") Long phid);

    @Update("update ${tableQuery} set u_nc_billno=null,u_push_flag=null,u_push_time=null,u_ncpk_bill=null,u_push_msg=null where phid=#{phid}")
    int updatePFormPushDataByPhid(@Param("tableQuery") String tableQuery,@Param("phid") Long phid);

    @Update("update fg3_enterprise set user_push_flag = #{user_push_flag} where phid=#{phid}")
    int updateCustomerPushDataByPhid(@Param("user_push_flag") String user_push_flag,@Param("phid") String phid);
}
