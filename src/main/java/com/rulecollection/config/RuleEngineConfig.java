package com.rulecollection.config;

import com.rulecollection.core.collector.ConditionCollector;
import com.rulecollection.core.collector.impl.UserAttributeProvider;
import com.rulecollection.core.executor.GroupExecutor;
import com.rulecollection.core.manager.RuleManager;
import com.rulecollection.core.rule.Rule;
import com.rulecollection.core.rule.impl.BasicRule;
import com.rulecollection.core.strategy.GroupingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Arrays;

/**
 * 规则引擎配置类
 */
@Configuration
public class RuleEngineConfig implements ApplicationRunner {

    @Value("${rule-engine.default-group:default}")
    private String defaultGroup;

    @Autowired
    private RuleManager ruleManager;

    @Autowired
    private ConditionCollector conditionCollector;

    @Autowired
    private GroupExecutor groupExecutor;



    /**
     * 配置默认分组
     */
    public void configureDefaultGroup() {
        groupExecutor.setDefaultGroup(defaultGroup);
    }

    /**
     * 应用启动后初始化一些示例规则
     */
    @Override
    public void run(ApplicationArguments args) throws Exception {
        // 添加默认的条件提供者
        //conditionCollector.addProvider(userAttributeProvider());

        // 初始化一些示例规则
        initializeSampleRules();
    }

    private void initializeSampleRules() {
        // 规则1: VIP会员 -> VIP分组
        Rule vipRule = BasicRule.builder()
                .id("vip_rule")
                .name("VIP会员规则")
                .targetGroup("vip_group")
                .description("VIP会员分配到VIP分组")
                .priority(1)
                .weight(2.0)
                .conditions(Arrays.asList(new com.rulecollection.core.condition.impl.MembershipCondition(true)))
                .enabled(true)
                .build();

        // 规则2: 开发部门 -> 开发分组  
        Rule devRule = BasicRule.builder()
                .id("dev_rule")
                .name("开发部门规则")
                .targetGroup("dev_group")
                .description("开发部门人员分配到开发分组")
                .priority(2)
                .weight(1.5)
                .conditions(Arrays.asList(new com.rulecollection.core.condition.impl.DepartmentCondition("开发")))
                .enabled(true)
                .build();

        // 规则3: 高级人员 -> 高级分组
        Rule seniorRule = BasicRule.builder()
                .id("senior_rule")
                .name("高级人员规则")
                .targetGroup("senior_group")
                .description("高级人员分配到高级分组")
                .priority(3)
                .weight(1.8)
                .conditions(Arrays.asList(new com.rulecollection.core.condition.impl.LevelCondition("高级")))
                .enabled(true)
                .build();

        // 规则4: 普通会员 -> 普通分组
        Rule normalRule = BasicRule.builder()
                .id("normal_rule")
                .name("普通会员规则")
                .targetGroup("normal_group")
                .description("普通会员分配到普通分组")
                .priority(10)
                .weight(1.0)
                .conditions(Arrays.asList(new com.rulecollection.core.condition.impl.MembershipCondition(false)))
                .enabled(true)
                .build();

        // 添加规则到管理器
        ruleManager.addRule(vipRule);
        ruleManager.addRule(devRule);
        ruleManager.addRule(seniorRule);
        ruleManager.addRule(normalRule);

        System.out.println("=== 规则引擎初始化完成 ===");
        System.out.println("已加载规则数量: " + ruleManager.getAllRules().size());
    }
}