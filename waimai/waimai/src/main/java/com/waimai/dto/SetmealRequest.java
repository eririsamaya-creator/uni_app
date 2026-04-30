package com.waimai.dto;

import com.waimai.entity.Setmeal;
import com.waimai.entity.SetmealDish;

import java.util.List;

/**
 * 套餐请求DTO
 */
public class SetmealRequest {
    private Setmeal setmeal;
    private List<SetmealDish> setmealDishes;

    public Setmeal getSetmeal() {
        return setmeal;
    }

    public void setSetmeal(Setmeal setmeal) {
        this.setmeal = setmeal;
    }

    public List<SetmealDish> getSetmealDishes() {
        return setmealDishes;
    }

    public void setSetmealDishes(List<SetmealDish> setmealDishes) {
        this.setmealDishes = setmealDishes;
    }
}
