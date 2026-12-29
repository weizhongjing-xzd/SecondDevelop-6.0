接口文档：
  - 员工信息接收：api/员工信息接收接口.md
  - 在线调试：启动后访问 /eton/doc.html（Knife4j）

共享服务中心 CGI 鉴权（合同推送前置）：
  - 配置 srt.cgi.base-url / app-key / app-secret
  - 注入 SrtAccessTokenService，调用 getAccessToken() 作为请求头 X-Srt-Authorization

交工主合同推送（CGI 1.3）：
  - GET /eton/Contract/Jg/main/push?phid={pcm3_cnt_m.phid}
  - 前置条件 pcm3_cnt_m.app_status=1 且 user_zdxm=8
  - 配置 srt.cgi.*；附件 fileUrl 用 i8.contract-attachment-file-base-url（/file/{asr_fid}.{后缀}?asr_fid=）
  - typeGroupCode/typeDataCode：推送前调 CGI 1.1（groupCode、typeList.code），与 i8 cnt_type 无关；取不到传空

交工人员库同步（Wise-HR findAllPersonInfo + 子接口，直插 8 表）：
  - POST /eton/HR/Emp/syncFromJg  无 Body；分页拉全量人员列表
  - 按 credentialsID ↔ hr_epm_main.cardno 查重
  - 已存在：直更交工映射列（main/base/link）+ 子表删后按子接口重插；i8 独有字段不动
  - 不存在：新增 8 表，phid 使用雪花（NewPhidUtils），不调 i8 GetBillIdIncrease
  - 配置 jg.wise-hr.base-url、authorization、find-all-person-info-path、page-size、max-pages
  - 政治面貌 findAllPolitical 现网 404 时暂跳过（JgWiseHrEmpDbWriterImpl.SYNC_POLITICAL_FROM_JG=false），不删不写 hr_epm_party_relation
  - 直插 8 表逻辑在 JgWiseHrEmpDbWriter，由 syncFromJg 调用
  - POST /eton/HR/Emp/receive 仍为 saveEmpRecord 单条接收

交工变更合同推送（CGI 1.6）：
  - GET /eton/Contract/Jg/change/push?phid={pcm3_cnt_change_m.phid}
  - 前置条件 pcm3_cnt_change_m.app_status=1 且 user_zdxm=8（变更单无 user_zdxm 时取原合同 pcm3_cnt_m）
  - 配置 srt.cgi.change-contract-push-jg-path、change-contract-push-jt-path、i8.ip（附件 asr_table=pcm3_cnt_change_m）
  - 字段映射见需求 Excel「接口二（合同变更）」

工作流待办中间表创建语句

CREATE TABLE sec_dev_task_msg(
	phid varchar2(35) PRIMARY KEY,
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


