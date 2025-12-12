package com.rulecollection.core.condition;

import java.util.Map;

/**
 * 条件项抽象接口
 * 所有用户属性（会员、部门、职级等）都实现此接口
 */
public interface Condition {
    
    /**
     * 获取条件名称
     * @return 条件名称
     */
    String getName();
    
    /**
     * 获取条件值
     * @return 条件值
     */
    Object getValue();
    
    /**
     * 获取条件类型
     * @return 条件类型
     */
    String getType();
    
    /**
     * 获取条件描述
     * @return 条件描述
     */
    String getDescription();
    
    /**
     * 验证条件是否有效
     * @return 是否有效
     */
    boolean isValid();
    
    /**
     * 获取条件元数据
     * @return 元数据
     */
    Map<String, Object> getMetadata();
}