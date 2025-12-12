package com.rulecollection.service;

import com.rulecollection.core.condition.impl.DepartmentCondition;
import com.rulecollection.core.condition.impl.LevelCondition;
import com.rulecollection.core.condition.impl.MembershipCondition;
import com.rulecollection.core.executor.GroupExecutor;
import com.rulecollection.core.executor.GroupResult;
import com.rulecollection.core.manager.RuleManager;
import com.rulecollection.core.strategy.GroupingStrategy;
import com.rulecollection.core.strategy.impl.PriorityGroupingStrategy;
import com.rulecollection.core.strategy.impl.RandomGroupingStrategy;
import com.rulecollection.core.strategy.impl.WeightedGroupingStrategy;
import com.rulecollection.dto.UserContext;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 用户分组服务测试类
 */
@ExtendWith(MockitoExtension.class)
class UserGroupingServiceTest {
    
    @Mock
    private RuleManager ruleManager;
    
    @Mock
    private GroupExecutor groupExecutor;
    
    @Mock
    private GroupingStrategy defaultStrategy;
    
    @InjectMocks
    private UserGroupingService userGroupingService;
    
    private UserContext testUserContext;
    private GroupResult mockGroupResult;
    
    @BeforeEach
    void setUp() {
        // 初始化测试数据
        testUserContext = new UserContext();
        testUserContext.setUserId("test-user-001");
        testUserContext.setMembership(true);
        testUserContext.setDepartment("development");
        testUserContext.setLevel("senior");
        
        // 模拟分组结果
        mockGroupResult = new GroupResult(
                "high-priority",
                null,
                "priority",
                true,
                10L,
                null
        );
        
        // 注册测试策略
        ReflectionTestUtils.setField(userGroupingService, "strategyCache", 
                Map.of(
                        "priority", new PriorityGroupingStrategy(),
                        "random", new RandomGroupingStrategy(),
                        "weighted", new WeightedGroupingStrategy()
                ));
    }
    
    @Test
    void testGroupUser_Success() {
        // Given
        when(groupExecutor.execute(any(), any())).thenReturn(mockGroupResult);
        
        // When
        GroupResult result = userGroupingService.groupUser(testUserContext);
        
        // Then
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("high-priority", result.getSelectedGroup());
        assertEquals("priority", result.getStrategyUsed());
        
        verify(groupExecutor).execute(any(), eq(defaultStrategy));
    }
    
    @Test
    void testGroupUser_WithSpecificStrategy() {
        // Given
        GroupResult weightedResult = new GroupResult(
                "expert",
                null,
                "weighted",
                true,
                15L,
                null
        );
        when(groupExecutor.execute(any(), any())).thenReturn(weightedResult);
        
        // When
        GroupResult result = userGroupingService.groupUser(testUserContext, "weighted");
        
        // Then
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("expert", result.getSelectedGroup());
        assertEquals("weighted", result.getStrategyUsed());
    }
    
    @Test
    void testGroupUser_ExecutionFailure() {
        // Given
        when(groupExecutor.execute(any(), any()))
                .thenThrow(new RuntimeException("规则执行失败"));
        
        // When
        GroupResult result = userGroupingService.groupUser(testUserContext);
        
        // Then
        assertNotNull(result);
        assertFalse(result.isSuccess());
        assertTrue(result.getErrorMessage().contains("分组执行失败"));
    }
    
    @Test
    void testGroupUserAsync() throws Exception {
        // Given
        when(groupExecutor.execute(any(), any())).thenReturn(mockGroupResult);
        
        // When
        CompletableFuture<GroupResult> future = userGroupingService.groupUserAsync(testUserContext);
        GroupResult result = future.get();
        
        // Then
        assertNotNull(result);
        assertTrue(result.isSuccess());
        assertEquals("high-priority", result.getSelectedGroup());
    }
    
    @Test
    void testBatchGroupUsers() {
        // Given
        List<UserContext> userContexts = Arrays.asList(
                testUserContext,
                createUserContext("user-002", false, "sales", "junior"),
                createUserContext("user-003", true, "marketing", "senior")
        );
        
        GroupResult result1 = new GroupResult("high-priority", null, "priority", true, 10L, null);
        GroupResult result2 = new GroupResult("standard", null, "priority", true, 8L, null);
        GroupResult result3 = new GroupResult("expert", null, "priority", true, 12L, null);
        
        when(groupExecutor.execute(any(), any()))
                .thenReturn(result1)
                .thenReturn(result2)
                .thenReturn(result3);
        
        // When
        List<GroupResult> results = userGroupingService.batchGroupUsers(userContexts);
        
        // Then
        assertNotNull(results);
        assertEquals(3, results.size());
        assertTrue(results.stream().allMatch(GroupResult::isSuccess));
        
        assertEquals("high-priority", results.get(0).getSelectedGroup());
        assertEquals("standard", results.get(1).getSelectedGroup());
        assertEquals("expert", results.get(2).getSelectedGroup());
    }
    
