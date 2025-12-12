package com.rulecollection.service;

import com.rulecollection.core.condition.Condition;
import com.rulecollection.core.executor.GroupExecutor;
import com.rulecollection.core.executor.GroupResult;
import com.rulecollection.core.manager.RuleManager;
import com.rulecollection.core.strategy.GroupingStrategy;
import com.rulecollection.dto.UserContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 用户分组服务
 * 整合条件收集、规则匹配和分组执行的完整流程
 */
@Service
public class UserGroupingService {
    
    private static final Logger logger = LoggerFactory.getLogger(UserGroupingService.class);
    
    @Autowired
    private RuleManager ruleManager;
    
    @Autowired
    private GroupExecutor groupExecutor;
    
    @Autowired
    private GroupingStrategy defaultStrategy;
    
    // 策略缓存，提高性能
    private final Map<String, GroupingStrategy> strategyCache = new ConcurrentHashMap<>();
    
    /**
     * 根据用户上下文执行分组
     * @param userContext 用户上下文
     * @return 分组结果
     */
    public GroupResult groupUser(UserContext userContext) {
        return groupUser(userContext, null);
    }
    
    /**
     * 根据用户上下文和指定策略执行分组
     * @param userContext 用户上下文
     * @param strategyName 分组策略名称，为null时使用默认策略
     * @return 分组结果
     */
    public GroupResult groupUser(UserContext userContext, String strategyName) {
        long startTime = System.currentTimeMillis();
        
        try {
            logger.info("开始用户分组，用户ID: {}, 策略: {}", userContext.getUserId(), strategyName);
            
            // 1. 收集条件
            List<Condition> conditions = collectConditions(userContext);
            logger.debug("收集到{}个条件: {}", conditions.size(), conditions);
            
            // 2. 获取分组策略
            GroupingStrategy strategy = getStrategy(strategyName);
            logger.info("使用分组策略: {}", strategy.getName());
            
            // 3. 执行分组
            GroupResult result = groupExecutor.execute(conditions, strategy);
            
            long executionTime = System.currentTimeMillis() - startTime;
            logger.info("用户分组完成，用户ID: {}, 分组: {}, 耗时: {}ms", 
                    userContext.getUserId(), result.getSelectedGroup(), executionTime);
            
            return result;
            
        } catch (Exception e) {
            long executionTime = System.currentTimeMillis() - startTime;
            logger.error("用户分组失败，用户ID: {}, 耗时: {}ms", userContext.getUserId(), executionTime, e);
            
            return new GroupResult(
                    groupExecutor.getDefaultGroup(),
                    null,
                    strategyName != null ? strategyName : defaultStrategy.getName(),
                    false,
                    executionTime,
                    "分组执行失败: " + e.getMessage()
            );
        }
    }
    
    /**
     * 异步执行用户分组
     * @param userContext 用户上下文
     * @return CompletableFuture包装的分组结果
     */
    public CompletableFuture<GroupResult> groupUserAsync(UserContext userContext) {
        return groupUserAsync(userContext, null);
    }
    
    /**
     * 异步执行用户分组
     * @param userContext 用户上下文
     * @param strategyName 分组策略名称
     * @return CompletableFuture包装的分组结果
     */
    public CompletableFuture<GroupResult> groupUserAsync(UserContext userContext, String strategyName) {
        return CompletableFuture.supplyAsync(() -> groupUser(userContext, strategyName));
    }
    
    /**
     * 批量用户分组
     * @param userContexts 用户上下文列表
     * @return 分组结果列表
     */
    public List<GroupResult> batchGroupUsers(List<UserContext> userContexts) {
        return batchGroupUsers(userContexts, null);
    }
    
    /**
     * 批量用户分组
     * @param userContexts 用户上下文列表
     * @param strategyName 分组策略名称
     * @return 分组结果列表
     */
    public List<GroupResult> batchGroupUsers(List<UserContext> userContexts, String strategyName) {
        logger.info("开始批量用户分组，用户数量: {}, 策略: {}", userContexts.size(), strategyName);
        
        return userContexts.parallelStream()
                .map(userContext -> groupUser(userContext, strategyName))
                .collect(java.util.stream.Collectors.toList());
    }
    
    /**
     * 获取用户匹配的规则
     * @param userContext 用户上下文
     * @return 匹配的规则列表
     */
    public List<com.rulecollection.core.rule.Rule> getMatchedRules(UserContext userContext) {
        List<Condition> conditions = collectConditions(userContext);
        return ruleManager.matchRules(conditions);
    }
    
    /**
     * 预览分组结果（不实际执行）
     * @param userContext 用户上下文
     * @return 所有策略的分组预览
     */
    public Map<String, GroupResult> previewGrouping(UserContext userContext) {
        List<Condition> conditions = collectConditions(userContext);
        List<com.rulecollection.core.rule.Rule> matchedRules = ruleManager.matchRules(conditions);
        
        Map<String, GroupResult> previews = new ConcurrentHashMap<>();
        
        // 并行执行所有策略
        strategyCache.values().parallelStream().forEach(strategy -> {
            try {
                GroupResult result = groupExecutor.execute(conditions, strategy);
                previews.put(strategy.getName(), result);
            } catch (Exception e) {
                logger.warn("预览策略 {} 时出错: {}", strategy.getName(), e.getMessage());
            }
        });
        
        return previews;
    }
    
    /**
     * 收集用户条件
     * @param userContext 用户上下文
     * @return 条件列表
     */
    private List<Condition> collectConditions(UserContext userContext) {
        // 这里可以集成现有的条件收集器，或者直接从用户上下文中提取
        return userContext.extractConditions();
    }
    
    /**
     * 获取分组策略
     * @param strategyName 策略名称
     * @return 分组策略
     */
    private GroupingStrategy getStrategy(String strategyName) {
        if (strategyName == null || strategyName.trim().isEmpty()) {
            return defaultStrategy;
        }
        
        return strategyCache.computeIfAbsent(strategyName, name -> {
            // 这里可以通过Spring上下文获取指定的策略Bean
            // 目前先返回默认策略
            logger.warn("未找到策略 {}，使用默认策略", name);
            return defaultStrategy;
        });
    }
    
    /**
     * 注册分组策略
     * @param strategy 分组策略
     */
    public void registerStrategy(GroupingStrategy strategy) {
        strategyCache.put(strategy.getName(), strategy);
        logger.info("注册分组策略: {}", strategy.getName());
    }
    
    /**
     * 获取可用的分组策略列表
     * @return 策略名称列表
     */
    public List<String> getAvailableStrategies() {
        return List.copyOf(strategyCache.keySet());
    }
}