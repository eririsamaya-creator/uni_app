package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.service.AmapGeoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/public/geo")
public class PublicGeoController {

    @Autowired
    private AmapGeoService amapGeoService;

    @GetMapping("/regeo")
    public Result<?> regeo(
            @RequestParam double longitude,
            @RequestParam double latitude,
            @RequestParam(defaultValue = "base") String extensions,
            @RequestParam(defaultValue = "1200") int radius) {
        try {
            return Result.success(amapGeoService.regeo(longitude, latitude, extensions, radius));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
