package com.rulecollection.core.collector.impl;

import com.rulecollection.core.collector.ConditionCollector;
import com.rulecollection.core.collector.ConditionProvider;
import com.rulecollection.core.condition.Condition;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 默认条件收集器实现
 */
@Component
public class DefaultConditionCollector implements ConditionCollector {
    
    private final Map<String, ConditionProvider> providers = new ConcurrentHashMap<>();
    
    @Override
    public List<Condition> collect(Object userContext) {
        List<Condition> conditions = new ArrayList<>();
        
        for (ConditionProvider provider : providers.values()) {
            if (provider.canHandle(userContext)) {
                List<Condition> providerConditions = provider.provide(userContext);
                conditions.addAll(providerConditions);
            }
        }
        
        return conditions;
    }
    
    @Override
    public void addProvider(ConditionProvider provider) {
        if (provider != null && provider.getName() != null) {
            providers.put(provider.getName(), provider);
        }
    }
    
    @Override
    public void removeProvider(ConditionProvider provider) {
        if (provider != null && provider.getName() != null) {
            providers.remove(provider.getName());
        }
    }
    
    @Override
    public List<String> getSupportedTypes() {
        return new ArrayList<>(providers.values().stream()
                .map(ConditionProvider::getSupportedType)
                .collect(java.util.stream.Collectors.toList()));
    }
}