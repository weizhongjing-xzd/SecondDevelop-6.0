package com.newgrand.service;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.newgrand.domain.model.Gl3Voucher;
import com.newgrand.mapper.Gl3VoucherMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Async
@Service
@Slf4j
@RequiredArgsConstructor
public class AsyncService {

    private final Gl3VoucherMapper gl3VoucherMapper;

    @Async
    public void updateVoucherPushStatus(String phid,String status,String id,String code,String message){
        LambdaUpdateWrapper<Gl3Voucher> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(Gl3Voucher::getPhid,phid)
                .set(Gl3Voucher::getUser_fhid,id)
                .set(Gl3Voucher::getUser_tszt,status)
                .set(Gl3Voucher::getUser_fhxx,message)
                .set(Gl3Voucher::getUser_fhpzh,code);
        gl3VoucherMapper.update(null,wrapper);
    }

}
