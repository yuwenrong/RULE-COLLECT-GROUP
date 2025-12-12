package com.rulecollection.core.rule.impl;

import com.rulecollection.core.condition.Condition;
import java.util.List;

/**
 * 基础规则实现
 * 所有条件都必须匹配
 */
public class BasicRule extends AbstractRule {

    
    // Builder 静态方法
    public static BasicRuleBuilder builder() {
        return new BasicRuleBuilder();
    }
    
    /**
     * BasicRule 构建器
     */
    public static class BasicRuleBuilder {
        private String id;
        private String name;
        private String description;
        private String targetGroup;
        private List<Condition> conditions;
        private int priority = 100;
        private double weight = 1.0;
        private boolean enabled = true;
        private java.util.Map<String, Object> metadata = new java.util.HashMap<>();
        
        public BasicRuleBuilder id(String id) {
            this.id = id;
            return this;
        }
        
        public BasicRuleBuilder name(String name) {
            this.name = name;
            return this;
        }
        
        public BasicRuleBuilder description(String description) {
            this.description = description;
            return this;
        }
        
        public BasicRuleBuilder targetGroup(String targetGroup) {
            this.targetGroup = targetGroup;
            return this;
        }
        
        public BasicRuleBuilder conditions(List<Condition> conditions) {
            this.conditions = conditions;
            return this;
        }
        
        public BasicRuleBuilder priority(int priority) {
            this.priority = priority;
            return this;
        }
        
        public BasicRuleBuilder weight(double weight) {
            this.weight = weight;
            return this;
        }
        
        public BasicRuleBuilder enabled(boolean enabled) {
            this.enabled = enabled;
            return this;
        }
        
        public BasicRuleBuilder metadata(java.util.Map<String, Object> metadata) {
            this.metadata = metadata;
            return this;
        }
        
        public BasicRule build() {
            BasicRule rule = new BasicRule();
            rule.id = this.id;
            rule.name = this.name;
            rule.targetGroup = this.targetGroup;
            rule.description = this.description;
            rule.conditions = this.conditions != null ? new java.util.ArrayList<>(this.conditions) : new java.util.ArrayList<>();
            rule.priority = this.priority;
            rule.weight = this.weight;
            rule.enabled = this.enabled;
            rule.metadata = this.metadata != null ? new java.util.HashMap<>(this.metadata) : new java.util.HashMap<>();
            return rule;
        }
    }

    
    @Override
    public boolean matches(List<Condition> conditions) {
        if (conditions == null || conditions.isEmpty()) {
            return false;
        }
        
        if (this.conditions.isEmpty()) {
            return true;
        }
        
        // 检查所有规则条件是否都在用户条件中
        for (Condition ruleCondition : this.conditions) {
            boolean matched = false;
            for (Condition userCondition : conditions) {
                if (conditionsMatch(ruleCondition, userCondition)) {
                    matched = true;
                    break;
                }
            }
            if (!matched) {
                return false;
            }
        }
        
        return true;
    }
    
    private boolean conditionsMatch(Condition ruleCondition, Condition userCondition) {
        if (!ruleCondition.getName().equals(userCondition.getName())) {
            return false;
        }
        
        if (!ruleCondition.getType().equals(userCondition.getType())) {
            return false;
        }
        
        return ruleCondition.getValue().equals(userCondition.getValue());
    }
}