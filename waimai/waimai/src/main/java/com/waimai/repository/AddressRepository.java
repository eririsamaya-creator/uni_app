package com.waimai.repository;

import com.waimai.entity.Address;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 地址Repository接口
 */
@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    /**
     * 根据用户ID获取地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<Address> findByUser_IdOrderByIdDesc(Long userId);

    /**
     * 根据用户ID和状态获取地址列表
     * @param userId 用户ID
     * @param status 状态：0-禁用，1-启用
     * @return 地址列表
     */
    List<Address> findByUser_IdAndStatusOrderByIdDesc(Long userId, Integer status);

    /**
     * 根据用户ID和默认状态获取地址
     * @param userId 用户ID
     * @param isDefault 是否默认：0-否，1-是
     * @return 地址对象
     */
    Address findByUser_IdAndIsDefault(Long userId, Integer isDefault);

    /**
     * 根据用户ID和地址ID获取地址
     * @param userId 用户ID
     * @param id 地址ID
     * @return 地址对象
     */
    Address findByUser_IdAndId(Long userId, Long id);
}
