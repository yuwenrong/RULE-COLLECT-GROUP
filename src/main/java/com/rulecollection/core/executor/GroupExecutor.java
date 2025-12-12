package com.rulecollection.core.executor;

import com.rulecollection.core.condition.Condition;
import com.rulecollection.core.strategy.GroupingStrategy;

import java.util.List;

/**
 * 分组执行器接口
 * 负责执行最终的分组逻辑
 */
public interface GroupExecutor {
    
    /**
     * 执行分组
     * @param conditions 条件集合
     * @param strategy 分组策略
     * @return 分组结果
     */
    GroupResult execute(List<Condition> conditions, GroupingStrategy strategy);
    
    /**
     * 设置默认分组
     * @param defaultGroup 默认分组
     */
    void setDefaultGroup(String defaultGroup);
    
    /**
     * 获取默认分组
     * @return 默认分组
     */
    String getDefaultGroup();
}