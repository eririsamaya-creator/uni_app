package com.waimai.service;

import com.waimai.entity.Employee;
import com.waimai.repository.EmployeeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Date;
import java.util.List;

/**
 * 员工服务类
 */
@Service
public class EmployeeService {

    @Autowired
    private EmployeeRepository employeeRepository;

    /**
     * 添加员工
     * @param employee 员工信息
     * @param operatorId 操作人 ID
     * @param sellerId 商家用户 ID
     * @return 添加的员工
     */
    @Transactional
    public Employee addEmployee(Employee employee, Long operatorId, Long sellerId) {
        // 检查手机号是否已存在
        if (employeeRepository.findBySellerIdAndPhone(sellerId, employee.getPhone()) != null) {
            throw new RuntimeException("手机号已存在");
        }

        // 设置商家用户 ID
        employee.setSellerId(sellerId);

        // 设置创建和更新信息
        Date now = new Date();
        employee.setCreateTime(now);
        employee.setUpdateTime(now);
        employee.setCreateUser(operatorId);
        employee.setUpdateUser(operatorId);

        // 保存员工
        return employeeRepository.save(employee);
    }

    /**
     * 更新员工信息
     * @param employee 员工信息
     * @param operatorId 操作人 ID
     * @return 更新后的员工
     */
    @Transactional
    public Employee updateEmployee(Employee employee, Long operatorId) {
        Employee existingEmployee = employeeRepository.findById(employee.getId()).orElse(null);
        if (existingEmployee == null) {
            throw new RuntimeException("员工不存在");
        }

        // 检查手机号是否被其他员工使用
        if (!existingEmployee.getPhone().equals(employee.getPhone())) {
            if (employeeRepository.findBySellerIdAndPhone(existingEmployee.getSellerId(), employee.getPhone()) != null) {
                throw new RuntimeException("手机号已存在");
            }
        }

        // 更新员工信息
        existingEmployee.setName(employee.getName());
        existingEmployee.setPhone(employee.getPhone());
        existingEmployee.setGender(employee.getGender());
        existingEmployee.setPosition(employee.getPosition());

        // 设置更新信息
        existingEmployee.setUpdateTime(new Date());
        existingEmployee.setUpdateUser(operatorId);

        // 保存更新
        return employeeRepository.save(existingEmployee);
    }

    /**
     * 删除员工
     * @param id 员工 ID
     * @return 是否删除成功
     */
    @Transactional
    public boolean deleteEmployee(Long id) {
        Employee employee = employeeRepository.findById(id).orElse(null);
        if (employee == null) {
            throw new RuntimeException("员工不存在");
        }

        // 删除员工
        employeeRepository.delete(employee);
        return true;
    }

    /**
     * 根据 ID 获取员工
     * @param id 员工 ID
     * @return 员工对象
     */
    public Employee getEmployeeById(Long id) {
        return employeeRepository.findById(id).orElse(null);
    }

    /**
     * 获取所有员工
     * @return 员工列表
     */
    public List<Employee> getAllEmployees() {
        return employeeRepository.findAll();
    }

    /**
     * 根据商家用户 ID 获取员工列表
     * @param sellerId 商家用户 ID
     * @return 员工列表
     */
    public List<Employee> getEmployeesBySellerId(Long sellerId) {
        return employeeRepository.findBySellerId(sellerId);
    }
}
