package com.newgrand.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.newgrand.domain.dbo.*;
import com.newgrand.domain.model.ChangeOrderModel;
import com.newgrand.domain.model.PurchaseOrderInsertModel;
import com.newgrand.domain.model.PurchaseOrderModel;
import com.newgrand.mapper.*;
import com.newgrand.service.IPurchaseOrderService;
import com.newgrand.utils.StringUtils;
import com.newgrand.utils.exception.NGException;
import com.newgrand.utils.uuid.SnowflakeIdWorker;
import org.checkerframework.checker.units.qual.A;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.Assert;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class PurchaseOrderServiceImpl implements IPurchaseOrderService {

    @Autowired
    FgOrglistMapper orglistDao;

    @Autowired
    NationMapper nationMapper;

    @Autowired
    Fg3EnterpriseMapper enterpriseMapper;

    @Autowired
    FgFcurMapper fcurMapper;

    @Autowired
    HrEpmMainMapper epmMainMapper;

    @Autowired
    PFormPurchaseOrderMapper orderMapper;

    @Autowired
    PFormPurchaseOrderDMapper orderDMapper;

    SnowflakeIdWorker idWorker = new SnowflakeIdWorker(0, 0);

    @Override
    @Transactional
    public boolean save(PurchaseOrderModel orderModel) {

        Long orderPhid = idWorker.nextId();
        if (null != orderModel.getU_purchasing_group()){
            //处理采购组
            QueryWrapper<FgOrglistEntity> queryWrapper = new QueryWrapper();
            queryWrapper.eq("ocode",orderModel.getU_purchasing_group().toString());
            List<FgOrglistEntity> list = orglistDao.selectList(queryWrapper);
            if (null != list && list.size() > 0){
                orderModel.setU_purchasing_group(list.get(0).getPhid());
            }else {
                throw new NGException("采购组查询失败:" + orderModel.getU_purchasing_group());
            }
        }else {
            throw new NGException("采购组查询失败");
        }

        if (null != orderModel.getU_purchasing_group1()){
            //处理采购组
            QueryWrapper<FgOrglistEntity> queryWrapper1 = new QueryWrapper();
            queryWrapper1.eq("ocode",orderModel.getU_purchasing_group1().toString());
            List<FgOrglistEntity> list = orglistDao.selectList(queryWrapper1);
            if (null != list && list.size() > 0){
                orderModel.setU_purchasing_group1(list.get(0).getPhid());
            }else {
                throw new NGException("采购组查询失败:" + orderModel.getU_purchasing_group1());
            }
        }else {
            throw new NGException("采购组查询失败");
        }

        if (null != orderModel.getU_country()){
            //国家/地区
            QueryWrapper<NationEntity> queryWrapper = new QueryWrapper();
            queryWrapper.eq("nationno",orderModel.getU_country().toString());
            List<NationEntity> list = nationMapper.selectList(queryWrapper);
            if (null != list && list.size() > 0){
                orderModel.setU_country(list.get(0).getPhid().toString());
            }else {
                throw new NGException("国家/地区查询失败:" + orderModel.getU_country());
            }
        }else {
            throw new NGException("国家/地区查询失败");
        }

        if (null != orderModel.getU_company()){
            //公司名称
            QueryWrapper<Fg3EnterpriseEntity> queryWrapper = new QueryWrapper();
            queryWrapper.eq("compno",orderModel.getU_company().toString());
            List<Fg3EnterpriseEntity> list = enterpriseMapper.selectList(queryWrapper);
            if (null != list && list.size() > 0){
                orderModel.setU_company(list.get(0).getPhid());
            }else {
                throw new NGException("公司名称查询失败:" + orderModel.getU_company());
            }
        }else {
            throw new NGException("公司名称查询失败");
        }


        if (null != orderModel.getU_quote_currency()){
            //报价币别
            QueryWrapper<FgFcurEntity> queryWrapper = new QueryWrapper();
            queryWrapper.eq("fc_code",orderModel.getU_quote_currency().toString());
            List<FgFcurEntity> list = fcurMapper.selectList(queryWrapper);
            if (null != list && list.size() > 0){
                orderModel.setU_quote_currency(list.get(0).getPhid().toString());
            }else {
                throw new NGException("报价币别查询失败:" + orderModel.getU_quote_currency());
            }
        }else {
            throw new NGException("报价币别查询失败");
        }
        if (null != orderModel.getU_currency()){
            //结算币别
            QueryWrapper<FgFcurEntity> queryWrapper = new QueryWrapper();
            queryWrapper.eq("fc_code",orderModel.getU_currency().toString());
            List<FgFcurEntity> list = fcurMapper.selectList(queryWrapper);
            if (null != list && list.size() > 0){
                orderModel.setU_currency(list.get(0).getPhid().toString());
            }else {
                throw new NGException("结算币别查询失败:" + orderModel.getU_currency());
            }
        }else {
            throw new NGException("结算币别查询失败:");

        }

        if (null != orderModel.getDetails() && orderModel.getDetails().size() > 0){
            //提报部门,提报人 代理申报部门
            //
            for (PFormPurchaseOrderDEntity orderDEntity : orderModel.getDetails()){

                // 提报部门
                if (null != orderDEntity.getU_reporting_department()){
                    QueryWrapper<FgOrglistEntity> queryWrapper = new QueryWrapper();
                    queryWrapper.eq("ocode",orderDEntity.getU_reporting_department().toString());
                    List<FgOrglistEntity> list = orglistDao.selectList(queryWrapper);
                    if (null != list && list.size() > 0){
                        orderModel.setU_purchasing_group1(list.get(0).getPhid());
                    }else {
                        throw new NGException("提报部门查询失败:" + orderDEntity.getU_reporting_department());
                    }
                }else {
                    throw new NGException("提报部门查询失败");
                }

                //提报人
                if (null != orderDEntity.getU_submitter()){
                    QueryWrapper<HrEpmMainEntity> queryWrapper = new QueryWrapper();
                    queryWrapper.eq("cno",orderDEntity.getU_submitter().toString());
                    List<HrEpmMainEntity> list = epmMainMapper.selectList(queryWrapper);
                    if (null != list && list.size() > 0){
                        orderModel.setU_purchasing_group1(list.get(0).getPhid());
                    }else {
                        throw new NGException("提报人查询失败:" + orderDEntity.getU_submitter());
                    }
                }else {
                    throw new NGException("提报人查询失败");
                }

                // 代理申报部门
                if (null != orderDEntity.getU_agency_department()){
                    QueryWrapper<FgOrglistEntity> queryWrapper = new QueryWrapper();
                    queryWrapper.eq("ocode",orderDEntity.getU_agency_department().toString());
                    List<FgOrglistEntity> list = orglistDao.selectList(queryWrapper);
                    if (null != list && list.size() > 0){
                        orderModel.setU_purchasing_group1(list.get(0).getPhid());
                    }else {
                        throw new NGException("代理申报部门查询失败:" + orderDEntity.getU_agency_department());
                    }
                }else {
                    throw new NGException("代理申报部门查询失败");
                }
                orderDEntity.setM_code(orderPhid);
                orderDEntity.setPhid(idWorker.nextId());
                orderDMapper.insert(orderDEntity);
            }
        }

        PurchaseOrderInsertModel insertModel = new PurchaseOrderInsertModel();
        BeanUtils.copyProperties(orderModel,insertModel);
        insertModel.setU_quote_currency(Long.parseLong(orderModel.getU_quote_currency()));
        insertModel.setU_currency(Long.parseLong(orderModel.getU_currency()));
        insertModel.setU_country(Long.parseLong(orderModel.getU_country()));
        insertModel.setPhid(orderPhid);
        insertModel.setDetails(null);
        return orderMapper.insert(insertModel) > 0 ? true : false;
    }

    @Override
    public int cntpaym(ChangeOrderModel orderModel) {
        QueryWrapper<PFormPurchaseOrderEntity> orderWapper = new QueryWrapper<>();
        orderWapper.eq("bill_no",orderModel.getBill_no());
        List<PFormPurchaseOrderEntity> orderList = orderMapper.selectList(orderWapper);
        PFormPurchaseOrderEntity orderMode;
        if (null == orderList && orderList.size() == 0){
            throw new NGException("采购订单查询异常");
        }
        orderMode = orderList.get(0);

        QueryWrapper<PFormPurchaseOrderDEntity> detailWapper = new QueryWrapper<>();
        detailWapper.eq("M_CODE",orderMode.getPhid());
        List<PFormPurchaseOrderDEntity> orderDList = orderDMapper.selectList(detailWapper);
        if (null == orderDList && orderDList.size() == 0){
            throw new NGException("采购订单明细查询异常");
        }
        List<Long> detailIdList = orderDList.stream().map(PFormPurchaseOrderDEntity::getPhid).collect(Collectors.toList());
        return orderDMapper.updateStatusList(detailIdList);
    }
}
