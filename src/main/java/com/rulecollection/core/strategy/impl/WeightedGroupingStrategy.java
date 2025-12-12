package com.rulecollection.core.strategy.impl;

import com.rulecollection.core.rule.Rule;
import com.rulecollection.core.strategy.GroupingStrategy;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Random;

/**
 * 权重分组策略
 */
@Component("weightedGroupingStrategy")
public class WeightedGroupingStrategy implements GroupingStrategy {
    
    private final Random random = new Random();
    
    @Override
    public String getName() {
        return "weighted";
    }
    
    @Override
    public String getDescription() {
        return "根据规则权重选择分组，权重越高被选中的概率越大";
    }
    
    @Override
    public String selectGroup(List<Rule> matchedRules) {
        if (matchedRules == null || matchedRules.isEmpty()) {
            return null;
        }
        
        if (matchedRules.size() == 1) {
            return matchedRules.get(0).getTargetGroup();
        }
        
        // 计算总权重
        double totalWeight = matchedRules.stream()
                .mapToDouble(Rule::getWeight)
                .sum();
        
        if (totalWeight <= 0) {
            // 如果权重都为0或负数，则使用随机策略
            int randomIndex = random.nextInt(matchedRules.size());
            return matchedRules.get(randomIndex).getTargetGroup();
        }
        
        // 按权重随机选择
        double randomValue = random.nextDouble() * totalWeight;
        double currentWeight = 0;
        
        for (Rule rule : matchedRules) {
            currentWeight += rule.getWeight();
            if (randomValue <= currentWeight) {
                return rule.getTargetGroup();
            }
        }
        
        // 兜底：返回最后一个
        return matchedRules.get(matchedRules.size() - 1).getTargetGroup();
    }
    
    @Override
    public boolean isApplicable(List<Rule> rules) {
        return rules != null && !rules.isEmpty();
    }
}