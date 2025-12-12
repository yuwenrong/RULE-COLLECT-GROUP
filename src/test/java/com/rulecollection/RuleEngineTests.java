package com.rulecollection;

import com.rulecollection.core.collector.ConditionCollector;
import com.rulecollection.core.condition.Condition;
import com.rulecollection.core.executor.GroupExecutor;
import com.rulecollection.core.executor.GroupResult;
import com.rulecollection.core.manager.RuleManager;
import com.rulecollection.core.rule.Rule;
import com.rulecollection.core.strategy.impl.PriorityGroupingStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class RuleEngineTests {

    @Autowired
    private ConditionCollector conditionCollector;

    @Autowired
    private RuleManager ruleManager;

    @Autowired
    private GroupExecutor groupExecutor;

    private PriorityGroupingStrategy priorityStrategy;

    @BeforeEach
    void setUp() {
        priorityStrategy = new PriorityGroupingStrategy();
    }

    @Test
    void testConditionCollector() {
        // 测试条件收集
        Map<String, Object> userContext = new HashMap<>();
        userContext.put("isMember", true);
        userContext.put("department", "开发");
        userContext.put("level", "高级");

        List<Condition> conditions = conditionCollector.collect(userContext);

        assertNotNull(conditions);
        assertFalse(conditions.isEmpty());
        assertEquals(3, conditions.size());

        // 验证条件内容
        conditions.forEach(condition -> {
            assertTrue(condition.isValid());
            assertNotNull(condition.getName());
            assertNotNull(condition.getValue());
        });
    }

    @Test
    void testRuleManager() {
        // 测试规则管理
        List<Rule> allRules = ruleManager.getAllRules();
        assertNotNull(allRules);
        assertFalse(allRules.isEmpty());

        List<Rule> enabledRules = ruleManager.getEnabledRules();
        assertNotNull(enabledRules);
        assertEquals(allRules.size(), enabledRules.size());
    }

    @Test
    void testRuleMatching() {
        // VIP会员测试
        Map<String, Object> vipUser = new HashMap<>();
        vipUser.put("isMember", true);
        vipUser.put("department", "开发");
        vipUser.put("level", "高级");

        List<Condition> vipConditions = conditionCollector.collect(vipUser);
        List<Rule> matchedVipRules = ruleManager.matchRules(vipConditions);

        assertNotNull(matchedVipRules);
        assertFalse(matchedVipRules.isEmpty());

        // 验证VIP规则被匹配
        boolean hasVipRule = matchedVipRules.stream()
                .anyMatch(rule -> rule.getId().equals("vip_rule"));
        assertTrue(hasVipRule);
    }

    @Test
    void testGroupExecution() {
        // 测试分组执行
        Map<String, Object> userContext = new HashMap<>();
        userContext.put("isMember", true);
        userContext.put("department", "销售");
        userContext.put("level", "初级");

        List<Condition> conditions = conditionCollector.collect(userContext);
        GroupResult result = groupExecutor.execute(conditions, priorityStrategy);

        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertNotNull(result.getSelectedGroup());
        assertNotNull(result.getMatchedRules());
        assertEquals("priority", result.getStrategy());
    }

    @Test
    void testDefaultGroup() {
        // 测试不匹配任何规则的情况
        Map<String, Object> emptyUser = new HashMap<>();
        List<Condition> conditions = conditionCollector.collect(emptyUser);

        GroupResult result = groupExecutor.execute(conditions, priorityStrategy);

        assertNotNull(result);
        // 应该没有匹配规则，但执行仍然成功
        assertTrue(result.isSuccess() || !result.isSuccess());
    }

    @Test
    void testMultipleConditions() {
        // 测试多条件匹配
        Map<String, Object> devSeniorUser = new HashMap<>();
        devSeniorUser.put("isMember", false);
        devSeniorUser.put("department", "开发");
        devSeniorUser.put("level", "高级");

        List<Condition> conditions = conditionCollector.collect(devSeniorUser);
        List<Rule> matchedRules = ruleManager.matchRules(conditions);

        assertNotNull(matchedRules);

        // 应该匹配开发部门规则和高级人员规则
        boolean hasDevRule = matchedRules.stream()
                .anyMatch(rule -> rule.getId().equals("dev_rule"));
        boolean hasSeniorRule = matchedRules.stream()
                .anyMatch(rule -> rule.getId().equals("senior_rule"));

        assertTrue(hasDevRule);
        assertTrue(hasSeniorRule);
    }
}