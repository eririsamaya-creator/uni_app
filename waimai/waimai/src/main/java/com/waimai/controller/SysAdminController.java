package com.waimai.controller;

import com.waimai.common.PageResult;
import com.waimai.common.Result;
import com.waimai.dto.AdminUserUpdateRequest;
import com.waimai.entity.Order;
import com.waimai.service.OrderService;
import org.springframework.data.domain.Page;
import com.waimai.service.SysAdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;

/**
 * 系统管理员：店铺/商品审核、全量订单查询
 */
@RestController
@RequestMapping("/sysadmin")
public class SysAdminController {

    @Autowired
    private SysAdminService sysAdminService;

    @Autowired
    private OrderService orderService;

    @GetMapping("/feedbacks")
    public Result<?> listFeedbacks(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listOrderFeedbacks(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/feedbacks/{id}")
    public Result<?> feedbackDetail(@PathVariable Long id, @RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.getOrderFeedbackDetail(adminId, id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/seller-audit/pending")
    public Result<?> pendingSellerAudits(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listPendingSellerAudits(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/seller-audit/{id}/approve")
    public Result<?> approveSellerAudit(@PathVariable Long id, @RequestParam Long adminId) {
        try {
            sysAdminService.approveSellerAuditItem(adminId, id);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/seller-audit/{id}/reject")
    public Result<?> rejectSellerAudit(@PathVariable Long id,
                                       @RequestParam Long adminId,
                                       @RequestParam(required = false) String rejectReason) {
        try {
            sysAdminService.rejectSellerAuditItem(adminId, id, rejectReason);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/shops/pending")
    public Result<?> pendingShops(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listPendingShops(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /** 管理员：店铺管理/监管数据（店铺及其商品、分类、排序分类） */
    @GetMapping("/shops/manage")
    public Result<?> manageShops(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listShopManageData(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /** 待审商家用户（含账号信息，与店铺审核联动） */
    @GetMapping("/users/pending-sellers")
    public Result<?> pendingSellerUsers(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listPendingSellerUserAudits(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /** 待审骑手用户 */
    @GetMapping("/users/pending-riders")
    public Result<?> pendingRiderUsers(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listPendingRiderUsers(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /** 管理员：用户维护列表 */
    @GetMapping("/users/manage")
    public Result<?> manageUsers(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listAllUsersForAdmin(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /** 管理员：更新用户信息 */
    @PutMapping("/users/{userId}/manage")
    public Result<?> updateUserForAdmin(@PathVariable Long userId,
                                        @RequestParam Long adminId,
                                        @RequestBody AdminUserUpdateRequest req) {
        try {
            return Result.success(sysAdminService.updateUserForAdmin(adminId, userId, req));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/users/riders/{userId}/audit")
    public Result<?> auditRiderUser(@PathVariable Long userId,
                                    @RequestParam Long adminId,
                                    @RequestParam Integer auditStatus) {
        try {
            sysAdminService.auditRiderUser(adminId, userId, auditStatus);
            return Result.success(true);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/shops/{shopId}/audit")
    public Result<?> auditShop(@PathVariable Long shopId,
                               @RequestParam Long adminId,
                               @RequestParam Integer auditStatus,
                               @RequestParam(required = false) String rejectReason) {
        try {
            return Result.success(sysAdminService.auditShop(adminId, shopId, auditStatus, rejectReason));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/dishes/pending")
    public Result<?> pendingDishes(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listPendingDishes(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/setmeals/pending")
    public Result<?> pendingSetmeals(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listPendingSetmeals(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /** 管理端套餐详情（修改待审传 sellerAuditItemId 可查看卖家提交的完整信息含描述） */
    @GetMapping("/setmeals/{setmealId}/admin-detail")
    public Result<?> setmealDetailForAdmin(@PathVariable Long setmealId,
                                           @RequestParam Long adminId,
                                           @RequestParam Long sellerId,
                                           @RequestParam(required = false) Long sellerAuditItemId) {
        try {
            return Result.success(sysAdminService.getSetmealDetailForAdmin(adminId, setmealId, sellerId, sellerAuditItemId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/categories/pending")
    public Result<?> pendingCategories(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listPendingCategories(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/sort-categories/pending")
    public Result<?> pendingSortCategories(@RequestParam Long adminId) {
        try {
            return Result.success(sysAdminService.listPendingSortCategories(adminId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/dishes/{dishId}/audit")
    public Result<?> auditDish(@PathVariable Long dishId,
                                 @RequestParam Long adminId,
                                 @RequestParam Integer reviewStatus,
                                 @RequestParam(required = false) String rejectReason) {
        try {
            return Result.success(sysAdminService.auditDish(adminId, dishId, reviewStatus, rejectReason));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/setmeals/{setmealId}/audit")
    public Result<?> auditSetmeal(@PathVariable Long setmealId,
                                    @RequestParam Long adminId,
                                    @RequestParam Integer reviewStatus,
                                    @RequestParam(required = false) String rejectReason) {
        try {
            return Result.success(sysAdminService.auditSetmeal(adminId, setmealId, reviewStatus, rejectReason));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/categories/{categoryId}/audit")
    public Result<?> auditCategory(@PathVariable Long categoryId,
                                   @RequestParam Long adminId,
                                   @RequestParam Integer reviewStatus,
                                   @RequestParam(required = false) String rejectReason) {
        try {
            return Result.success(sysAdminService.auditCategory(adminId, categoryId, reviewStatus, rejectReason));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/sort-categories/{sortCategoryId}/audit")
    public Result<?> auditSortCategory(@PathVariable Long sortCategoryId,
                                       @RequestParam Long adminId,
                                       @RequestParam Integer reviewStatus,
                                       @RequestParam(required = false) String rejectReason) {
        try {
            return Result.success(sysAdminService.auditSortCategory(adminId, sortCategoryId, reviewStatus, rejectReason));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/orders")
    public Result<?> allOrders(@RequestParam Long adminId,
                               @RequestParam(defaultValue = "1") int page,
                               @RequestParam(defaultValue = "20") int size,
                               @RequestParam(required = false) Integer status) {
        try {
            sysAdminService.assertAdmin(adminId);
            Pageable pageable = PageRequest.of(Math.max(0, page - 1), Math.min(100, size));
            Page<Order> pg = status != null
                    ? orderService.getOrdersByStatus(status, pageable)
                    : orderService.getAllOrdersPaged(pageable);
            PageResult<Order> pageResult = new PageResult<>(pg.getTotalElements(), pg.getContent(), page, size);
            return Result.success(pageResult);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
