package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.service.SellerAuditService;
import com.waimai.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/seller/audit")
public class SellerAuditController {

    @Autowired
    private SellerAuditService sellerAuditService;

    @Autowired
    private UserService userService;

    @GetMapping("/items")
    public Result<?> listItems(@RequestParam Long sellerId) {
        try {
            if (sellerId == null || !userService.userHasRole(sellerId, "SELLER")) {
                return Result.error("需要商家身份");
            }
            return Result.success(sellerAuditService.listForSeller(sellerId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
