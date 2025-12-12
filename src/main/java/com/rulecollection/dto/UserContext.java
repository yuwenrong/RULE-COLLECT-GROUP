package com.rulecollection.dto;

import com.rulecollection.core.condition.Condition;
import com.rulecollection.core.condition.impl.DepartmentCondition;
import com.rulecollection.core.condition.impl.LevelCondition;
import com.rulecollection.core.condition.impl.MembershipCondition;

import java.util.ArrayList;
import java.util.List;

/**
 * 用户上下文DTO
 */
public class UserContext {
    
    private String userId;
    private String username;
    private Boolean isMember;
    private Boolean membership; // 为了兼容性
    private String department;
    private String level;
    private String email;
    
    // Constructors
    public UserContext() {}
    
    public UserContext(String userId, String username, Boolean isMember, String department, String level) {
        this.userId = userId;
        this.username = username;
        this.isMember = isMember;
        this.membership = isMember; // 同步两个字段
        this.department = department;
        this.level = level;
    }
    
    // Getters and Setters
    public String getUserId() {
        return userId;
    }
    
    public void setUserId(String userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public Boolean getIsMember() {
        return isMember;
    }
    
    public void setIsMember(Boolean isMember) {
        this.isMember = isMember;
        this.membership = isMember; // 同步两个字段
    }
    
    // 添加 membership 相关方法以保持兼容性
    public Boolean getMembership() {
        return membership != null ? membership : isMember;
    }
    
    public void setMembership(Boolean membership) {
        this.membership = membership;
        this.isMember = membership; // 同步两个字段
    }
    
    public String getDepartment() {
        return department;
    }
    
    public void setDepartment(String department) {
        this.department = department;
    }
    
    public String getLevel() {
        return level;
    }
    
    public void setLevel(String level) {
        this.level = level;
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        this.email = email;
    }
    
    /**
     * 从用户上下文中提取条件列表
     */
    public List<Condition> extractConditions() {
        List<Condition> conditions = new ArrayList<>();
        
        // 添加会员条件
        if (getMembership() != null) {
            conditions.add(new MembershipCondition(getMembership()));
        }
        
        // 添加部门条件
        if (department != null && !department.trim().isEmpty()) {
            conditions.add(new DepartmentCondition(department));
        }
        
        // 添加职级条件
        if (level != null && !level.trim().isEmpty()) {
            conditions.add(new LevelCondition(level));
        }
        
        return conditions;
    }
    
    @Override
    public String toString() {
        return String.format("UserContext{userId='%s', username='%s', isMember=%s, department='%s', level='%s'}", 
                userId, username, isMember, department, level);
    }
}