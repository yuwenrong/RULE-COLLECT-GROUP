package com.rulecollection.core.strategy.impl;

import com.rulecollection.core.rule.Rule;
import com.rulecollection.core.strategy.GroupingStrategy;
import org.springframework.stereotype.Component;

import java.util.List;

/**
 * 优先级分组策略
 */
@Component("priorityGroupingStrategy")
public class PriorityGroupingStrategy implements GroupingStrategy {
    
    @Override
    public String getName() {
        return "priority";
    }
    
    @Override
    public String getDescription() {
        return "选择优先级最高的规则对应的分组";
    }
    
    @Override
    public String selectGroup(List<Rule> matchedRules) {
        if (matchedRules == null || matchedRules.isEmpty()) {
            return null;
        }
        
        // 找到优先级最高的规则（数值越小优先级越高）
        Rule highestPriorityRule = matchedRules.stream()
                .min((r1, r2) -> Integer.compare(r1.getPriority(), r2.getPriority()))
                .orElse(null);
        
        return highestPriorityRule != null ? highestPriorityRule.getTargetGroup() : null;
    }
    
    @Override
    public boolean isApplicable(List<Rule> rules) {
        return rules != null && !rules.isEmpty();
    }
}