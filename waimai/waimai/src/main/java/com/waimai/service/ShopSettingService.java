package com.waimai.service;

import com.waimai.constant.AuditConstants;
import com.waimai.entity.SellerAuditItem;
import com.waimai.entity.ShopSetting;
import com.waimai.repository.SellerAuditItemRepository;
import com.waimai.repository.ShopSettingRepository;
import com.waimai.repository.UserRepository;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Date;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * 店铺设置服务类
 */
@Service
public class ShopSettingService {

    @Autowired
    private ShopSettingRepository shopSettingRepository;

    @Autowired
    private SellerAuditItemRepository sellerAuditItemRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    @Lazy
    private SellerAuditService sellerAuditService;

    @Autowired
    private ObjectMapper objectMapper;

    /**
     * 获取店铺设置
     * @param sellerId 商家用户ID
     * @return 店铺设置
     */
    public ShopSetting getShopSetting(Long sellerId) {
        // 根据商家用户ID获取店铺设置
        ShopSetting shopSetting = shopSettingRepository.findBySellerId(sellerId);
        // 如果没有找到，返回一个空的店铺设置对象
        if (shopSetting == null) {
            shopSetting = new ShopSetting();
            shopSetting.setStatus(1);
            shopSetting.setSellerId(sellerId);
        }
        return shopSetting;
    }

    /**
     * 更新店铺设置
     * @param shopSetting 店铺设置
     * @return 更新后的店铺设置
     */
    @Transactional
    public ShopSetting updateShopSetting(ShopSetting shopSetting) {
        ShopSetting existingSetting = getShopSetting(shopSetting.getSellerId());
        if (existingSetting != null && existingSetting.getId() != null) {
            if (existingSetting.getAuditStatus() != null && existingSetting.getAuditStatus() == 1) {
                try {
                    sellerAuditService.enqueueShopUpdate(shopSetting.getSellerId(), existingSetting.getId(), shopSetting);
                } catch (Exception e) {
                    throw new RuntimeException("提交审核失败：" + e.getMessage());
                }
                throw new RuntimeException(AuditConstants.PENDING_SHOP_UPDATE_MESSAGE);
            }
            existingSetting.setName(shopSetting.getName());
            existingSetting.setImage(shopSetting.getImage());
            existingSetting.setDescription(shopSetting.getDescription());
            if (shopSetting.getLongitude() != null) {
                existingSetting.setLongitude(shopSetting.getLongitude());
            }
            if (shopSetting.getLatitude() != null) {
                existingSetting.setLatitude(shopSetting.getLatitude());
            }
            if (shopSetting.getGeoAddress() != null) {
                existingSetting.setGeoAddress(shopSetting.getGeoAddress());
            }
            if (shopSetting.getCanteenAddress() != null) {
                existingSetting.setCanteenAddress(shopSetting.getCanteenAddress());
            }
            existingSetting.setAuditStatus(0);
            existingSetting.setUpdateTime(new Date());
            existingSetting.setUpdateUser(shopSetting.getUpdateUser());
            return shopSettingRepository.save(existingSetting);
        } else {
            shopSetting.setCreateTime(new Date());
            shopSetting.setUpdateTime(new Date());
            shopSetting.setStatus(1);
            shopSetting.setAuditStatus(0);
            return shopSettingRepository.save(shopSetting);
        }
    }

    @Transactional
    public void applyQueuedShopUpdate(String payloadJson, Long adminUserId) throws Exception {
        Map<String, Object> root = objectMapper.readValue(payloadJson, new TypeReference<>() {});
        @SuppressWarnings("unchecked")
        Map<String, Object> m = (Map<String, Object>) root.get("shop");
        Long id = ((Number) m.get("id")).longValue();
        ShopSetting s = shopSettingRepository.findById(id).orElseThrow(() -> new RuntimeException("店铺不存在"));
        s.setName((String) m.get("name"));
        s.setImage(m.get("image") != null ? String.valueOf(m.get("image")) : null);
        s.setDescription(m.get("description") != null ? String.valueOf(m.get("description")) : null);
        if (m.get("longitude") != null) {
            s.setLongitude(((Number) m.get("longitude")).doubleValue());
        }
        if (m.get("latitude") != null) {
            s.setLatitude(((Number) m.get("latitude")).doubleValue());
        }
        if (m.get("geoAddress") != null) {
            s.setGeoAddress(String.valueOf(m.get("geoAddress")));
        }
        if (m.get("canteenAddress") != null) {
            s.setCanteenAddress(String.valueOf(m.get("canteenAddress")));
        }
        if (m.get("status") != null) {
            s.setStatus(((Number) m.get("status")).intValue());
        }
        s.setAuditStatus(1);
        s.setUpdateTime(new Date());
        s.setUpdateUser(adminUserId);
        shopSettingRepository.save(s);
    }

