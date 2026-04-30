package com.waimai.controller;

import com.waimai.common.Result;
import com.waimai.entity.Employee;
import com.waimai.service.EmployeeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 员工控制器类
 */
@RestController
@RequestMapping("/admin/employee")
public class EmployeeController {

    @Autowired
    private EmployeeService employeeService;

    /**
     * 添加员工
     * @param employee 员工信息
     * @param operatorId 操作人 ID
     * @param sellerId 商家用户 ID
     * @return 添加结果
     */
    @PostMapping("/add")
    public Result<?> addEmployee(@RequestBody Employee employee, @RequestParam Long operatorId, @RequestParam Long sellerId) {
        try {
            Employee addedEmployee = employeeService.addEmployee(employee, operatorId, sellerId);
            return Result.success(addedEmployee);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 更新员工信息
     * @param employee 员工信息
     * @param operatorId 操作人 ID
     * @return 更新结果
     */
    @PutMapping("/update")
    public Result<?> updateEmployee(@RequestBody Employee employee, @RequestParam Long operatorId) {
        try {
            Employee updatedEmployee = employeeService.updateEmployee(employee, operatorId);
            return Result.success(updatedEmployee);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 删除员工
     * @param id 员工 ID
     * @return 删除结果
     */
    @DeleteMapping("/delete/{id}")
    public Result<?> deleteEmployee(@PathVariable Long id) {
        try {
            boolean result = employeeService.deleteEmployee(id);
            return Result.success(result);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取员工详情
     * @param id 员工 ID
     * @return 员工信息
     */
    @GetMapping("/get/{id}")
    public Result<?> getEmployeeById(@PathVariable Long id) {
        try {
            Employee employee = employeeService.getEmployeeById(id);
            if (employee == null) {
                return Result.error("员工不存在");
            }
            return Result.success(employee);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 获取所有员工
     * @return 员工列表
     */
    @GetMapping("/list")
    public Result<?> getAllEmployees() {
        try {
            List<Employee> employees = employeeService.getAllEmployees();
            return Result.success(employees);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    /**
     * 根据商家用户 ID 获取员工列表
     * @param sellerId 商家用户 ID
     * @return 员工列表
     */
    @GetMapping("/list/{sellerId}")
    public Result<?> getEmployeesBySellerId(@PathVariable Long sellerId) {
        try {
            List<Employee> employees = employeeService.getEmployeesBySellerId(sellerId);
            return Result.success(employees);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
