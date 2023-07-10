CREATE TABLE hrorgdept
(
	pk varchar2(100) PRIMARY key,
	code varchar2(20),
	name varchar2(300),
	codevalue varchar2(300),
	pkfather varchar2(100),
	codefather varchar2(100),
	isactive varchar2(2),
	orgtype varchar2(2)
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