package com.rulecollection.core.strategy;

import com.rulecollection.core.rule.Rule;
import java.util.List;

/**
 * 分组策略抽象接口
 * 定义如何从匹配的规则中选择最终分组
 */
public interface GroupingStrategy {
    
    /**
     * 获取策略名称
     * @return 策略名称
     */
    String getName();
    
    /**
     * 获取策略描述
     * @return 策略描述
     */
    String getDescription();
    
    /**
     * 根据匹配的规则选择分组
     * @param matchedRules 匹配的规则列表
     * @return 选择的分组
     */
    String selectGroup(List<Rule> matchedRules);
    
    /**
     * 验证策略是否适用于给定的规则
     * @param rules 规则列表
     * @return 是否适用
     */
    boolean isApplicable(List<Rule> rules);
}