    @Test
    void testGetMatchedRules() {
        // Given
        List<com.rulecollection.core.rule.Rule> mockRules = Arrays.asList(
                createMockRule("rule-1", "VIP规则", "vip"),
                createMockRule("rule-2", "开发规则", "development")
        );
        
        when(ruleManager.matchRules(any())).thenReturn(mockRules);
        
        // When
        List<com.rulecollection.core.rule.Rule> matchedRules = 
                userGroupingService.getMatchedRules(testUserContext);
        
        // Then
        assertNotNull(matchedRules);
        assertEquals(2, matchedRules.size());
        assertEquals("VIP规则", matchedRules.get(0).getName());
        assertEquals("开发规则", matchedRules.get(1).getName());
    }
    
    @Test
    void testPreviewGrouping() {
        // Given
        List<com.rulecollection.core.rule.Rule> mockRules = Arrays.asList(
                createMockRule("rule-1", "测试规则", "test")
        );
        
        when(ruleManager.matchRules(any())).thenReturn(mockRules);
        when(groupExecutor.execute(any(), any()))
                .thenReturn(new GroupResult("result1", null, "priority", true, 5L, null))
                .thenReturn(new GroupResult("result2", null, "random", true, 3L, null))
                .thenReturn(new GroupResult("result3", null, "weighted", true, 7L, null));
        
        // When
        Map<String, GroupResult> previews = userGroupingService.previewGrouping(testUserContext);
        
        // Then
        assertNotNull(previews);
        assertEquals(3, previews.size());
        assertTrue(previews.containsKey("priority"));
        assertTrue(previews.containsKey("random"));
        assertTrue(previews.containsKey("weighted"));
    }
    
    @Test
    void testRegisterStrategy() {
        // Given
        GroupingStrategy customStrategy = new GroupingStrategy() {
            @Override
            public String getName() {
                return "custom";
            }
            
            @Override
            public String getDescription() {
                return "自定义策略";
            }
            
            @Override
            public String selectGroup(List<com.rulecollection.core.rule.Rule> matchedRules) {
                return "custom-group";
            }
            
            @Override
            public boolean isApplicable(List<com.rulecollection.core.rule.Rule> rules) {
                return true;
            }
        };
        
        // When
        userGroupingService.registerStrategy(customStrategy);
        
        // Then
        List<String> strategies = userGroupingService.getAvailableStrategies();
        assertTrue(strategies.contains("custom"));
    }
    
    @Test
    void testGetAvailableStrategies() {
        // When
        List<String> strategies = userGroupingService.getAvailableStrategies();
        
        // Then
        assertNotNull(strategies);
        assertFalse(strategies.isEmpty());
        assertTrue(strategies.contains("priority"));
        assertTrue(strategies.contains("random"));
        assertTrue(strategies.contains("weighted"));
    }
    
    @Test
    void testGroupUserWithUnknownStrategy() {
        // Given
        when(groupExecutor.execute(any(), any())).thenReturn(mockGroupResult);
        
        // When
        GroupResult result = userGroupingService.groupUser(testUserContext, "unknown-strategy");
        
        // Then
        assertNotNull(result);
        assertTrue(result.isSuccess());
        verify(groupExecutor).execute(any(), eq(defaultStrategy));
    }
    
    // 辅助方法
    private UserContext createUserContext(String userId, boolean membership, 
                                        String department, String level) {
        UserContext context = new UserContext();
        context.setUserId(userId);
        context.setMembership(membership);
        context.setDepartment(department);
        context.setLevel(level);
        return context;
    }
    
    private com.rulecollection.core.rule.Rule createMockRule(String id, String name, String targetGroup) {
        return new com.rulecollection.core.rule.Rule() {
            @Override
            public String getId() { return id; }
            
            @Override
            public String getName() { return name; }
            
            @Override
            public String getDescription() { return "测试规则"; }
            
            @Override
            public String getTargetGroup() { return targetGroup; }
            
            @Override
            public List<com.rulecollection.core.condition.Condition> getConditions() {
                return Arrays.asList(new MembershipCondition(true));
            }
            
            @Override
            public int getPriority() { return 1; }
            
            @Override
            public double getWeight() { return 1.0; }
            
            @Override
            public boolean isEnabled() { return true; }
            
            @Override
            public boolean matches(List<com.rulecollection.core.condition.Condition> conditions) {
                return true;
            }
            
            @Override
            public Map<String, Object> getMetadata() { return Map.of(); }
        };
    }
}