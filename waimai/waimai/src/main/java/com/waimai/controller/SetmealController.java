package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.constant.AuditConstants;
import com.waimai.dto.SetmealDTO;
import com.waimai.dto.SetmealDishDTO;
import com.waimai.dto.SetmealRequest;
import com.waimai.entity.Setmeal;
import com.waimai.entity.SetmealDish;
import com.waimai.service.SetmealService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 套餐控制器类
 */
@RestController
@RequestMapping("/admin/setmeal")
public class SetmealController {

    @Autowired
    private SetmealService setmealService;

    /**
     * 添加套餐
     * @param request 套餐请求数据
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result<?> addSetmeal(@RequestBody SetmealRequest request, 
                               @RequestParam Long operatorId, 
                               @RequestParam Long sellerId) {
        try {
            Setmeal setmeal = request.getSetmeal();
            setmeal.setSellerId(sellerId);
            List<SetmealDish> setmealDishes = request.getSetmealDishes();
            
            Setmeal addedSetmeal = setmealService.addSetmeal(setmeal, setmealDishes, operatorId, sellerId);
            SetmealDTO setmealDTO = convertToDTO(addedSetmeal);
            return Result.success(setmealDTO);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新套餐
     * @param request 套餐请求数据
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<?> updateSetmeal(@RequestBody SetmealRequest request, 
                                  @RequestParam Long operatorId, 
                                  @RequestParam Long sellerId) {
        try {
            Setmeal setmeal = request.getSetmeal();
            setmeal.setSellerId(sellerId);
            List<SetmealDish> setmealDishes = request.getSetmealDishes();
            
            Setmeal updatedSetmeal = setmealService.updateSetmeal(setmeal, setmealDishes, operatorId, sellerId);
            SetmealDTO setmealDTO = convertToDTO(updatedSetmeal);
            return Result.success(setmealDTO);
        } catch (Exception e) {
            if (AuditConstants.PENDING_ENTITY_UPDATE_MESSAGE.equals(e.getMessage())) {
                return Result.success(null, e.getMessage());
            }
            return Result.error(e.getMessage());
        }
    }

    /**
     * 将Setmeal转换为SetmealDTO
     * @param setmeal 套餐实体
     * @return 套餐DTO
     */
    private SetmealDTO convertToDTO(Setmeal setmeal) {
        SetmealDTO dto = new SetmealDTO();
        dto.setId(setmeal.getId());
        dto.setName(setmeal.getName());
        dto.setPrice(setmeal.getPrice());
        dto.setDescription(setmeal.getDescription());
        dto.setImage(setmeal.getImage());
        dto.setStatus(setmeal.getStatus());
        if (setmeal.getCategory() != null) {
            dto.setCategoryId(setmeal.getCategory().getId());
            dto.setCategoryName(setmeal.getCategory().getName());
        }
        dto.setSort(setmeal.getSort());
        dto.setSortCategory(setmeal.getSortCategory());
        dto.setCreateTime(setmeal.getCreateTime());
        dto.setUpdateTime(setmeal.getUpdateTime());
        dto.setCreateUser(setmeal.getCreateUser());
        dto.setUpdateUser(setmeal.getUpdateUser());
        
        // 转换套餐菜品关联
        if (setmeal.getSetmealDishes() != null && !setmeal.getSetmealDishes().isEmpty()) {
            List<SetmealDishDTO> dishDTOs = setmeal.getSetmealDishes().stream()
                .map(this::convertToDishDTO)
                .collect(Collectors.toList());
            dto.setSetmealDishes(dishDTOs);
        }
        
        return dto;
    }

    /**
     * 将SetmealDish转换为SetmealDishDTO
     * @param setmealDish 套餐菜品关联实体
     * @return 套餐菜品关联DTO
     */
    private SetmealDishDTO convertToDishDTO(SetmealDish setmealDish) {
        SetmealDishDTO dto = new SetmealDishDTO();
        dto.setId(setmealDish.getId());
        if (setmealDish.getDish() != null) {
            dto.setDishId(setmealDish.getDish().getId());
            dto.setDishName(setmealDish.getDish().getName());
            dto.setImage(setmealDish.getDish().getImage());
        }
        dto.setPrice(setmealDish.getPrice());
        dto.setCopies(setmealDish.getCopies());
        return dto;
    }

