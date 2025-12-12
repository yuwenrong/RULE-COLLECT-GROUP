package com.rulecollection.api;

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

import java.util.List;
import java.util.Map;

/**
 * 规则管理REST API
 */
@RestController
@RequestMapping("/api/rules")
@CrossOrigin(origins = "*")
public class RuleController {
    
    @Autowired
    private RuleManager ruleManager;
    
    @Autowired
    private ConditionCollector conditionCollector;
    
    @Autowired
    private GroupExecutor groupExecutor;
    
    @Autowired
    @Qualifier("priorityGroupingStrategy")
    private GroupingStrategy defaultStrategy;
    
    /**
     * 获取所有规则
     */
    @GetMapping
    public ResponseEntity<List<Rule>> getAllRules() {
        return ResponseEntity.ok(ruleManager.getAllRules());
    }
    
    /**
     * 根据ID获取规则
     */
    @GetMapping("/{ruleId}")
    public ResponseEntity<Rule> getRule(@PathVariable String ruleId) {
        Rule rule = ruleManager.getRule(ruleId);
        return rule != null ? ResponseEntity.ok(rule) : ResponseEntity.notFound().build();
    }
    
    /**
     * 添加规则
     */
    @PostMapping
    public ResponseEntity<String> addRule(@RequestBody Rule rule) {
        try {
            ruleManager.addRule(rule);
            return ResponseEntity.ok("Rule added successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to add rule: " + e.getMessage());
        }
    }
    
    /**
     * 更新规则
     */
    @PutMapping("/{ruleId}")
    public ResponseEntity<String> updateRule(@PathVariable String ruleId, @RequestBody Rule rule) {
        try {
            if (!ruleId.equals(rule.getId())) {
                return ResponseEntity.badRequest().body("Rule ID mismatch");
            }
            ruleManager.updateRule(rule);
            return ResponseEntity.ok("Rule updated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to update rule: " + e.getMessage());
        }
    }
    
    /**
     * 删除规则
     */
    @DeleteMapping("/{ruleId}")
    public ResponseEntity<String> deleteRule(@PathVariable String ruleId) {
        try {
            ruleManager.removeRule(ruleId);
            return ResponseEntity.ok("Rule deleted successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to delete rule: " + e.getMessage());
        }
    }
    
    /**
     * 启用/禁用规则
     */
    @PatchMapping("/{ruleId}/enabled")
    public ResponseEntity<String> enableRule(@PathVariable String ruleId, @RequestParam boolean enabled) {
        try {
            ruleManager.enableRule(ruleId, enabled);
            return ResponseEntity.ok("Rule status updated successfully");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Failed to update rule status: " + e.getMessage());
        }
    }
    
    /**
     * 执行分组
     */
    @PostMapping("/execute")
    public ResponseEntity<GroupResult> executeGroup(
            @RequestBody Map<String, Object> userContext,
            @RequestParam(defaultValue = "priority") String strategy) {
        try {
            // 收集条件
            List<Condition> conditions = conditionCollector.collect(userContext);
            
            // 根据策略名称选择分组策略
            GroupingStrategy selectedStrategy = getStrategyByName(strategy);
            if (selectedStrategy == null) {
                selectedStrategy = defaultStrategy;
            }
            
            // 执行分组
            GroupResult result = groupExecutor.execute(conditions, selectedStrategy);
            return ResponseEntity.ok(result);
            
        } catch (Exception e) {
            GroupResult errorResult = new GroupResult("Execution error: " + e.getMessage());
            return ResponseEntity.badRequest().body(errorResult);
        }
    }
    
    /**
     * 获取用户条件
     */
    @PostMapping("/conditions")
    public ResponseEntity<List<Condition>> getConditions(@RequestBody Map<String, Object> userContext) {
        try {
            List<Condition> conditions = conditionCollector.collect(userContext);
            return ResponseEntity.ok(conditions);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 匹配规则
     */
    @PostMapping("/match")
    public ResponseEntity<List<Rule>> matchRules(@RequestBody Map<String, Object> userContext) {
        try {
            List<Condition> conditions = conditionCollector.collect(userContext);
            List<Rule> matchedRules = ruleManager.matchRules(conditions);
            return ResponseEntity.ok(matchedRules);
        } catch (Exception e) {
            return ResponseEntity.badRequest().build();
        }
    }
    
    /**
     * 获取支持的条件类型
     */
    @GetMapping("/conditions/types")
    public ResponseEntity<List<String>> getSupportedConditionTypes() {
        return ResponseEntity.ok(conditionCollector.getSupportedTypes());
    }
    
    private GroupingStrategy getStrategyByName(String strategyName) {
        // 这里可以通过Spring容器获取对应的策略
        // 简化实现，直接返回默认策略
        switch (strategyName.toLowerCase()) {
            case "random":
                return getBean("randomGroupingStrategy", GroupingStrategy.class);
            case "weighted":
                return getBean("weightedGroupingStrategy", GroupingStrategy.class);
            case "priority":
            default:
                return defaultStrategy;
        }
    }
    
    @SuppressWarnings("unchecked")
    private <T> T getBean(String beanName, Class<T> clazz) {
        try {
            // 这里需要Spring的ApplicationContext来获取Bean
            // 简化实现，实际应该注入ApplicationContext
            return null;
        } catch (Exception e) {
            return null;
        }
    }
}