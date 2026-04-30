package com.waimai.service;

import com.waimai.entity.Dish;
import com.waimai.entity.User;
import com.waimai.repository.DishRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.*;
import java.util.stream.Collectors;

/**
 * 菜品推荐服务类
 */
@Service
public class RecommendationService {

    @Autowired
    private DishRepository dishRepository;
    
    @PersistenceContext
    private EntityManager entityManager;

    /**
     * 根据用户信息推荐菜品
     * @param user 用户信息
     * @param limit 推荐数量
     * @return 推荐的菜品列表
     */
    public List<Dish> recommendDishes(User user, int limit) {
        // 获取所有起售的菜品
        List<Dish> allDishes = dishRepository.findByStatusOrderBySortAsc(1);
        if (allDishes.isEmpty()) {
            return Collections.emptyList();
        }

        // 计算每个菜品的推荐分数
        Map<Dish, Double> dishScores = new HashMap<>();
        for (Dish dish : allDishes) {
            double score = calculateDishScore(dish, user);
            dishScores.put(dish, score);
        }

        // 根据分数排序，取前 limit 个
        return dishScores.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
    
    /**
     * 根据用户信息推荐菜品（带商家 ID）
     * @param user 用户信息
     * @param limit 推荐数量
     * @return 推荐的菜品列表（包含 sellerId）
     */
    public List<Map<String, Object>> recommendDishesWithSellerId(User user, int limit) {
        // 获取所有起售的菜品（带分类信息）
        List<Dish> allDishes = dishRepository.findByStatusOrderBySortAsc(1);
        if (allDishes.isEmpty()) {
            return Collections.emptyList();
        }

        // 计算每个菜品的推荐分数
        Map<Dish, Double> dishScores = new HashMap<>();
        for (Dish dish : allDishes) {
            double score = calculateDishScore(dish, user);
            dishScores.put(dish, score);
        }

        // 根据分数排序，取前 limit 个
        List<Dish> recommendedDishes = dishScores.entrySet().stream()
                .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
                .limit(limit)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
        
        // 为每个菜品添加 sellerId
        return recommendedDishes.stream().map(dish -> {
            Map<String, Object> result = new HashMap<>();
            result.put("id", dish.getId());
            result.put("name", dish.getName());
            result.put("price", dish.getPrice());
            result.put("image", dish.getImage());
            result.put("description", dish.getDescription());
            result.put("status", dish.getStatus());
            result.put("sort", dish.getSort());
            result.put("createTime", dish.getCreateTime());
            result.put("updateTime", dish.getUpdateTime());
            
            // 添加 sellerId
            if (dish.getCategory() != null) {
                result.put("sellerId", dish.getCategory().getSellerId());
            } else {
                // 如果分类为空，尝试从数据库加载
                try {
                    entityManager.refresh(dish);
                    if (dish.getCategory() != null) {
                        result.put("sellerId", dish.getCategory().getSellerId());
                    }
                } catch (Exception e) {
                    System.err.println("加载分类失败:" + e.getMessage());
                }
            }
            
            return result;
        }).collect(Collectors.toList());
    }

    /**
     * 计算菜品的推荐分数
     * @param dish 菜品
     * @param user 用户
     * @return 推荐分数
     */
    private double calculateDishScore(Dish dish, User user) {
        double score = 0.0;

        // 1. 基于用户口味喜好的推荐
        if (user.getTastePreference() != null && !user.getTastePreference().isEmpty()) {
            score += calculateTasteScore(dish, user.getTastePreference());
        }

        // 2. 基于用户家乡的推荐
        if (user.getHometown() != null && !user.getHometown().isEmpty()) {
            score += calculateHometownScore(dish, user.getHometown());
        }

        // 3. 基于菜品热度的推荐（这里简化为基于排序字段）
        score += (100 - dish.getSort()) * 0.1;

        // 4. 基于菜品价格的推荐（这里简化为中等价格的菜品得分更高）
        score += calculatePriceScore(dish.getPrice());

        return score;
    }

    /**
     * 计算基于口味的推荐分数
     * @param dish 菜品
     * @param tastePreference 用户口味喜好
     * @return 口味推荐分数
     */
    private double calculateTasteScore(Dish dish, String tastePreference) {
        double score = 0.0;
        String description = dish.getDescription() != null ? dish.getDescription() : "";
        String name = dish.getName();

        // 简单的关键词匹配
        String[] tasteKeywords = tastePreference.split(",");
        for (String keyword : tasteKeywords) {
            keyword = keyword.trim();
            if (name.contains(keyword) || description.contains(keyword)) {
                score += 1.0;
            }
        }

        return score;
    }

    /**
     * 计算基于家乡的推荐分数
     * @param dish 菜品
     * @param hometown 用户家乡
     * @return 家乡推荐分数
     */
    private double calculateHometownScore(Dish dish, String hometown) {
        double score = 0.0;
        String description = dish.getDescription() != null ? dish.getDescription() : "";
        String name = dish.getName();

        // 1. 传统的关键词匹配（保留）
        if (name.contains(hometown) || description.contains(hometown)) {
            score += 1.0;
        }
        
        // 2. 基于省份的口味匹配
        score += calculateProvinceTasteMatch(dish, hometown);

        return score;
    }
    
    /**
     * 基于省份的口味匹配
     * @param dish 菜品
     * @param hometown 用户家乡
     * @return 省份口味匹配分数
     */
    private double calculateProvinceTasteMatch(Dish dish, String hometown) {
        // 省份与口味的映射表
        Map<String, List<String>> provinceTasteMap = new HashMap<>();
        
        // 华北地区
        provinceTasteMap.put("北京", Arrays.asList("咸", "甜", "香"));
        provinceTasteMap.put("天津", Arrays.asList("咸", "甜", "香"));
        provinceTasteMap.put("河北", Arrays.asList("咸", "香"));
        provinceTasteMap.put("山西", Arrays.asList("酸", "咸", "香"));
        provinceTasteMap.put("内蒙古", Arrays.asList("咸", "香", "辣"));
        
        // 东北地区
        provinceTasteMap.put("辽宁", Arrays.asList("咸", "甜", "酸"));
        provinceTasteMap.put("吉林", Arrays.asList("咸", "甜", "酸"));
        provinceTasteMap.put("黑龙江", Arrays.asList("咸", "甜", "酸"));
        
        // 华东地区
        provinceTasteMap.put("上海", Arrays.asList("甜", "鲜", "清淡"));
        provinceTasteMap.put("江苏", Arrays.asList("甜", "鲜", "清淡"));
        provinceTasteMap.put("浙江", Arrays.asList("鲜", "清淡", "甜"));
        provinceTasteMap.put("安徽", Arrays.asList("咸", "鲜", "香"));
        provinceTasteMap.put("福建", Arrays.asList("鲜", "甜", "清淡"));
        provinceTasteMap.put("江西", Arrays.asList("辣", "鲜"));
        provinceTasteMap.put("山东", Arrays.asList("咸", "香", "鲜"));
        
        // 中南地区
        provinceTasteMap.put("河南", Arrays.asList("咸", "香"));
        provinceTasteMap.put("湖北", Arrays.asList("辣", "鲜", "酸"));
        provinceTasteMap.put("湖南", Arrays.asList("辣", "鲜"));
        provinceTasteMap.put("广东", Arrays.asList("鲜", "清淡", "甜"));
        provinceTasteMap.put("广西", Arrays.asList("鲜", "酸", "辣"));
        provinceTasteMap.put("海南", Arrays.asList("鲜", "清淡", "甜"));
        
        // 西南地区
        provinceTasteMap.put("重庆", Arrays.asList("辣", "麻", "鲜"));
        provinceTasteMap.put("四川", Arrays.asList("辣", "麻", "鲜"));
        provinceTasteMap.put("贵州", Arrays.asList("辣", "酸", "鲜"));
        provinceTasteMap.put("云南", Arrays.asList("酸", "鲜", "辣"));
        provinceTasteMap.put("西藏", Arrays.asList("咸", "香", "酸"));
        
        // 西北地区
        provinceTasteMap.put("陕西", Arrays.asList("酸", "辣", "咸"));
        provinceTasteMap.put("甘肃", Arrays.asList("咸", "辣"));
        provinceTasteMap.put("青海", Arrays.asList("咸", "香"));
        provinceTasteMap.put("宁夏", Arrays.asList("咸", "香"));
        provinceTasteMap.put("新疆", Arrays.asList("咸", "香", "辣"));
        
        // 特别行政区
        provinceTasteMap.put("香港", Arrays.asList("鲜", "甜", "清淡"));
        provinceTasteMap.put("澳门", Arrays.asList("鲜", "甜", "清淡"));
        provinceTasteMap.put("台湾", Arrays.asList("甜", "鲜", "清淡"));
        
        // 获取用户家乡对应的口味偏好
        List<String> provinceTastes = provinceTasteMap.get(hometown);
        if (provinceTastes == null) {
            return 0.0;
        }
        
        // 计算菜品与省份口味的匹配度
        double matchScore = 0.0;
        String dishName = dish.getName();
        String dishDesc = dish.getDescription() != null ? dish.getDescription() : "";
        
        for (String taste : provinceTastes) {
            if (dishName.contains(taste) || dishDesc.contains(taste)) {
                matchScore += 0.5; // 每个匹配的口味加 0.5 分
            }
        }
        
        return matchScore;
    }

    /**
     * 计算基于价格的推荐分数
     * @param price 菜品价格
     * @return 价格推荐分数
     */
    private double calculatePriceScore(double price) {
        // 中等价格的菜品得分更高
        if (price >= 10 && price <= 50) {
            return 1.0;
        } else if (price < 10 || price > 100) {
            return 0.5;
        } else {
            return 0.8;
        }
    }

    /**
     * 根据菜品分类推荐相关菜品
     * @param categoryId 分类ID
     * @param limit 推荐数量
     * @return 推荐的菜品列表
     */
    public List<Dish> recommendDishesByCategory(Long categoryId, int limit) {
        return dishRepository.findByCategoryIdAndStatusOrderBySortAsc(categoryId, 1)
                .stream()
                .limit(limit)
                .collect(Collectors.toList());
    }

    /**
     * 推荐热门菜品
     * @param limit 推荐数量
     * @return 推荐的菜品列表
     */
    public List<Dish> recommendPopularDishes(int limit) {
        return dishRepository.findByStatusOrderBySortAsc(1)
                .stream()
                .limit(limit)
                .collect(Collectors.toList());
    }
}
