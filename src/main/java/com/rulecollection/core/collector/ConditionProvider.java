package com.rulecollection.core.collector;

import com.rulecollection.core.condition.Condition;
import java.util.List;

/**
 * 条件提供者接口
 * 每个提供者负责提供特定类型的条件
 */
public interface ConditionProvider {
    
    /**
     * 获取提供者名称
     * @return 提供者名称
     */
    String getName();
    
    /**
     * 提供条件
     * @param userContext 用户上下文
     * @return 条件列表
     */
    List<Condition> provide(Object userContext);
    
    /**
     * 获取支持的条件类型
     * @return 条件类型
     */
    String getSupportedType();
    
    /**
     * 判断是否可以处理给定的用户上下文
     * @param userContext 用户上下文
     * @return 是否可以处理
     */
    boolean canHandle(Object userContext);
}