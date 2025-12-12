package com.rulecollection.core.rule;

import com.rulecollection.core.condition.Condition;
import java.util.List;
import java.util.Map;

/**
 * 规则抽象接口
 * 定义规则的基本结构和行为
 */
public interface Rule {
    
    /**
     * 获取规则ID
     * @return 规则ID
     */
    String getId();
    
    /**
     * 获取规则名称
     * @return 规则名称
     */
    String getName();
    
    /**
     * 获取规则描述
     * @return 规则描述
     */
    String getDescription();
    
    /**
     * 获取目标分组
     * @return 目标分组
     */
    String getTargetGroup();
    
    /**
     * 获取规则条件列表
     * @return 条件列表
     */
    List<Condition> getConditions();
    
    /**
     * 获取规则优先级
     * @return 优先级（数值越小优先级越高）
     */
    int getPriority();
    
    /**
     * 获取规则权重
     * @return 权重
     */
    double getWeight();
    
    /**
     * 判断规则是否启用
     * @return 是否启用
     */
    boolean isEnabled();
    
    /**
     * 匹配条件集合
     * @param conditions 条件集合
     * @return 是否匹配
     */
    boolean matches(List<Condition> conditions);
    
    /**
     * 获取规则元数据
     * @return 元数据
     */
    Map<String, Object> getMetadata();
}