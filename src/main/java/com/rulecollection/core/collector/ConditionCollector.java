package com.rulecollection.core.collector;

import com.rulecollection.core.condition.Condition;
import java.util.List;

/**
 * 条件收集器接口
 * 负责收集用户的各项条件
 */
public interface ConditionCollector {
    
    /**
     * 收集所有条件
     * @param userContext 用户上下文
     * @return 条件列表
     */
    List<Condition> collect(Object userContext);
    
    /**
     * 添加条件提供者
     * @param provider 条件提供者
     */
    void addProvider(ConditionProvider provider);
    
    /**
     * 移除条件提供者
     * @param provider 条件提供者
     */
    void removeProvider(ConditionProvider provider);
    
    /**
     * 获取支持的条件类型
     * @return 条件类型列表
     */
    List<String> getSupportedTypes();
}