package com.newgrand.domain.dto;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;

/**
 * 外部系统推送员工入参（与 i8 saveEmpRecord 字段一致）
 */
@Data
@ApiModel(value = "员工信息接收", description = "16 个必填字段，对应 i8 saveEmpRecord 的 BasicInfoData 与 LinkInfoData.Mobile1")
public class HrEmpReceiveRequest {

    @NotBlank
    @ApiModelProperty(value = "员工编码 BillNo", required = true, example = "20261201")
    private String billNo;

    @NotBlank
    @ApiModelProperty(value = "员工姓名 CName", required = true, example = "张三")
    private String cName;

    @NotBlank
    @ApiModelProperty(value = "人员性别 SexNo", required = true, example = "1")
    private String sexNo;

    @NotBlank
    @ApiModelProperty(value = "年龄 MyAge", required = true, example = "31")
    private String myAge;

    @NotBlank
    @Pattern(regexp = "01|02|03", message = "员工类型编码仅支持 01(全职)、02(退休返聘)、03(劳务派遣)")
    @ApiModelProperty(value = "员工类型编码：01全职，02退休返聘，03劳务派遣（保存时查 hr3_epm_type 转 PhId）", required = true, example = "01")
    private String empType;

    @NotBlank
    @ApiModelProperty(value = "证件类型 CardType", required = true, example = "113")
    private String cardType;

    @NotBlank
    @ApiModelProperty(value = "证件号码 CardNo", required = true, example = "002124521")
    private String cardNo;

    @NotBlank
    @ApiModelProperty(value = "出生日期 Birthday", required = true, example = "1994-12-14")
    private String birthday;

    @NotBlank
    @ApiModelProperty(value = "员工状态 EmpStatus", required = true, example = "32")
    private String empStatus;

    @NotBlank
    @ApiModelProperty(value = "编制组织编码（fg_orglist.ocode），保存时转 CBoo PhId", required = true, example = "V00")
    private String cBoo;

    @NotBlank
    @ApiModelProperty(value = "编制部门编码（fg_orglist.ocode），保存时转 Dept PhId", required = true, example = "V00.11")
    private String dept;

    @NotBlank
    @ApiModelProperty(value = "职务 user_zw（PhId）", required = true, example = "270000000000003")
    private String userZw;

    @NotBlank
    @ApiModelProperty(value = "层级 user_cj（PhId）", required = true, example = "270000000000004")
    private String userCj;

    @NotBlank
    @ApiModelProperty(value = "主要岗位 user_zygw（PhId）", required = true, example = "270000000000470")
    private String userZygw;

    @NotBlank
    @ApiModelProperty(value = "入职日期 CDt", required = true, example = "2026-11-18")
    private String cDt;

    @NotBlank
    @ApiModelProperty(value = "联系手机 Mobile1", required = true, example = "13107752525")
    private String mobile1;
}