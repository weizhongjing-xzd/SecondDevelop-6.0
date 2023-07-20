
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