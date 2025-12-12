package com.rulecollection.core.executor.impl;

import com.rulecollection.core.condition.Condition;
import com.rulecollection.core.executor.GroupExecutor;
import com.rulecollection.core.executor.GroupResult;
import com.rulecollection.core.manager.RuleManager;
import com.rulecollection.core.strategy.GroupingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 默认分组执行器实现
 */
@Component
public class DefaultGroupExecutor implements GroupExecutor {
    
    @Autowired
    private RuleManager ruleManager;
    
    private String defaultGroup = "default";
    
    @Override
    public GroupResult execute(List<Condition> conditions, GroupingStrategy strategy) {
        try {
            // 1. 使用规则管理器匹配规则
            List<com.rulecollection.core.rule.Rule> matchedRules = ruleManager.matchRules(conditions);
            
            if (matchedRules.isEmpty()) {
                return new GroupResult("No rules matched, using default group: " + defaultGroup);
            }
            
            // 2. 使用分组策略选择分组
            String selectedGroup = strategy.selectGroup(matchedRules);
            
            if (selectedGroup == null || selectedGroup.trim().isEmpty()) {
                selectedGroup = defaultGroup;
            }
            
            // 3. 返回分组结果
            GroupResult result = new GroupResult(selectedGroup, matchedRules, strategy.getName());
            result.setSuccess(true);
            return result;
            
        } catch (Exception e) {
            return new GroupResult("Error executing group: " + e.getMessage());
        }
    }
    
    @Override
    public void setDefaultGroup(String defaultGroup) {
        this.defaultGroup = defaultGroup;
    }
    
    @Override
    public String getDefaultGroup() {
        return defaultGroup;
    }
}