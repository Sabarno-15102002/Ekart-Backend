package com.sabarno.ekart.service.impl;

import org.springframework.beans.factory.annotation.Autowired;

import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.entity.SellerReport;
import com.sabarno.ekart.repository.SellerReportRepository;
import com.sabarno.ekart.service.SellerReportService;

public class SellerReportServiceImpl implements SellerReportService{

    @Autowired
    private SellerReportRepository sellerReportRepository;

    @Override
    public SellerReport getSellerReport(Seller seller) {
        
        SellerReport sr = sellerReportRepository.findBySellerId(seller.getId());
        if(sr == null){
            sr = new SellerReport();
            sr.setSeller(seller);
            sr = sellerReportRepository.save(sr);
        }
        return sr;
    }

    @Override
    public SellerReport updateSellerReport(SellerReport sellerReport) {
        return sellerReportRepository.save(sellerReport);
    }

}