    /**
     * 删除套餐
     * @param id 套餐ID
     * @param sellerId 商家ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteSetmeal(@PathVariable Long id, @RequestParam Long sellerId) {
        try {
            boolean result = setmealService.deleteSetmeal(id, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量删除套餐
     * @param ids 套餐ID列表
     * @param sellerId 商家ID
     * @return 删除结果
     */
    @DeleteMapping("/batchDelete")
    public Result<?> batchDeleteSetmeal(@RequestParam List<Long> ids, @RequestParam Long sellerId) {
        try {
            boolean result = setmealService.batchDeleteSetmeal(ids, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取套餐详情
     * @param id 套餐ID
     * @param sellerId 商家ID
     * @return 套餐信息
     */
    @GetMapping("/get/{id}")
    public Result<?> getSetmealById(@PathVariable Long id, @RequestParam Long sellerId) {
        try {
            SetmealDTO setmealDTO = setmealService.getSetmealDTOById(id, sellerId);
            if (setmealDTO == null) {
                return Result.error("套餐不存在");
            }
            return Result.success(setmealDTO);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据分类获取套餐列表
     * @param categoryId 分类ID
     * @param sellerId 商家ID
     * @return 套餐列表
     */
    @GetMapping("/list/{categoryId}")
    public Result<?> getSetmealByCategoryId(@PathVariable Long categoryId, @RequestParam Long sellerId) {
        try {
            List<Setmeal> setmeals = setmealService.getSetmealByCategoryId(categoryId, sellerId);
            List<SetmealDTO> setmealDTOs = setmeals.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return Result.success(setmealDTOs);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据分类和状态获取套餐列表
     * @param categoryId 分类ID
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家ID
     * @return 套餐列表
     */
    @GetMapping("/list")
    public Result<?> getSetmealByCategoryIdAndStatus(@RequestParam Long categoryId, @RequestParam Integer status, @RequestParam Long sellerId) {
        try {
            List<Setmeal> setmeals = setmealService.getSetmealByCategoryIdAndStatus(categoryId, status, sellerId);
            List<SetmealDTO> setmealDTOs = setmeals.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return Result.success(setmealDTOs);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据状态获取套餐列表
     * @param status 状态：0-停售，1-起售
     * @param sellerId 商家ID
     * @return 套餐列表
     */
    @GetMapping("/status/{status}")
    public Result<?> getSetmealByStatus(@PathVariable Integer status, @RequestParam Long sellerId) {
        try {
            List<Setmeal> setmeals = setmealService.getSetmealByStatus(status, sellerId);
            List<SetmealDTO> setmealDTOs = setmeals.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return Result.success(setmealDTOs);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 搜索套餐
     * @param name 套餐名称
     * @param sellerId 商家ID
     * @return 搜索结果
     */
    @GetMapping("/search")
    public Result<?> searchSetmealByName(@RequestParam String name, @RequestParam Long sellerId) {
        try {
            List<Setmeal> setmeals = setmealService.searchSetmealByName(name, sellerId);
            List<SetmealDTO> setmealDTOs = setmeals.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
            return Result.success(setmealDTOs);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新套餐状态
     * @param id 套餐ID
     * @param status 状态：0-停售，1-起售
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 更新结果
     */
    @PutMapping("/status/{id}")
    public Result<?> updateSetmealStatus(@PathVariable Long id, 
                                       @RequestParam Integer status, 
                                       @RequestParam Long operatorId, 
                                       @RequestParam Long sellerId) {
        try {
            boolean result = setmealService.updateSetmealStatus(id, status, operatorId, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 批量更新套餐状态
     * @param ids 套餐ID列表
     * @param status 状态：0-停售，1-起售
     * @param operatorId 操作人ID
     * @param sellerId 商家ID
     * @return 更新结果
     */
    @PutMapping("/batchStatus")
    public Result<?> batchUpdateSetmealStatus(@RequestParam List<Long> ids, 
                                            @RequestParam Integer status, 
                                            @RequestParam Long operatorId, 
                                            @RequestParam Long sellerId) {
        try {
            boolean result = setmealService.batchUpdateSetmealStatus(ids, status, operatorId, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 上传套餐图片
     * @param file 图片文件
     * @return 上传结果
     */
    @PostMapping("/upload")
    public Result<?> uploadImage(@RequestParam("file") MultipartFile file) {
        try {
            String imagePath = setmealService.uploadImage(file);
            return Result.success(imagePath);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有套餐列表
     * @param sellerId 商家ID
     * @return 套餐列表
     */
    @GetMapping("/all")
    public Result<?> getAllSetmeals(@RequestParam Long sellerId) {
        try {
            List<SetmealDTO> setmealDTOs = setmealService.getAllSetmeals(sellerId);
            return Result.success(setmealDTOs);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 保存套餐排序
     * @param setmealList 套餐列表
     * @param sellerId 商家ID
     * @return 保存结果
     */
    @PutMapping("/sort")
    public Result<?> saveSetmealSort(@RequestBody List<Map<String, Object>> setmealList, @RequestParam Long sellerId) {
        try {
            boolean result = setmealService.saveSetmealSort(setmealList, sellerId);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
