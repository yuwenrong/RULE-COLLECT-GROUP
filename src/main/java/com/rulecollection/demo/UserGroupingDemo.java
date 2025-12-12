package com.rulecollection.demo;

import com.rulecollection.config.RuleInitializer;
import com.rulecollection.core.executor.GroupResult;
import com.rulecollection.dto.UserContext;
import com.rulecollection.service.UserGroupingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * 用户分组系统演示
 * 展示如何使用规则引擎进行用户分组
 */
@Component
public class UserGroupingDemo implements CommandLineRunner {
    
    private static final Logger logger = LoggerFactory.getLogger(UserGroupingDemo.class);
    
    @Autowired
    private UserGroupingService userGroupingService;
    
    @Autowired
    private RuleInitializer ruleInitializer;
    
    @Override
    public void run(String... args) throws Exception {
        logger.info("=== 用户分组系统演示开始 ===");
        
        // 等待规则初始化完成
        Thread.sleep(1000);
        
        // 演示不同类型的用户分组
        demonstrateVipUser();
        demonstrateDeveloperUser();
        demonstrateSeniorUser();
        demonstrateStandardUser();
        demonstrateBatchGrouping();
        demonstrateStrategyComparison();
        demonstrateAsyncGrouping();
        
        logger.info("=== 用户分组系统演示结束 ===");
    }
    
    /**
     * 演示VIP用户分组
     */
    private void demonstrateVipUser() {
        logger.info("\n--- 演示VIP用户分组 ---");
        
        UserContext vipUser = new UserContext();
        vipUser.setUserId("vip-user-001");
        vipUser.setMembership(true);
        vipUser.setDepartment("marketing");
        vipUser.setLevel("junior");
        
        GroupResult result = userGroupingService.groupUser(vipUser);
        logger.info("VIP用户分组结果: 用户={}, 分组={}, 策略={}, 耗时={}ms", 
                vipUser.getUserId(), result.getSelectedGroup(), result.getStrategyUsed(), 
                result.getExecutionTimeMs());
    }
    
    /**
     * 演示开发人员分组
     */
    private void demonstrateDeveloperUser() {
        logger.info("\n--- 演示开发人员分组 ---");
        
        UserContext developerUser = new UserContext();
        developerUser.setUserId("dev-user-001");
        developerUser.setMembership(false);
        developerUser.setDepartment("development");
        developerUser.setLevel("middle");
        
        GroupResult result = userGroupingService.groupUser(developerUser);
        logger.info("开发人员分组结果: 用户={}, 分组={}, 策略={}, 耗时={}ms", 
                developerUser.getUserId(), result.getSelectedGroup(), result.getStrategyUsed(), 
                result.getExecutionTimeMs());
    }
    
    /**
     * 演示高级人员分组
     */
    private void demonstrateSeniorUser() {
        logger.info("\n--- 演示高级人员分组 ---");
        
        UserContext seniorUser = new UserContext();
        seniorUser.setUserId("senior-user-001");
        seniorUser.setMembership(false);
        seniorUser.setDepartment("sales");
        seniorUser.setLevel("senior");
        
        GroupResult result = userGroupingService.groupUser(seniorUser);
        logger.info("高级人员分组结果: 用户={}, 分组={}, 策略={}, 耗时={}ms", 
                seniorUser.getUserId(), result.getSelectedGroup(), result.getStrategyUsed(), 
                result.getExecutionTimeMs());
    }
    
    /**
     * 演示普通用户分组
     */
    private void demonstrateStandardUser() {
        logger.info("\n--- 演示普通用户分组 ---");
        
        UserContext standardUser = new UserContext();
        standardUser.setUserId("standard-user-001");
        standardUser.setMembership(false);
        standardUser.setDepartment("other");
        standardUser.setLevel("junior");
        
        GroupResult result = userGroupingService.groupUser(standardUser);
        logger.info("普通用户分组结果: 用户={}, 分组={}, 策略={}, 耗时={}ms", 
                standardUser.getUserId(), result.getSelectedGroup(), result.getStrategyUsed(), 
                result.getExecutionTimeMs());
    }
    
    /**
     * 演示批量分组
     */
    private void demonstrateBatchGrouping() {
        logger.info("\n--- 演示批量用户分组 ---");
        
        List<UserContext> users = Arrays.asList(
                createUser("batch-001", true, "development", "senior"),  // VIP + 开发 + 高级
                createUser("batch-002", false, "sales", "junior"),        // 非会员 + 销售 + 初级
                createUser("batch-003", true, "marketing", "middle"),     // VIP + 市场 + 中级
                createUser("batch-004", false, "other", "senior"),        // 非会员 + 其他 + 高级
                createUser("batch-005", true, "development", "junior")    // VIP + 开发 + 初级
        );
        
        List<GroupResult> results = userGroupingService.batchGroupUsers(users);
        
        logger.info("批量分组结果统计:");
        results.forEach(result -> {
            logger.info("  用户分组成功={}, 分组={}, 策略={}, 耗时={}ms", 
                    result.isSuccess(), result.getSelectedGroup(), 
                    result.getStrategyUsed(), result.getExecutionTimeMs());
        });
    }
    
    /**
     * 演示不同策略的比较
     */
    private void demonstrateStrategyComparison() {
        logger.info("\n--- 演示策略比较 ---");
        
        UserContext testUser = createUser("strategy-test", true, "development", "senior");
        
        // 预览所有策略的结果
        Map<String, GroupResult> previews = userGroupingService.previewGrouping(testUser);
        
        logger.info("策略比较结果:");
        previews.forEach((strategy, result) -> {
            logger.info("  策略 {}: 分组={}, 成功={}, 耗时={}ms", 
                    strategy, result.getSelectedGroup(), result.isSuccess(), result.getExecutionTimeMs());
        });
    }
    
    /**
     * 演示异步分组
     */
    private void demonstrateAsyncGrouping() throws Exception {
        logger.info("\n--- 演示异步分组 ---");
        
        UserContext asyncUser = createUser("async-user", true, "development", "middle");
        
        // 异步执行分组
        userGroupingService.groupUserAsync(asyncUser)
                .thenAccept(result -> {
                    logger.info("异步分组完成: 用户={}, 分组={}, 策略={}, 耗时={}ms", 
                            asyncUser.getUserId(), result.getSelectedGroup(), 
                            result.getStrategyUsed(), result.getExecutionTimeMs());
                })
                .exceptionally(throwable -> {
                    logger.error("异步分组失败", throwable);
                    return null;
                })
                .get(); // 等待异步完成
    }
    
    /**
     * 创建测试用户
     */
    private UserContext createUser(String userId, boolean membership, 
                                 String department, String level) {
        UserContext user = new UserContext();
        user.setUserId(userId);
        user.setMembership(membership);
        user.setDepartment(department);
        user.setLevel(level);
        return user;
    }
}