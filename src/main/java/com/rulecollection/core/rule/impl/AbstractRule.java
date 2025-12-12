package com.rulecollection.core.rule.impl;

import com.rulecollection.core.condition.Condition;
import com.rulecollection.core.rule.Rule;
import java.util.*;

/**
 * 规则抽象基类
 */
public abstract class AbstractRule implements Rule {
    
    protected String id;
    protected String name;
    protected String description;
    protected String targetGroup;
    protected List<Condition> conditions;
    protected int priority;
    protected double weight;
    protected boolean enabled;
    protected Map<String, Object> metadata;
    
    public AbstractRule() {
        this.conditions = new ArrayList<>();
        this.priority = 100;
        this.weight = 1.0;
        this.enabled = true;
        this.metadata = new HashMap<>();
        this.description = "";
    }
    
    @Override
    public String getId() {
        return id;
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public String getDescription() {
        return description;
    }
    
    @Override
    public String getTargetGroup() {
        return targetGroup;
    }
    
    @Override
    public List<Condition> getConditions() {
        return new ArrayList<>(conditions);
    }
    
    @Override
    public int getPriority() {
        return priority;
    }
    
    @Override
    public double getWeight() {
        return weight;
    }
    
    @Override
    public boolean isEnabled() {
        return enabled;
    }
    
    @Override
    public Map<String, Object> getMetadata() {
        return new HashMap<>(metadata);
    }
    
    // Builder methods
    public AbstractRule description(String description) {
        this.description = description;
        return this;
    }
    
    public AbstractRule priority(int priority) {
        this.priority = priority;
        return this;
    }
    
    public AbstractRule weight(double weight) {
        this.weight = weight;
        return this;
    }
    
    public AbstractRule enabled(boolean enabled) {
        this.enabled = enabled;
        return this;
    }
    
    public AbstractRule addCondition(Condition condition) {
        this.conditions.add(condition);
        return this;
    }
    
    public AbstractRule addMetadata(String key, Object value) {
        this.metadata.put(key, value);
        return this;
    }
    
    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
    }
    
    @Override
    public String toString() {
        return String.format("Rule{id='%s', name='%s', targetGroup='%s', priority=%d, enabled=%s}", 
                id, name, targetGroup, priority, enabled);
    }
}