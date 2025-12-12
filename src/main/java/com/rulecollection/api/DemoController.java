package com.rulecollection.api;

import com.rulecollection.dto.UserContext;
import com.rulecollection.core.condition.Condition;
import com.rulecollection.core.collector.ConditionCollector;
import com.rulecollection.core.executor.GroupExecutor;
import com.rulecollection.core.executor.GroupResult;
import com.rulecollection.core.manager.RuleManager;
import com.rulecollection.core.rule.Rule;
import com.rulecollection.core.strategy.GroupingStrategy;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 演示控制器
 */
@RestController
@RequestMapping("/api/demo")
@CrossOrigin(origins = "*")
public class DemoController {

    @Autowired
    private ConditionCollector conditionCollector;

    @Autowired
    private RuleManager ruleManager;

    @Autowired
    private GroupExecutor groupExecutor;

    @Autowired
    @Qualifier("priorityGroupingStrategy")
    private GroupingStrategy priorityStrategy;

    @Autowired
    @Qualifier("randomGroupingStrategy")
    private GroupingStrategy randomStrategy;

    @Autowired
    @Qualifier("weightedGroupingStrategy")
    private GroupingStrategy weightedStrategy;

    /**
     * 演示不同的用户分组
     */
    @PostMapping("/group")
    public ResponseEntity<Map<String, Object>> demoGrouping(@RequestBody UserContext userContext) {
        Map<String, Object> result = new HashMap<>();
        
        try {
            // 转换为Map
            Map<String, Object> userMap = new HashMap<>();
            userMap.put("isMember", userContext.getIsMember());
            userMap.put("department", userContext.getDepartment());
            userMap.put("level", userContext.getLevel());
            
            // 收集条件
            List<Condition> conditions = conditionCollector.collect(userMap);
            result.put("conditions", conditions);
            
            // 匹配规则
            List<Rule> matchedRules = ruleManager.matchRules(conditions);
            result.put("matchedRules", matchedRules);
            
            // 使用不同策略执行分组
            GroupResult priorityResult = groupExecutor.execute(conditions, priorityStrategy);
            GroupResult randomResult = groupExecutor.execute(conditions, randomStrategy);
            GroupResult weightedResult = groupExecutor.execute(conditions, weightedStrategy);
            
            result.put("priorityResult", priorityResult);
            result.put("randomResult", randomResult);
            result.put("weightedResult", weightedResult);
            
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            result.put("error", e.getMessage());
            return ResponseEntity.badRequest().body(result);
        }
    }

    /**
     * 预定义的用户场景
     */
    @GetMapping("/scenarios")
    public ResponseEntity<Map<String, UserContext>> getScenarios() {
        Map<String, UserContext> scenarios = new HashMap<>();
        
        // VIP会员 + 开发部门 + 高级
        scenarios.put("vip_dev_senior", new UserContext("001", "张三", true, "开发", "高级"));
        
        // 普通会员 + 销售部门 + 初级
        scenarios.put("normal_sales_junior", new UserContext("002", "李四", false, "销售", "初级"));
        
        // VIP会员 + 产品部门 + 中级
        scenarios.put("vip_product_middle", new UserContext("003", "王五", true, "产品", "中级"));
        
        // 非会员 + 开发部门 + 中级
        scenarios.put("nonmember_dev_middle", new UserContext("004", "赵六", false, "开发", "中级"));
        
        // VIP会员 + 运营部门 + 高级
        scenarios.put("vip_ops_senior", new UserContext("005", "钱七", true, "运营", "高级"));
        
        return ResponseEntity.ok(scenarios);
    }

    /**
     * 执行预定义场景
     */
    @PostMapping("/scenarios/{scenarioName}")
    public ResponseEntity<Map<String, Object>> executeScenario(@PathVariable String scenarioName) {
        ResponseEntity<Map<String, UserContext>> scenariosResponse = getScenarios();
        UserContext userContext = scenariosResponse.getBody().get(scenarioName);
        
        if (userContext == null) {
            return ResponseEntity.notFound().build();
        }
        
        return demoGrouping(userContext);
    }

    /**
     * 获取系统状态
     */
    @GetMapping("/status")
    public ResponseEntity<Map<String, Object>> getSystemStatus() {
        Map<String, Object> status = new HashMap<>();
        
        status.put("totalRules", ruleManager.getAllRules().size());
        status.put("enabledRules", ruleManager.getEnabledRules().size());
        status.put("supportedConditionTypes", conditionCollector.getSupportedTypes());
        status.put("defaultGroup", groupExecutor.getDefaultGroup());
        
        return ResponseEntity.ok(status);
    }
}