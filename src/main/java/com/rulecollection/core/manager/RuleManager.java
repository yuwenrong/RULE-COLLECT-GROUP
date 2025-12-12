package com.rulecollection.core.manager;

import com.rulecollection.core.condition.Condition;
import com.rulecollection.core.rule.Rule;

import java.util.List;

/**
 * 规则管理器接口
 * 负责规则的加载、匹配和管理
 */
public interface RuleManager {
    
    /**
     * 加载所有规则
     */
    void loadRules();
    
    /**
     * 添加规则
     * @param rule 规则
     */
    void addRule(Rule rule);
    
    /**
     * 移除规则
     * @param ruleId 规则ID
     */
    void removeRule(String ruleId);
    
    /**
     * 更新规则
     * @param rule 规则
     */
    void updateRule(Rule rule);
    
    /**
     * 获取所有规则
     * @return 规则列表
     */
    List<Rule> getAllRules();
    
    /**
     * 根据ID获取规则
     * @param ruleId 规则ID
     * @return 规则
     */
    Rule getRule(String ruleId);
    
    /**
     * 匹配条件集合，返回匹配的规则
     * @param conditions 条件集合
     * @return 匹配的规则列表
     */
    List<Rule> matchRules(List<Condition> conditions);
    
    /**
     * 获取启用的规则
     * @return 启用的规则列表
     */
    List<Rule> getEnabledRules();
    
    /**
     * 启用/禁用规则
     * @param ruleId 规则ID
     * @param enabled 是否启用
     */
    void enableRule(String ruleId, boolean enabled);
}