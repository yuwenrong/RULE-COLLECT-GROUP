package com.rulecollection.core.condition.impl;

/**
 * 职级条件
 */
public class LevelCondition extends AbstractCondition {
    
    public LevelCondition(String level) {
        super("level", level, "string", "用户职级");
        addMetadata("category", "organizational");
        addMetadata("display_name", "职级：" + level);
    }
    
    public String getLevel() {
        return (String) getValue();
    }
}