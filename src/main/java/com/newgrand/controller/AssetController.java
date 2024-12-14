package com.newgrand.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.ModelAndView;

import javax.sql.DataSource;
import com.newgrand.service.impl.Assetservice;
import com.newgrand.model.Asset;
import com.newgrand.model.TransformRecord;

import java.util.List;

@Controller
@RequestMapping({"/code"})
public class AssetController {
    private final Assetservice assetservice;

    @Autowired
    public AssetController(DataSource dataSource, Assetservice assetservice) {
        JdbcTemplate jdbcTemplate = new JdbcTemplate(dataSource);
        this.assetservice = assetservice;
    }

    @RequestMapping("/id")
    public ModelAndView handleRequest(@RequestParam(name="bill_no",required=false) String bill_no){
        ModelAndView modelAndView = new ModelAndView("index");

        if(bill_no!=null){
            Object[] params = {bill_no};

            Asset asset = assetservice.getInfo(params);
            modelAndView.addObject("asset",asset);

            List<TransformRecord> transformRecords = assetservice.getRecord(params);
            modelAndView.addObject("transformRecords",transformRecords);
        }
        return modelAndView;
    }
}