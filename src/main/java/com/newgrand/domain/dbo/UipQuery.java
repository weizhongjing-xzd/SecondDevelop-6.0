package com.newgrand.domain.dbo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@TableName("uip_query")
public class UipQuery implements Serializable {

	@TableId
	private String phid;

	private String pphid;

	private String bill_no;

	private String title;

	private String formtype;

	private String asname;

	private String tablename;

	private String ssourl;

	private String sqlstr;

	private java.util.Date ng_update_dt;

	private java.util.Date ng_insert_dt;

}
