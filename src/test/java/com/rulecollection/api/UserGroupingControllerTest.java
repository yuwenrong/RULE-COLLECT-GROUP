package com.rulecollection.api;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.rulecollection.core.executor.GroupResult;
import com.rulecollection.core.rule.Rule;
import com.rulecollection.dto.UserContext;
import com.rulecollection.service.UserGroupingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 用户分组控制器测试类
 */
@WebMvcTest(UserGroupingController.class)
class UserGroupingControllerTest {
    
    @Autowired
    private MockMvc mockMvc;
    
    @MockBean
    private UserGroupingService userGroupingService;
    
    @Autowired
    private ObjectMapper objectMapper;
    
    private UserContext testUserContext;
    private GroupResult mockGroupResult;
    
    @BeforeEach
    void setUp() {
        testUserContext = new UserContext();
        testUserContext.setUserId("test-user-001");
        testUserContext.setMembership(true);
        testUserContext.setDepartment("development");
        testUserContext.setLevel("senior");
        
        mockGroupResult = new GroupResult(
                "high-priority",
                null,
                "priority",
                true,
                10L,
                null
        );
    }
    
    @Test
    void testGroupUser_Success() throws Exception {
        // Given
        when(userGroupingService.groupUser(any(UserContext.class), isNull()))
                .thenReturn(mockGroupResult);
        
        // When & Then
        mockMvc.perform(post("/api/v1/grouping/single")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserContext)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("分组成功"))
                .andExpect(jsonPath("$.data.selectedGroup").value("high-priority"))
                .andExpect(jsonPath("$.data.strategyUsed").value("priority"))
                .andExpect(jsonPath("$.data.success").value(true));
    }
    
    @Test
    void testGroupUser_WithStrategy() throws Exception {
        // Given
        when(userGroupingService.groupUser(any(UserContext.class), eq("weighted")))
                .thenReturn(mockGroupResult);
        
        // When & Then
        mockMvc.perform(post("/api/v1/grouping/single?strategy=weighted")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserContext)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.strategyUsed").value("priority"));
    }
    
    @Test
    void testGroupUser_Failure() throws Exception {
        // Given
        GroupResult failureResult = new GroupResult(
                "default",
                null,
                "priority",
                false,
                5L,
                "规则匹配失败"
        );
        when(userGroupingService.groupUser(any(UserContext.class), isNull()))
                .thenReturn(failureResult);
        
        // When & Then
        mockMvc.perform(post("/api/v1/grouping/single")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserContext)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.success").value(false))
                .andExpect(jsonPath("$.message").value("规则匹配失败"));
    }
    
    @Test
    void testGroupUserAsync() throws Exception {
        // Given
        when(userGroupingService.groupUserAsync(any(UserContext.class), isNull()))
                .thenReturn(CompletableFuture.completedFuture(mockGroupResult));
        
        // When & Then
        mockMvc.perform(post("/api/v1/grouping/async")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserContext)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.data.selectedGroup").value("high-priority"));
    }
    
    @Test
    void testBatchGroupUsers() throws Exception {
        // Given
        List<UserContext> userContexts = Arrays.asList(
                testUserContext,
                createUserContext("user-002", false, "sales", "junior")
        );
        
        List<GroupResult> results = Arrays.asList(
                new GroupResult("high-priority", null, "priority", true, 10L, null),
                new GroupResult("standard", null, "priority", true, 8L, null)
        );
        
        when(userGroupingService.batchGroupUsers(any(), isNull())).thenReturn(results);
        
        // When & Then
        mockMvc.perform(post("/api/v1/grouping/batch")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(userContexts)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("批量分组完成，成功: 2, 失败: 0"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2));
    }
    
    @Test
    void testGetMatchedRules() throws Exception {
        // Given
        List<Rule> mockRules = Arrays.asList(
                createMockRule("rule-1", "VIP规则"),
                createMockRule("rule-2", "开发规则")
        );
        
        when(userGroupingService.getMatchedRules(any(UserContext.class)))
                .thenReturn(mockRules);
        
        // When & Then
        mockMvc.perform(post("/api/v1/grouping/rules/matched")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserContext)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("找到2条匹配规则"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(2));
    }
    
    @Test
    void testPreviewGrouping() throws Exception {
        // Given
        Map<String, GroupResult> previews = Map.of(
                "priority", new GroupResult("result1", null, "priority", true, 5L, null),
                "random", new GroupResult("result2", null, "random", true, 3L, null),
                "weighted", new GroupResult("result3", null, "weighted", true, 7L, null)
        );
        
        when(userGroupingService.previewGrouping(any(UserContext.class)))
                .thenReturn(previews);
        
        // When & Then
        mockMvc.perform(post("/api/v1/grouping/preview")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(testUserContext)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("预览完成，共3种策略"))
                .andExpect(jsonPath("$.data").isMap())
                .andExpect(jsonPath("$.data.priority").exists())
                .andExpect(jsonPath("$.data.random").exists())
                .andExpect(jsonPath("$.data.weighted").exists());
    }
    
    @Test
    void testGetAvailableStrategies() throws Exception {
        // Given
        when(userGroupingService.getAvailableStrategies())
                .thenReturn(Arrays.asList("priority", "random", "weighted"));
        
        // When & Then
        mockMvc.perform(get("/api/v1/grouping/strategies"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("共3种可用策略"))
                .andExpect(jsonPath("$.data").isArray())
                .andExpect(jsonPath("$.data.length()").value(3))
                .andExpect(jsonPath("$.data[0]").value("priority"))
                .andExpect(jsonPath("$.data[1]").value("random"))
                .andExpect(jsonPath("$.data[2]").value("weighted"));
    }
    
    @Test
    void testHealth() throws Exception {
        // When & Then
        mockMvc.perform(get("/api/v1/grouping/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.success").value(true))
                .andExpect(jsonPath("$.message").value("用户分组服务运行正常"))
                .andExpect(jsonPath("$.data").value("OK"));
    }
    
    @Test
    void testGroupUser_InvalidRequestBody() throws Exception {
        // When & Then
        mockMvc.perform(post("/api/v1/grouping/single")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{invalid json}"))
                .andExpect(status().isBadRequest());
    }
    
    @Test
    void testGroupUser_ValidationError() throws Exception {
        // Given - 空的UserContext，应该触发验证错误
        UserContext emptyContext = new UserContext();
        
        // When & Then
        mockMvc.perform(post("/api/v1/grouping/single")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(emptyContext)))
                .andExpect(status().isBadRequest());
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
    
    private Rule createMockRule(String id, String name) {
        return new Rule() {
            @Override
            public String getId() { return id; }
            
            @Override
            public String getName() { return name; }
            
            @Override
            public String getDescription() { return "测试规则"; }
            
            @Override
            public String getTargetGroup() { return "test-group"; }
            
            @Override
            public List<com.rulecollection.core.condition.Condition> getConditions() {
                return List.of();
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