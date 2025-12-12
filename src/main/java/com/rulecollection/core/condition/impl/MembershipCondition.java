package com.rulecollection.core.condition.impl;

/**
 * 会员条件
 */
public class MembershipCondition extends AbstractCondition {
    
    public MembershipCondition(boolean isMember) {
        super("membership", isMember, "boolean", "用户会员状态");
        addMetadata("category", "user_attribute");
        addMetadata("display_name", isMember ? "会员" : "非会员");
    }
    
    public boolean isMember() {
        return (Boolean) getValue();
    }
}