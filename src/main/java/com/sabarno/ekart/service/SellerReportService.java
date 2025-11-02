package com.sabarno.ekart.service;

import com.sabarno.ekart.entity.Seller;
import com.sabarno.ekart.entity.SellerReport;

public interface SellerReportService {

    SellerReport getSellerReport(Seller seller);
    SellerReport updateSellerReport(SellerReport sellerReport);
}
