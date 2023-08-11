package com.newgrand.service;

/**
 * @Author: zhanglixin
 * @Data: 2022/9/17 11:07
 * @Description: 推送NCC凭证
 */

public interface NccVoucherService {
    String VoucherAdd(String voucherId, String type, String uyear, String date1, String baseCode, String org, String loginId);
    String VoucherDel(String voucherId, String type, String uyear, String date1, String baseCode, String org, String loginId);
}
