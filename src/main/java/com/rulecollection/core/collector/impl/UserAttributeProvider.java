package com.rulecollection.core.collector.impl;

import com.rulecollection.core.collector.ConditionProvider;
import com.rulecollection.core.condition.Condition;
import com.rulecollection.core.condition.impl.DepartmentCondition;
import com.rulecollection.core.condition.impl.LevelCondition;
import com.rulecollection.core.condition.impl.MembershipCondition;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * 用户属性条件提供者
 */
@Component
public class UserAttributeProvider implements ConditionProvider {
    
    @Override
    public String getName() {
        return "userAttributeProvider";
    }
    
    @Override
    public List<Condition> provide(Object userContext) {
        List<Condition> conditions = new ArrayList<>();
        
        if (userContext instanceof Map) {
            @SuppressWarnings("unchecked")
            Map<String, Object> userMap = (Map<String, Object>) userContext;
            
            // 会员状态
            Object isMember = userMap.get("isMember");
            if (isMember != null) {
                conditions.add(new MembershipCondition(Boolean.valueOf(isMember.toString())));
            }
            
            // 部门
            Object department = userMap.get("department");
            if (department != null) {
                conditions.add(new DepartmentCondition(department.toString()));
            }
            
            // 职级
            Object level = userMap.get("level");
            if (level != null) {
                conditions.add(new LevelCondition(level.toString()));
            }
        }
        
        return conditions;
    }
    
    @Override
    public String getSupportedType() {
        return "user_attribute";
    }
    
    @Override
    public boolean canHandle(Object userContext) {
        return userContext instanceof Map;
    }
}