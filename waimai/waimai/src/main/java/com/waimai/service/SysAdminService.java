package com.waimai.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.waimai.dto.AdminUserManageVo;
import com.waimai.dto.AdminUserUpdateRequest;
import com.waimai.dto.AdminShopManageVo;
import com.waimai.dto.GoodsAuditLineVo;
import com.waimai.dto.OrderFeedbackDetailVo;
import com.waimai.dto.OrderFeedbackListVo;
import com.waimai.dto.RiderUserPendingVo;
import com.waimai.dto.SellerAuditItemVo;
import com.waimai.dto.SetmealDTO;
import com.waimai.dto.SetmealDishDTO;
import com.waimai.dto.ShopPendingAuditVo;
import com.waimai.dto.SortCategoryPendingAuditVo;
import com.waimai.dto.SellerUserPendingVo;
import com.waimai.entity.Category;
import com.waimai.entity.Dish;
import com.waimai.entity.Role;
import com.waimai.entity.SellerAuditItem;
import com.waimai.entity.Setmeal;
import com.waimai.entity.ShopSetting;
import com.waimai.entity.SortCategory;
import com.waimai.entity.User;
import com.waimai.repository.CategoryRepository;
import com.waimai.repository.DishRepository;
import com.waimai.repository.SellerAuditItemRepository;
import com.waimai.repository.ShopSettingRepository;
import com.waimai.repository.SetmealRepository;
import com.waimai.repository.SortCategoryRepository;
import com.waimai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SysAdminService {

    @Autowired
    private UserService userService;

    @Autowired
    private ShopSettingService shopSettingService;

    @Autowired
    private DishRepository dishRepository;

    @Autowired
    private SetmealRepository setmealRepository;

    @Autowired
    private CacheService cacheService;

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private SortCategoryRepository sortCategoryRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private OrderFeedbackService orderFeedbackService;

    @Autowired
    private SellerAuditService sellerAuditService;

    @Autowired
    private SellerAuditItemRepository sellerAuditItemRepository;

    @Autowired
    private SetmealService setmealService;

    @Autowired
    private ShopSettingRepository shopSettingRepository;

    @Autowired
    private ObjectMapper objectMapper;

    public List<OrderFeedbackListVo> listOrderFeedbacks(Long adminUserId) {
        assertAdmin(adminUserId);
        return orderFeedbackService.listAllVoForAdmin();
    }

    public OrderFeedbackDetailVo getOrderFeedbackDetail(Long adminUserId, Long feedbackId) {
        assertAdmin(adminUserId);
        return orderFeedbackService.getDetailForAdmin(feedbackId);
    }

    public List<SellerAuditItemVo> listPendingSellerAudits(Long adminUserId) {
        assertAdmin(adminUserId);
        return sellerAuditService.listPendingForAdmin();
    }

    @Transactional
    public void approveSellerAuditItem(Long adminUserId, Long itemId) throws Exception {
        assertAdmin(adminUserId);
        sellerAuditService.approve(itemId, adminUserId);
    }

    @Transactional
    public void rejectSellerAuditItem(Long adminUserId, Long itemId, String reason) {
        assertAdmin(adminUserId);
        sellerAuditService.reject(itemId, adminUserId, reason);
    }

    public void assertAdmin(Long adminUserId) {
        if (adminUserId == null) {
            throw new RuntimeException("未登录或缺少管理员身份，请重新登录后再试");
        }
        if (!userService.userHasRole(adminUserId, "ADMIN")) {
            throw new RuntimeException("需要系统管理员权限");
        }
    }

    /** 管理员：用户列表（用于维护账号信息） */
    public List<AdminUserManageVo> listAllUsersForAdmin(Long adminUserId) {
        assertAdmin(adminUserId);
        List<User> users = userRepository.findAll();
        List<AdminUserManageVo> out = new ArrayList<>();
        for (User u : users) {
            out.add(toAdminUserVo(u));
        }
        return out;
    }

    /** 管理员：店铺监管（店铺 + 菜品/套餐/分类/排序分类） */
    public List<AdminShopManageVo> listShopManageData(Long adminUserId) {
        assertAdmin(adminUserId);
        List<ShopSetting> shops = shopSettingRepository.findAll();
        List<AdminShopManageVo> out = new ArrayList<>();
        for (ShopSetting s : shops) {
            AdminShopManageVo vo = new AdminShopManageVo();
            vo.setShopId(s.getId());
            vo.setSellerId(s.getSellerId());
            vo.setShopName(s.getName());
            vo.setShopImage(s.getImage());
            vo.setGeoAddress(s.getGeoAddress());
            vo.setShopAuditStatus(s.getAuditStatus());
            vo.setShopStatus(s.getStatus());

            for (Dish d : dishRepository.findBySellerIdOrderBySortAsc(s.getSellerId())) {
                AdminShopManageVo.Item it = new AdminShopManageVo.Item();
                it.setId(d.getId());
                it.setName(d.getName());
                it.setStatus(d.getStatus());
                it.setReviewStatus(d.getReviewStatus());
                it.setAuditRejectReason(d.getAuditRejectReason());
                vo.getDishes().add(it);
            }
            for (Setmeal sm : setmealRepository.findBySellerIdOrderBySortAsc(s.getSellerId())) {
                AdminShopManageVo.Item it = new AdminShopManageVo.Item();
                it.setId(sm.getId());
                it.setName(sm.getName());
                it.setStatus(sm.getStatus());
                it.setReviewStatus(sm.getReviewStatus());
                it.setAuditRejectReason(sm.getAuditRejectReason());
                vo.getSetmeals().add(it);
            }
            for (Category c : categoryRepository.findBySellerIdOrderBySortAsc(s.getSellerId())) {
                AdminShopManageVo.Item it = new AdminShopManageVo.Item();
                it.setId(c.getId());
                it.setName(c.getName());
                it.setStatus(c.getStatus());
                it.setReviewStatus(c.getReviewStatus());
                it.setAuditRejectReason(c.getAuditRejectReason());
                vo.getCategories().add(it);
            }
            for (SortCategory sc : sortCategoryRepository.findBySellerIdOrderBySortAsc(s.getSellerId())) {
                AdminShopManageVo.Item it = new AdminShopManageVo.Item();
                it.setId(sc.getId());
                it.setName(sc.getName());
                it.setStatus(1);
                it.setReviewStatus(sc.getReviewStatus());
                it.setAuditRejectReason(sc.getAuditRejectReason());
                vo.getSortCategories().add(it);
            }

            out.add(vo);
        }
        return out;
    }

    @Transactional
    public AdminUserManageVo updateUserForAdmin(Long adminUserId, Long userId, AdminUserUpdateRequest req) {
        assertAdmin(adminUserId);
        User u = userRepository.findById(userId).orElseThrow(() -> new RuntimeException("用户不存在"));
        if (req.getUsername() != null) {
            String username = req.getUsername().trim();
            if (username.isEmpty()) {
                throw new RuntimeException("用户名不能为空");
            }
            User same = userRepository.findByUsername(username);
            if (same != null && !same.getId().equals(userId)) {
                throw new RuntimeException("用户名已存在");
            }
            u.setUsername(username);
        }
        if (req.getNickname() != null) {
            u.setNickname(req.getNickname().trim());
        }
        if (req.getPhone() != null) {
            String phone = req.getPhone().trim();
            if (!phone.isEmpty() && !phone.matches("^1[3-9]\\d{9}$")) {
                throw new RuntimeException("请输入正确的11位手机号");
            }
            User same = userRepository.findByPhone(phone);
            if (!phone.isEmpty() && same != null && !same.getId().equals(userId)) {
                throw new RuntimeException("手机号已存在");
            }
            u.setPhone(phone.isEmpty() ? null : phone);
        }
        if (req.getStatus() != null) {
            if (req.getStatus() != 0 && req.getStatus() != 1) {
                throw new RuntimeException("状态仅支持 0/1");
            }
            u.setStatus(req.getStatus());
        }
        if (req.getRiderAuditStatus() != null) {
            Integer st = req.getRiderAuditStatus();
            if (st != 0 && st != 1 && st != 2) {
                throw new RuntimeException("骑手审核状态仅支持 0/1/2");
            }
            u.setRiderAuditStatus(st);
        }
        if (req.getAddress() != null) {
            u.setAddress(req.getAddress().trim());
        }
        if (req.getHometown() != null) {
            u.setHometown(req.getHometown().trim());
        }
        if (req.getTastePreference() != null) {
            u.setTastePreference(req.getTastePreference().trim());
        }
        userRepository.save(u);
        return toAdminUserVo(u);
    }

    private AdminUserManageVo toAdminUserVo(User u) {
        AdminUserManageVo vo = new AdminUserManageVo();
        vo.setId(u.getId());
        vo.setUsername(u.getUsername());
        vo.setNickname(u.getNickname());
        vo.setPhone(u.getPhone());
        vo.setStatus(u.getStatus());
        vo.setRiderAuditStatus(u.getRiderAuditStatus());
        vo.setAddress(u.getAddress());
        vo.setHometown(u.getHometown());
        vo.setTastePreference(u.getTastePreference());
        List<Role> roles = userRepository.findRolesByUserId(u.getId());
        vo.setRoles(roles.stream().map(Role::getName).sorted().collect(Collectors.toList()));
        return vo;
    }

    /** 待审商家用户（待审店铺 + 账号信息） */
    public List<SellerUserPendingVo> listPendingSellerUserAudits(Long adminUserId) {
        assertAdmin(adminUserId);
        List<ShopSetting> shops = shopSettingService.findPendingAuditShops();
        List<SellerUserPendingVo> out = new ArrayList<>();
        for (ShopSetting s : shops) {
            SellerUserPendingVo vo = new SellerUserPendingVo();
            vo.setShopId(s.getId());
            vo.setSellerId(s.getSellerId());
            vo.setShopName(s.getName());
            vo.setGeoAddress(s.getGeoAddress());
            User u = userService.getUserById(s.getSellerId());
            if (u != null) {
                vo.setUsername(u.getUsername());
                vo.setPhone(u.getPhone());
                vo.setNickname(u.getNickname());
            }
            out.add(vo);
        }
        return out;
    }

    /** 待审骑手用户 */
    public List<RiderUserPendingVo> listPendingRiderUsers(Long adminUserId) {
        assertAdmin(adminUserId);
        List<User> users = userRepository.findRidersPendingAudit();
        List<RiderUserPendingVo> out = new ArrayList<>();
        for (User u : users) {
            RiderUserPendingVo vo = new RiderUserPendingVo();
            vo.setUserId(u.getId());
            vo.setUsername(u.getUsername());
            vo.setPhone(u.getPhone());
            vo.setNickname(u.getNickname());
            out.add(vo);
        }
        return out;
    }

    @Transactional
    public void auditRiderUser(Long adminUserId, Long riderUserId, Integer auditStatus) {
        assertAdmin(adminUserId);
        if (auditStatus == null || (auditStatus != 1 && auditStatus != 2)) {
            throw new RuntimeException("审核状态无效");
        }
        User u = userRepository.findById(riderUserId).orElseThrow(() -> new RuntimeException("用户不存在"));
        if (!userService.userHasRole(riderUserId, "RIDER")) {
            throw new RuntimeException("该账号不是骑手");
        }
        u.setRiderAuditStatus(auditStatus);
        u.setStatus(auditStatus == 1 ? 1 : 0);
        userRepository.save(u);
    }

    public List<ShopPendingAuditVo> listPendingShops(Long adminUserId) {
        assertAdmin(adminUserId);
        List<ShopSetting> shops = shopSettingService.findPendingAuditShops();
        List<ShopPendingAuditVo> out = new ArrayList<>();
        for (ShopSetting s : shops) {
            out.add(buildShopPendingAuditVo(s));
        }
        return out;
    }

    private ShopPendingAuditVo buildShopPendingAuditVo(ShopSetting s) {
        ShopPendingAuditVo vo = new ShopPendingAuditVo();
        vo.setId(s.getId());
        vo.setSellerId(s.getSellerId());
        Optional<SellerAuditItem> pend = sellerAuditItemRepository.findFirstBySellerIdAndBizTypeAndRefIdAndStatus(
                s.getSellerId(), SellerAuditService.BIZ_SHOP_UPDATE, s.getId(), SellerAuditItem.STATUS_PENDING);
        if (pend.isPresent()) {
            vo.setAuditKind("SETTING_UPDATE");
            if (tryFillShopVoFromPendingPayload(vo, pend.get())) {
                return vo;
            }
            fillShopVoFromEntity(vo, s);
            return vo;
        }
        vo.setAuditKind("FIRST_AUDIT");
        fillShopVoFromEntity(vo, s);
        return vo;
    }

    private boolean tryFillShopVoFromPendingPayload(ShopPendingAuditVo vo, SellerAuditItem item) {
        try {
            Map<String, Object> root = objectMapper.readValue(item.getPayloadJson(), new TypeReference<>() {});
            @SuppressWarnings("unchecked")
            Map<String, Object> m = (Map<String, Object>) root.get("shop");
            if (m == null) {
                return false;
            }
            fillShopVoFromMap(vo, m);
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    private static void fillShopVoFromEntity(ShopPendingAuditVo vo, ShopSetting s) {
        vo.setName(s.getName());
        vo.setImage(s.getImage());
        vo.setDescription(s.getDescription());
        vo.setGeoAddress(s.getGeoAddress());
        vo.setCanteenAddress(s.getCanteenAddress());
        vo.setLongitude(s.getLongitude());
        vo.setLatitude(s.getLatitude());
    }

    private static void fillShopVoFromMap(ShopPendingAuditVo vo, Map<String, Object> m) {
        vo.setName(strOrNull(m.get("name")));
        vo.setImage(strOrNull(m.get("image")));
        vo.setDescription(strOrNull(m.get("description")));
        vo.setGeoAddress(strOrNull(m.get("geoAddress")));
        vo.setCanteenAddress(strOrNull(m.get("canteenAddress")));
        vo.setLongitude(numToDouble(m.get("longitude")));
        vo.setLatitude(numToDouble(m.get("latitude")));
    }

    private static String strOrNull(Object o) {
        if (o == null) {
            return null;
        }
        String t = String.valueOf(o).trim();
        return t.isEmpty() ? null : t;
    }

    private static Double numToDouble(Object o) {
        if (o == null) {
            return null;
        }
        if (o instanceof Number n) {
            return n.doubleValue();
        }
        try {
            return Double.parseDouble(String.valueOf(o));
        } catch (NumberFormatException e) {
            return null;
        }
    }

    @Transactional
    public ShopSetting auditShop(Long adminUserId, Long shopId, Integer auditStatus, String rejectReason) {
        assertAdmin(adminUserId);
        ShopSetting s = shopSettingService.auditShop(shopId, auditStatus, adminUserId, rejectReason);
        try {
            cacheService.clearSetmealCache();
            cacheService.clearDishCache();
        } catch (Exception ignored) {
        }
        return s;
    }

    public List<GoodsAuditLineVo> listPendingDishes(Long adminUserId) {
        assertAdmin(adminUserId);
        List<GoodsAuditLineVo> out = new ArrayList<>();
        for (Dish d : dishRepository.findPendingReview()) {
            GoodsAuditLineVo vo = new GoodsAuditLineVo();
            vo.setId(d.getId());
            vo.setSellerId(d.getSellerId());
            vo.setName(d.getName());
            vo.setPrice(d.getPrice());
            vo.setSellerAuditItemId(null);
            vo.setPendingType("NEW");
            vo.setRowKey("n-" + d.getId());
            out.add(vo);
        }
        List<SellerAuditItem> updates = sellerAuditItemRepository.findByStatusAndBizTypeOrderByCreateTimeAsc(
                SellerAuditItem.STATUS_PENDING, SellerAuditService.BIZ_DISH_UPDATE);
        for (SellerAuditItem it : updates) {
            GoodsAuditLineVo vo = parseDishUpdateLine(it);
            if (vo != null) {
                out.add(vo);
            }
        }
        return out;
    }

    /**
     * 管理端查看套餐详情：新店/待审走业务表；修改待审可传 sellerAuditItemId 查看卖家提交的 payload 快照（含描述）
     */
    public SetmealDTO getSetmealDetailForAdmin(Long adminUserId, Long setmealId, Long sellerId, Long sellerAuditItemId) {
        assertAdmin(adminUserId);
        if (sellerAuditItemId != null) {
            SellerAuditItem it = sellerAuditItemRepository.findById(sellerAuditItemId)
                    .orElseThrow(() -> new RuntimeException("审核记录不存在"));
            if (!SellerAuditService.BIZ_SETMEAL_UPDATE.equals(it.getBizType())) {
                throw new RuntimeException("不是套餐修改审核记录");
            }
            if (!java.util.Objects.equals(it.getSellerId(), sellerId)
                    || !java.util.Objects.equals(it.getRefId(), setmealId)
                    || it.getStatus() == null || it.getStatus() != SellerAuditItem.STATUS_PENDING) {
                throw new RuntimeException("审核记录与套餐不匹配或已处理");
            }
            return parseSetmealAuditPayloadToDto(it.getPayloadJson());
        }
        SetmealDTO dto = setmealService.getSetmealDTOById(setmealId, sellerId);
        if (dto == null) {
            throw new RuntimeException("套餐不存在");
        }
        return dto;
    }

    private SetmealDTO parseSetmealAuditPayloadToDto(String payloadJson) {
        try {
            Map<String, Object> root = objectMapper.readValue(payloadJson, new TypeReference<>() {});
            @SuppressWarnings("unchecked")
            Map<String, Object> sm = (Map<String, Object>) root.get("setmeal");
            if (sm == null || sm.get("id") == null) {
                throw new RuntimeException("无效套餐审核数据");
            }
            SetmealDTO dto = new SetmealDTO();
            dto.setId(((Number) sm.get("id")).longValue());
            dto.setName(sm.get("name") != null ? String.valueOf(sm.get("name")) : null);
            Object p = sm.get("price");
            dto.setPrice(p instanceof Number ? ((Number) p).doubleValue() : null);
            dto.setDescription(sm.get("description") != null ? String.valueOf(sm.get("description")) : null);
            dto.setImage(sm.get("image") != null ? String.valueOf(sm.get("image")) : null);
            Object st = sm.get("status");
            dto.setStatus(st instanceof Number ? ((Number) st).intValue() : null);
            Object cid = sm.get("categoryId");
            if (cid instanceof Number && ((Number) cid).longValue() > 0) {
                long idc = ((Number) cid).longValue();
                dto.setCategoryId(idc);
                categoryRepository.findById(idc).ifPresent(c -> dto.setCategoryName(c.getName()));
            }
            Object sc = sm.get("sortCategory");
            if (sc instanceof Number) {
                dto.setSortCategory(((Number) sc).longValue());
            } else if (sc instanceof String && !((String) sc).isBlank()) {
                try {
                    dto.setSortCategory(Long.valueOf((String) sc));
                } catch (NumberFormatException ignored) {
                }
            }
            Object sortObj = sm.get("sort");
            if (sortObj instanceof Number) {
                dto.setSort(((Number) sortObj).intValue());
            }
            @SuppressWarnings("unchecked")
            List<Map<String, Object>> lines = (List<Map<String, Object>>) root.get("setmealDishes");
            List<SetmealDishDTO> dishDtos = new ArrayList<>();
            if (lines != null) {
                for (Map<String, Object> m : lines) {
                    SetmealDishDTO d = new SetmealDishDTO();
                    if (m.get("dishId") != null) {
                        d.setDishId(((Number) m.get("dishId")).longValue());
                    }
                    d.setDishName(m.get("name") != null ? String.valueOf(m.get("name")) : null);
                    Object lp = m.get("price");
                    d.setPrice(lp instanceof Number ? ((Number) lp).doubleValue() : null);
                    Object cp = m.get("copies");
                    d.setCopies(cp instanceof Number ? ((Number) cp).intValue() : null);
                    dishDtos.add(d);
                }
            }
            dto.setSetmealDishes(dishDtos);
            return dto;
        } catch (RuntimeException e) {
            throw e;
        } catch (Exception e) {
            throw new RuntimeException("解析套餐待审数据失败：" + e.getMessage());
        }
    }

    public List<GoodsAuditLineVo> listPendingSetmeals(Long adminUserId) {
        assertAdmin(adminUserId);
        List<GoodsAuditLineVo> out = new ArrayList<>();
        for (Setmeal s : setmealRepository.findPendingReview()) {
            GoodsAuditLineVo vo = new GoodsAuditLineVo();
            vo.setId(s.getId());
            vo.setSellerId(s.getSellerId());
            vo.setName(s.getName());
            vo.setPrice(s.getPrice());
            vo.setSellerAuditItemId(null);
            vo.setPendingType("NEW");
            vo.setRowKey("n-" + s.getId());
            out.add(vo);
        }
        List<SellerAuditItem> updates = sellerAuditItemRepository.findByStatusAndBizTypeOrderByCreateTimeAsc(
                SellerAuditItem.STATUS_PENDING, SellerAuditService.BIZ_SETMEAL_UPDATE);
        for (SellerAuditItem it : updates) {
            GoodsAuditLineVo vo = parseSetmealUpdateLine(it);
            if (vo != null) {
                out.add(vo);
            }
        }
        return out;
    }

    private GoodsAuditLineVo parseDishUpdateLine(SellerAuditItem it) {
        try {
            Map<String, Object> root = objectMapper.readValue(it.getPayloadJson(), new TypeReference<>() {});
            @SuppressWarnings("unchecked")
            Map<String, Object> dmap = (Map<String, Object>) root.get("dish");
            if (dmap == null || dmap.get("id") == null) {
                return null;
            }
            GoodsAuditLineVo vo = new GoodsAuditLineVo();
            vo.setId(((Number) dmap.get("id")).longValue());
            vo.setSellerId(it.getSellerId());
            vo.setName(dmap.get("name") != null ? String.valueOf(dmap.get("name")) : null);
            Object p = dmap.get("price");
            vo.setPrice(p instanceof Number ? ((Number) p).doubleValue() : null);
            vo.setSellerAuditItemId(it.getId());
            vo.setPendingType("MODIFY");
            vo.setRowKey("q-" + it.getId());
            return vo;
        } catch (Exception ignored) {
            return null;
        }
    }

    private GoodsAuditLineVo parseSetmealUpdateLine(SellerAuditItem it) {
        try {
            Map<String, Object> root = objectMapper.readValue(it.getPayloadJson(), new TypeReference<>() {});
            @SuppressWarnings("unchecked")
            Map<String, Object> sm = (Map<String, Object>) root.get("setmeal");
            if (sm == null || sm.get("id") == null) {
                return null;
            }
            GoodsAuditLineVo vo = new GoodsAuditLineVo();
            vo.setId(((Number) sm.get("id")).longValue());
            vo.setSellerId(it.getSellerId());
            vo.setName(sm.get("name") != null ? String.valueOf(sm.get("name")) : null);
            Object p = sm.get("price");
            vo.setPrice(p instanceof Number ? ((Number) p).doubleValue() : null);
            vo.setSellerAuditItemId(it.getId());
            vo.setPendingType("MODIFY");
            vo.setRowKey("q-" + it.getId());
            return vo;
        } catch (Exception ignored) {
            return null;
        }
    }

    public List<Category> listPendingCategories(Long adminUserId) {
        assertAdmin(adminUserId);
        return categoryRepository.findByReviewStatusOrderByUpdateTimeDesc(0);
    }

    public List<SortCategoryPendingAuditVo> listPendingSortCategories(Long adminUserId) {
        assertAdmin(adminUserId);
        List<SortCategoryPendingAuditVo> out = new ArrayList<>();
        for (SortCategory sc : sortCategoryRepository.findByReviewStatusOrderByUpdateTimeDesc(0)) {
            SortCategoryPendingAuditVo vo = new SortCategoryPendingAuditVo();
            vo.setId(sc.getId());
            vo.setSellerId(sc.getSellerId());
            vo.setName(sc.getName());
            vo.setPendingType("NEW");
            vo.setSellerAuditItemId(null);
            out.add(vo);
        }
        List<SellerAuditItem> updates = sellerAuditItemRepository.findByStatusAndBizTypeOrderByCreateTimeAsc(
                SellerAuditItem.STATUS_PENDING, SellerAuditService.BIZ_SORT_CATEGORY_UPDATE);
        for (SellerAuditItem it : updates) {
            try {
                Map<String, Object> root = objectMapper.readValue(it.getPayloadJson(), new TypeReference<>() {});
                @SuppressWarnings("unchecked")
                Map<String, Object> m = (Map<String, Object>) root.get("sortCategory");
                if (m == null || m.get("id") == null) {
                    continue;
                }
                SortCategoryPendingAuditVo vo = new SortCategoryPendingAuditVo();
                vo.setId(((Number) m.get("id")).longValue());
                vo.setSellerId(it.getSellerId());
                vo.setName(m.get("name") != null ? String.valueOf(m.get("name")) : null);
                vo.setPendingType("MODIFY");
                vo.setSellerAuditItemId(it.getId());
                out.add(vo);
            } catch (Exception ignored) {
            }
        }
        return out;
    }

    @Transactional
    public Category auditCategory(Long adminUserId, Long categoryId, Integer reviewStatus, String rejectReason) {
        assertAdmin(adminUserId);
        if (reviewStatus == null || (reviewStatus != 1 && reviewStatus != 2)) {
            throw new RuntimeException("审核状态无效");
        }
        Category c = categoryRepository.findById(categoryId).orElseThrow(() -> new RuntimeException("分类不存在"));
        c.setReviewStatus(reviewStatus);
        if (reviewStatus == 2) {
            c.setAuditRejectReason(trimReason(rejectReason));
        } else {
            c.setAuditRejectReason(null);
        }
        Category saved = categoryRepository.save(c);
        try {
            cacheService.clearDishCache();
            cacheService.clearSetmealCache();
        } catch (Exception ignored) {
        }
        return saved;
    }

    @Transactional
    public SortCategory auditSortCategory(Long adminUserId, Long sortCategoryId, Integer reviewStatus, String rejectReason) {
        assertAdmin(adminUserId);
        if (reviewStatus == null || (reviewStatus != 1 && reviewStatus != 2)) {
            throw new RuntimeException("审核状态无效");
        }
        SortCategory sc = sortCategoryRepository.findById(sortCategoryId)
                .orElseThrow(() -> new RuntimeException("排序分类不存在"));
        Optional<SellerAuditItem> pendingUpdate = sellerAuditItemRepository.findFirstBySellerIdAndBizTypeAndRefIdAndStatus(
                sc.getSellerId(), SellerAuditService.BIZ_SORT_CATEGORY_UPDATE, sortCategoryId, SellerAuditItem.STATUS_PENDING);
        if (pendingUpdate.isPresent()) {
            try {
                if (reviewStatus == 1) {
                    sellerAuditService.approve(pendingUpdate.get().getId(), adminUserId);
                } else {
                    sellerAuditService.reject(pendingUpdate.get().getId(), adminUserId, trimReason(rejectReason));
                }
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage());
            }
            return sortCategoryRepository.findById(sortCategoryId)
                    .orElseThrow(() -> new RuntimeException("排序分类不存在"));
        }
        sc.setReviewStatus(reviewStatus);
        if (reviewStatus == 2) {
            sc.setAuditRejectReason(trimReason(rejectReason));
        } else {
            sc.setAuditRejectReason(null);
        }
        SortCategory saved = sortCategoryRepository.save(sc);
        try {
            cacheService.clearDishCache();
            cacheService.clearSetmealCache();
        } catch (Exception ignored) {
        }
        return saved;
    }

    @Transactional
    public Dish auditDish(Long adminUserId, Long dishId, Integer reviewStatus, String rejectReason) {
        assertAdmin(adminUserId);
        if (reviewStatus == null || (reviewStatus != 1 && reviewStatus != 2)) {
            throw new RuntimeException("审核状态无效");
        }
        Dish d = dishRepository.findByIdFetchingCategory(dishId).orElseThrow(() -> new RuntimeException("菜品不存在"));
        d.setReviewStatus(reviewStatus);
        if (reviewStatus == 2) {
            d.setAuditRejectReason(trimReason(rejectReason));
        } else {
            d.setAuditRejectReason(null);
        }
        Dish saved = dishRepository.save(d);
        try {
            cacheService.clearDishCache();
        } catch (Exception ignored) {
        }
        return saved;
    }

    @Transactional
    public Setmeal auditSetmeal(Long adminUserId, Long setmealId, Integer reviewStatus, String rejectReason) {
        assertAdmin(adminUserId);
        if (reviewStatus == null || (reviewStatus != 1 && reviewStatus != 2)) {
            throw new RuntimeException("审核状态无效");
        }
        Setmeal s = setmealRepository.findById(setmealId).orElseThrow(() -> new RuntimeException("套餐不存在"));
        s.setReviewStatus(reviewStatus);
        if (reviewStatus == 2) {
            s.setAuditRejectReason(trimReason(rejectReason));
        } else {
            s.setAuditRejectReason(null);
        }
        Setmeal saved = setmealRepository.save(s);
        try {
            cacheService.clearSetmealCache();
        } catch (Exception ignored) {
        }
        return saved;
    }

    private static String trimReason(String rejectReason) {
        if (rejectReason == null) {
            return null;
        }
        String t = rejectReason.trim();
        if (t.isEmpty()) {
            return "未填写具体原因，请联系平台管理员";
        }
        return t.length() > 500 ? t.substring(0, 500) : t;
    }
}
