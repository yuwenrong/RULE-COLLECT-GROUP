package com.rulecollection.core.strategy.impl;

import com.rulecollection.core.rule.Rule;
import com.rulecollection.core.strategy.GroupingStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

/**
 * 随机分组策略
 */
@Component("randomGroupingStrategy")
public class RandomGroupingStrategy implements GroupingStrategy {
    
    private final Random random = new Random();
    
    @Override
    public String getName() {
        return "random";
    }
    
    @Override
    public String getDescription() {
        return "从匹配的规则中随机选择一个分组";
    }
    
    @Override
    public String selectGroup(List<Rule> matchedRules) {
        if (matchedRules == null || matchedRules.isEmpty()) {
            return null;
        }
        
        int randomIndex = random.nextInt(matchedRules.size());
        return matchedRules.get(randomIndex).getTargetGroup();
    }
    
    @Override
    public boolean isApplicable(List<Rule> rules) {
        return rules != null && !rules.isEmpty();
    }
}