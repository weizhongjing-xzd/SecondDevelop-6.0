

CREATE TABLE sec_dev_task_msg(
	phid varchar2(45) PRIMARY KEY,
	taskid varchar2(20),
	userid varchar2(20),
	status varchar2(8),
	url varchar2(1000),
	dbname varchar2(7),
	pushadd varchar2(1) DEFAULT '0',
	pushaddtime varchar2(25),
	pushdone varchar2(1) DEFAULT '0',
	pushdonetime varchar2(25),
	pushdel varchar2(1) DEFAULT '0',
	pushdeltime varchar2(25)
)





























CREATE TABLE hrorgdept
(
    uuid varchar(100) PRIMARY key,
	pk varchar(100),
	code varchar(100),
	name varchar(300),
	codevalue varchar(300),
	pkfather varchar(100),
	codefather varchar(100),
	isactive varchar(2),
	orgtype varchar(2),
	showorder varchar(2),
	user_br_id varchar(100),
	isadminorgunit varchar(2),
	issealupadmin varchar(2),
	iscompanyorgunit varchar(2),
	issealupcompany varchar(2),
	iscostcenterorgunit varchar(2),
	issealupcost varchar(2),
	isousealup varchar(2),
    lastupdatetime varchar(30)
)


drop view hrorgdepttree;
create view hrorgdepttree
as
WITH TREE AS( --创建一个虚拟表
SELECT * FROM hrorgdept --指定需要查询的表
WHERE pk = '00000000-0000-0000-0000-000000000000CCE7AED4' -- 指定父节点条件
UNION ALL --联合查询
SELECT hrorgdept.* FROM hrorgdept,TREE
WHERE TREE.pk = hrorgdept.pkfather
)
SELECT * FROM TREE;

CREATE TABLE hrstation
(
    uuid varchar(100) PRIMARY key,
	pk varchar(100),
	code varchar(100),
	name varchar(300),
	pkfather varchar(100),
	codefather varchar(100),
	isactive varchar(2),
	deptid varchar(100),
	isrespposition varchar(2),
	flastUpdateTime varchar(30)
)

drop view hrstationtree;
create view hrstationtree
as
WITH TREE AS( --创建一个虚拟表
SELECT * FROM hrstation --指定需要查询的表
WHERE pk = '8N+yJuP8QjyTKme9RrpIDXSuYS4=' -- 指定父节点条件
UNION ALL --联合查询
SELECT hrstation.* FROM hrstation,TREE
WHERE TREE.pk = hrstation.pkfather
)
SELECT * FROM TREE;


推送金蝶客户视图
create view sec_dev_eas_customer
as
select fc.phid,fc.ent_id,'' as number,fe.compname as name,'01' as CU,'BF0C040E' as bostype,
'4' as op,'' as creator,'' as createTime,'1' as usedStatus,'0' as version,
case fe.fromtype when 'org' then '1' else '0' end as isInternalCompany,
case fe.fromtype when 'org' then fe.compno else '' end as internalCompany,
fe.unisocialcredit as taxRegisterNo,'' as taxPayerType,'' as customerKind,'' as invoiceType,
case when fe.fromtype='org' then 'KH-02' when fe.person_flg='1' then 'KH-0102' else 'KH-0101' end as browseGroup
from fg3_customfile fc
left join fg3_enterprise fe on fe.phid=fc.ent_id

推送金蝶供应商视图
create view sec_dev_eas_supply
as
select fc.phid,fc.ent_id,'' as number,fe.compname as name,'01' as CU,'37C67DFC' as bostype,
'4' as op,'' as creator,'' as createTime,'1' as usedStatus,'0' as version,
case fe.fromtype when 'org' then '1' else '0' end as isInternalCompany,
case fe.fromtype when 'org' then fe.compno else '' end as internalCompany,
fe.unisocialcredit as taxRegisterNo,'' as taxPayerType,'' as customerKind,'' as invoiceType,
case when fe.fromtype='org' then 'GYS-02' when fe.person_flg='1' then 'GYS-0102' else 'GYS-0101' end as browseGroup
from fg3_supplyfile fc
left join fg3_enterprise fe on fe.phid=fc.ent_id

推送金蝶核算项目视图
create view sec_dev_eas_project
as
select pt.phid,pt.pc_no as number,pt.project_name as name,'FZZ-008' as group,fo.ocode as company,'' as parent
from project_table pt
left join fg_orglist fo on pt.cat_phid=fo.phid

凭证视图
ALTER view [dbo].[i8voucher_bussiness] as
select distinct itf.filltable,idb.bizpk,CONVERT(varchar(100), iad.dealdt, 23) as voucherdate,
iad.dealnum,iad.ocode,iad.tr_type as trtype
from iad_document iad
inner join iad_document_bill idb
on iad.phid=idb.docphid
inner join iad_template_fill itf
on iad.tempphid=itf.tempphid
and itf.backtype=0 and iad.dealdt is not null and itf.fillpkcol='phid'
GO