package com.rulecollection.core.manager.impl;

import com.rulecollection.core.condition.Condition;
import com.rulecollection.core.manager.RuleManager;
import com.rulecollection.core.rule.Rule;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * 默认规则管理器实现
 */
@Component
public class DefaultRuleManager implements RuleManager {
    
    private final Map<String, Rule> rules = new ConcurrentHashMap<>();
    
    @Override
    public void loadRules() {
        // 这里可以从数据库、配置文件等加载规则
        // 目前使用内存存储，实际项目中可以集成数据库
    }
    
    @Override
    public void addRule(Rule rule) {
        if (rule != null && rule.getId() != null) {
            rules.put(rule.getId(), rule);
        }
    }
    
    @Override
    public void removeRule(String ruleId) {
        if (ruleId != null) {
            rules.remove(ruleId);
        }
    }
    
    @Override
    public void updateRule(Rule rule) {
        if (rule != null && rule.getId() != null) {
            rules.put(rule.getId(), rule);
        }
    }
    
    @Override
    public List<Rule> getAllRules() {
        return new ArrayList<>(rules.values());
    }
    
    @Override
    public Rule getRule(String ruleId) {
        return rules.get(ruleId);
    }
    
    @Override
    public List<Rule> matchRules(List<Condition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            return Collections.emptyList();
        }
        
        return rules.values().stream()
                .filter(Rule::isEnabled)
                .filter(rule -> rule.matches(conditions))
                .sorted(Comparator.comparingInt(Rule::getPriority))
                .collect(Collectors.toList());
    }
    
    @Override
    public List<Rule> getEnabledRules() {
        return rules.values().stream()
                .filter(Rule::isEnabled)
                .sorted(Comparator.comparingInt(Rule::getPriority))
                .collect(Collectors.toList());
    }
    
    @Override
    public void enableRule(String ruleId, boolean enabled) {
        Rule rule = rules.get(ruleId);
        if (rule instanceof com.rulecollection.core.rule.impl.BasicRule) {
            ((com.rulecollection.core.rule.impl.BasicRule) rule).setEnabled(enabled);
        }
    }
}