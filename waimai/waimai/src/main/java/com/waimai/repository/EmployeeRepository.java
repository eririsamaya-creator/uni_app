package com.waimai.repository;

import com.waimai.entity.Employee;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

/**
 * 员工 Repository 接口
 */
@Repository
public interface EmployeeRepository extends JpaRepository<Employee, Long> {

    /**
     * 根据手机号查找员工
     * @param phone 手机号
     * @return 员工对象
     */
    Employee findByPhone(String phone);

    /**
     * 根据商家用户 ID 查找员工列表
     * @param sellerId 商家用户 ID
     * @return 员工列表
     */
    List<Employee> findBySellerId(Long sellerId);

    /**
     * 根据商家用户 ID 和手机号查找员工
     * @param sellerId 商家用户 ID
     * @param phone 手机号
     * @return 员工对象
     */
    Employee findBySellerIdAndPhone(Long sellerId, String phone);
}
