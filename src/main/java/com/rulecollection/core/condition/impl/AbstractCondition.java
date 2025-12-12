package com.rulecollection.core.condition.impl;

import com.rulecollection.core.condition.Condition;
import java.util.HashMap;
import java.util.Map;

/**
 * 条件抽象基类
 */
public abstract class AbstractCondition implements Condition {
    
    protected String name;
    protected Object value;
    protected String type;
    protected String description;
    protected Map<String, Object> metadata;
    
    public AbstractCondition(String name, Object value, String type, String description) {
        this.name = name;
        this.value = value;
        this.type = type;
        this.description = description;
        this.metadata = new HashMap<>();
    }
    
    @Override
    public String getName() {
        return name;
    }
    
    @Override
    public Object getValue() {
        return value;
    }
    
    @Override
    public String getType() {
        return type;
    }
    
    @Override
    public String getDescription() {
        return description;
    }
    
    @Override
    public boolean isValid() {
        return name != null && !name.trim().isEmpty() && value != null;
    }
    
    @Override
    public Map<String, Object> getMetadata() {
        return new HashMap<>(metadata);
    }
    
    public void addMetadata(String key, Object value) {
        this.metadata.put(key, value);
    }
    
    @Override
    public String toString() {
        return String.format("%s[name=%s, type=%s, value=%s]", 
                getClass().getSimpleName(), name, type, value);
    }
    
    @Override
    public boolean equals(Object obj) {
        if (this == obj) return true;
        if (obj == null || getClass() != obj.getClass()) return false;
        
        AbstractCondition that = (AbstractCondition) obj;
        return name.equals(that.name) && type.equals(that.type);
    }
    
    @Override
    public int hashCode() {
        return name.hashCode() + type.hashCode();
    }
}