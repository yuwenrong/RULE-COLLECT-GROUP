package com.rulecollection.config;

import com.rulecollection.core.condition.impl.DepartmentCondition;
import com.rulecollection.core.condition.impl.LevelCondition;
import com.rulecollection.core.condition.impl.MembershipCondition;
import com.rulecollection.core.manager.RuleManager;
import com.rulecollection.core.rule.impl.BasicRule;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.util.Arrays;
import java.util.List;

/**
 * 规则初始化器
 * 在应用启动时初始化默认规则
 */
@Component
public class RuleInitializer implements ApplicationRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(RuleInitializer.class);
    
    @Autowired
    private RuleManager ruleManager;
    
    private boolean initialized = false;
    
    /**
     * PostConstruct方式初始化（确保在其他Bean初始化后执行）
     */
    @PostConstruct
    public void initializeRules() {
        if (initialized) {
            return;
        }
        
        logger.info("开始初始化默认规则...");
        
        try {
            // 清空现有规则（避免重复）
            ruleManager.getAllRules().clear();
            
            // 创建默认规则
            createDefaultRules();
            
            // 创建业务规则示例
            createBusinessRules();
            
            initialized = true;
            
            logger.info("规则初始化完成，共加载{}条规则", ruleManager.getAllRules().size());
            
        } catch (Exception e) {
            logger.error("规则初始化失败", e);
            throw new RuntimeException("规则初始化失败", e);
        }
    }
    
    /**
     * 创建默认规则
     */
    private void createDefaultRules() {
        // 规则1: VIP会员 -> 高优先级分组
        BasicRule vipRule = BasicRule.builder()
                .id("vip-high-priority")
                .name("VIP会员高优先级规则")
                .description("VIP会员自动分配到高优先级分组")
                .targetGroup("high-priority")
                .conditions(Arrays.asList(new MembershipCondition(true)))
                .priority(1)
                .weight(10.0)
                .enabled(true)
                .build();
        
        // 规则2: 开发部门 -> 技术分组
        BasicRule devRule = BasicRule.builder()
                .id("dev-department")
                .name("开发部门技术规则")
                .description("开发部门员工分配到技术分组")
                .targetGroup("technical")
                .conditions(Arrays.asList(new DepartmentCondition("development")))
                .priority(5)
                .weight(8.0)
                .enabled(true)
                .build();
        
        // 规则3: 高级人员 -> 专家分组
        BasicRule seniorRule = BasicRule.builder()
                .id("senior-expert")
                .name("高级人员专家规则")
                .description("高级人员分配到专家分组")
                .targetGroup("expert")
                .conditions(Arrays.asList(new LevelCondition("senior")))
                .priority(3)
                .weight(7.0)
                .enabled(true)
                .build();
        
        // 规则4: 普通会员 -> 标准分组
        BasicRule standardRule = BasicRule.builder()
                .id("standard-group")
                .name("普通会员标准规则")
                .description("普通会员分配到标准分组")
                .targetGroup("standard")
                .conditions(Arrays.asList(new MembershipCondition(false)))
                .priority(10)
                .weight(5.0)
                .enabled(true)
                .build();
        
        // 规则5: 默认规则（无条件）-> 默认分组
        BasicRule defaultRule = BasicRule.builder()
                .id("default-group")
                .name("默认分组规则")
                .description("当其他规则都不匹配时的默认分组")
                .targetGroup("default")
                .conditions(List.of()) // 无条件，总是匹配
                .priority(100)
                .weight(1.0)
                .enabled(true)
                .build();
        
        // 添加所有规则
        ruleManager.addRule(vipRule);
        ruleManager.addRule(devRule);
        ruleManager.addRule(seniorRule);
        ruleManager.addRule(standardRule);
        ruleManager.addRule(defaultRule);
    }
    
    /**
     * 创建业务规则示例
     */
    private void createBusinessRules() {
        // 规则6: VIP + 开发部门 -> 核心开发分组
        BasicRule vipDevRule = BasicRule.builder()
                .id("vip-developer")
                .name("VIP开发人员规则")
                .description("VIP会员且在开发部门的人员分配到核心开发分组")
                .targetGroup("core-developer")
                .conditions(Arrays.asList(
                        new MembershipCondition(true),
                        new DepartmentCondition("development")
                ))
                .priority(1)
                .weight(15.0)
                .enabled(true)
                .build();
        
        // 规则7: 高级 + VIP -> 超级VIP分组
        BasicRule seniorVipRule = BasicRule.builder()
                .id("senior-vip")
                .name("高级VIP规则")
                .description("高级VIP会员分配到超级VIP分组")
                .targetGroup("super-vip")
                .conditions(Arrays.asList(
                        new LevelCondition("senior"),
                        new MembershipCondition(true)
                ))
                .priority(1)
                .weight(20.0)
                .enabled(true)
                .build();
        
        // 规则8: 非会员 + 非开发 -> 访客分组
        BasicRule guestRule = BasicRule.builder()
                .id("guest-group")
                .name("访客分组规则")
                .description("非会员且非开发部门人员分配到访客分组")
                .targetGroup("guest")
                .conditions(Arrays.asList(
                        new MembershipCondition(false),
                        new DepartmentCondition("other")
                ))
                .priority(50)
                .weight(2.0)
                .enabled(true)
                .build();
        
        ruleManager.addRule(vipDevRule);
        ruleManager.addRule(seniorVipRule);
        ruleManager.addRule(guestRule);
    }
    
    /**
     * ApplicationRunner实现（可选的初始化方式）
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 如果通过PostConstruct初始化失败，可以在这里重试
        if (!initialized) {
            logger.info("通过ApplicationRunner重新初始化规则...");
            initializeRules();
        }
    }
    
    /**
     * 重新加载规则
     */
    public void reloadRules() {
        initialized = false;
        initializeRules();
    }
    
    /**
     * 检查是否已初始化
     */
    public boolean isInitialized() {
        return initialized;
    }
}