    /**
     * 保存店铺设置
     * @param shopSetting 店铺设置
     * @return 保存后的店铺设置
     */
    public ShopSetting saveShopSetting(ShopSetting shopSetting) {
        return shopSettingRepository.save(shopSetting);
    }
    
    /**
     * 获取所有店铺设置
     * @return 店铺设置列表
     */
    public java.util.List<ShopSetting> getAllShopSettings() {
        return shopSettingRepository.findAllByStatusOrderByIdAsc(1);
    }

    /** 买家首页：仅已通过平台审核的店铺 */
    public java.util.List<ShopSetting> findApprovedForBuyers() {
        return shopSettingRepository.findAllApprovedForBuyers();
    }

    public List<ShopSetting> findPendingAuditShops() {
        LinkedHashMap<Long, ShopSetting> byId = new LinkedHashMap<>();
        for (ShopSetting s : shopSettingRepository.findAllByAuditStatusOrderByIdAsc(0)) {
            byId.put(s.getId(), s);
        }
        List<SellerAuditItem> pendingShopEdits = sellerAuditItemRepository.findByStatusAndBizTypeOrderByCreateTimeAsc(
                SellerAuditItem.STATUS_PENDING, SellerAuditService.BIZ_SHOP_UPDATE);
        for (SellerAuditItem it : pendingShopEdits) {
            shopSettingRepository.findById(it.getRefId()).ifPresent(sh -> byId.putIfAbsent(sh.getId(), sh));
        }
        return new ArrayList<>(byId.values());
    }

    @Transactional
    public ShopSetting auditShop(Long shopId, Integer auditStatus, Long adminUserId, String rejectReason) {
        ShopSetting s = shopSettingRepository.findById(shopId).orElseThrow(() -> new RuntimeException("店铺不存在"));
        if (auditStatus == null || (auditStatus != 1 && auditStatus != 2)) {
            throw new RuntimeException("审核状态无效");
        }
        Optional<SellerAuditItem> pendingShopEdit = sellerAuditItemRepository.findFirstBySellerIdAndBizTypeAndRefIdAndStatus(
                s.getSellerId(), SellerAuditService.BIZ_SHOP_UPDATE, shopId, SellerAuditItem.STATUS_PENDING);
        if (pendingShopEdit.isPresent()) {
            try {
                if (auditStatus == 1) {
                    sellerAuditService.approve(pendingShopEdit.get().getId(), adminUserId);
                } else {
                    sellerAuditService.reject(pendingShopEdit.get().getId(), adminUserId, rejectReason);
                }
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage() != null ? e.getMessage() : "审核处理失败");
            }
            return shopSettingRepository.findById(shopId).orElseThrow(() -> new RuntimeException("店铺不存在"));
        }

        s.setAuditStatus(auditStatus);
        if (auditStatus == 2) {
            String t = rejectReason == null ? "" : rejectReason.trim();
            s.setAuditRejectReason(t.isEmpty() ? "未填写具体原因，请联系平台管理员" : (t.length() > 500 ? t.substring(0, 500) : t));
        } else {
            s.setAuditRejectReason(null);
        }
        s.setUpdateTime(new Date());
        s.setUpdateUser(adminUserId);
        ShopSetting saved = shopSettingRepository.save(s);
        if (auditStatus == 1) {
            userRepository.findById(saved.getSellerId()).ifPresent(u -> {
                u.setStatus(1);
                userRepository.save(u);
            });
        }
        return saved;
    }

    /**
     * 根据ID获取店铺设置
     * @param id 店铺ID
     * @return 店铺设置
     */
    public ShopSetting getShopSettingById(Long id) {
        return shopSettingRepository.findById(id).orElse(null);
    }
}
