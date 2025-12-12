package com.rulecollection.core.condition.impl;

/**
 * 部门条件
 */
public class DepartmentCondition extends AbstractCondition {
    
    public DepartmentCondition(String department) {
        super("department", department, "string", "用户所属部门");
        addMetadata("category", "organizational");
        addMetadata("display_name", "部门：" + department);
    }
    
    public String getDepartment() {
        return (String) getValue();
    }
}