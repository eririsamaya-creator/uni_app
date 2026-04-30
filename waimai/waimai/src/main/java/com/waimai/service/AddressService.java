package com.waimai.service;

import com.waimai.entity.Address;
import com.waimai.entity.User;
import com.waimai.repository.AddressRepository;
import com.waimai.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 地址服务类
 */
@Service
public class AddressService {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    /**
     * 添加地址
     * @param address 地址信息
     * @return 添加的地址
     */
    @Transactional
    public Address addAddress(Address address) {
        // 根据前端传入的 userId 查询 User 并关联
        if (address.getUserId() != null) {
            User user = userRepository.findById(address.getUserId()).orElse(null);
            address.setUser(user);
        }

        // 如果是默认地址，先将其他地址设置为非默认
        if (address.getIsDefault() == 1 && address.getUserId() != null) {
            setOtherAddressNonDefault(address.getUserId());
        }

        // 设置默认状态
        if (address.getIsDefault() == null) {
            address.setIsDefault(0);
        }

        // 设置默认状态
        if (address.getStatus() == null) {
            address.setStatus(1);
        }

        return addressRepository.save(address);
    }

    /**
     * 更新地址
     * @param address 地址信息
     * @return 更新后的地址
     */
    @Transactional
    public Address updateAddress(Address address) {
        Address existingAddress = addressRepository.findById(address.getId()).orElse(null);
        if (existingAddress == null) {
            throw new RuntimeException("地址不存在");
        }

        // 如果是默认地址，先将其他地址设置为非默认
        if (address.getIsDefault() == 1) {
            setOtherAddressNonDefault(existingAddress.getUser().getId());
        }

        // 更新地址信息
        existingAddress.setName(address.getName());
        existingAddress.setPhone(address.getPhone());
        existingAddress.setProvince(address.getProvince());
        existingAddress.setCity(address.getCity());
        existingAddress.setDistrict(address.getDistrict());
        existingAddress.setDetail(address.getDetail());
        existingAddress.setPostalCode(address.getPostalCode());
        existingAddress.setIsDefault(address.getIsDefault());
        existingAddress.setStatus(address.getStatus());
        existingAddress.setLatitude(address.getLatitude());
        existingAddress.setLongitude(address.getLongitude());

        // 保存更新
        return addressRepository.save(existingAddress);
    }

    /**
     * 删除地址
     * @param id 地址ID
     * @param userId 用户ID
     * @return 是否删除成功
     */
    @Transactional
    public boolean deleteAddress(Long id, Long userId) {
        Address address = addressRepository.findByUser_IdAndId(userId, id);
        if (address == null) {
            throw new RuntimeException("地址不存在");
        }

        // 删除地址
        addressRepository.delete(address);
        return true;
    }

    /**
     * 根据ID获取地址
     * @param id 地址ID
     * @param userId 用户ID
     * @return 地址对象
     */
    public Address getAddressById(Long id, Long userId) {
        return addressRepository.findByUser_IdAndId(userId, id);
    }

    /**
     * 根据用户ID获取地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    public List<Address> getAddressByUserId(Long userId) {
        return addressRepository.findByUser_IdOrderByIdDesc(userId);
    }

    /**
     * 根据用户ID和状态获取地址列表
     * @param userId 用户ID
     * @param status 状态：0-禁用，1-启用
     * @return 地址列表
     */
    public List<Address> getAddressByUserIdAndStatus(Long userId, Integer status) {
        return addressRepository.findByUser_IdAndStatusOrderByIdDesc(userId, status);
    }

    /**
     * 获取用户的默认地址
     * @param userId 用户ID
     * @return 默认地址
     */
    public Address getDefaultAddress(Long userId) {
        return addressRepository.findByUser_IdAndIsDefault(userId, 1);
    }

    /**
     * 设置默认地址
     * @param id 地址ID
     * @param userId 用户ID
     * @return 更新后的地址
     */
    @Transactional
    public Address setDefaultAddress(Long id, Long userId) {
        // 先将其他地址设置为非默认
        setOtherAddressNonDefault(userId);

        // 获取要设置为默认的地址
        Address address = addressRepository.findByUser_IdAndId(userId, id);
        if (address == null) {
            throw new RuntimeException("地址不存在");
        }

        // 设置为默认地址
        address.setIsDefault(1);
        return addressRepository.save(address);
    }

    /**
     * 将用户的其他地址设置为非默认
     * @param userId 用户ID
     */
    @Transactional
    private void setOtherAddressNonDefault(Long userId) {
        List<Address> addresses = addressRepository.findByUser_IdOrderByIdDesc(userId);
        for (Address address : addresses) {
            if (address.getIsDefault() == 1) {
                address.setIsDefault(0);
                addressRepository.save(address);
            }
        }
    }
}
