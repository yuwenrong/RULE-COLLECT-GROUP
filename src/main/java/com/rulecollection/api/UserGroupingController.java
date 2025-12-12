package com.rulecollection.api;

import com.rulecollection.core.executor.GroupResult;
import com.rulecollection.core.rule.Rule;
import com.rulecollection.dto.UserContext;
import com.rulecollection.service.UserGroupingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 用户分组API控制器
 * 提供用户分组相关的REST接口
 */
@RestController
@RequestMapping("/api/v1/grouping")
@CrossOrigin(origins = "*")
public class UserGroupingController {
    
    private static final Logger logger = LoggerFactory.getLogger(UserGroupingController.class);
    
    @Autowired
    private UserGroupingService userGroupingService;
    
    /**
     * 单个用户分组
     */
    @PostMapping("/single")
    public ResponseEntity<ApiResponse<GroupResult>> groupUser(
            @Valid @RequestBody UserContext userContext,
            @RequestParam(required = false) String strategy) {
        
        logger.info("收到用户分组请求，用户ID: {}, 策略: {}", userContext.getUserId(), strategy);
        
        try {
            GroupResult result = userGroupingService.groupUser(userContext, strategy);
            
            if (result.isSuccess()) {
                return ResponseEntity.ok(ApiResponse.success(result, "分组成功"));
            } else {
                return ResponseEntity.badRequest()
                        .body(ApiResponse.error(result.getErrorMessage(), "GROUPING_FAILED"));
            }
            
        } catch (Exception e) {
            logger.error("用户分组失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统错误: " + e.getMessage(), "SYSTEM_ERROR"));
        }
    }
    
    /**
     * 异步用户分组
     */
    @PostMapping("/async")
    public ResponseEntity<ApiResponse<GroupResult>> groupUserAsync(
            @Valid @RequestBody UserContext userContext,
            @RequestParam(required = false) String strategy) {
        
        logger.info("收到异步用户分组请求，用户ID: {}, 策略: {}", userContext.getUserId(), strategy);
        
        try {
            GroupResult result = userGroupingService.groupUser(userContext, strategy);
            return ResponseEntity.ok(ApiResponse.success(result, "分组成功"));
        } catch (Exception e) {
            logger.error("用户分组失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统错误: " + e.getMessage(), "SYSTEM_ERROR"));
        }
    }
    
    /**
     * 批量用户分组
     */
    @PostMapping("/batch")
    public ResponseEntity<ApiResponse<List<GroupResult>>> batchGroupUsers(
            @Valid @RequestBody List<UserContext> userContexts,
            @RequestParam(required = false) String strategy) {
        
        logger.info("收到批量用户分组请求，用户数量: {}, 策略: {}", userContexts.size(), strategy);
        
        try {
            List<GroupResult> results = userGroupingService.batchGroupUsers(userContexts, strategy);
            
            // 统计成功和失败的数量
            long successCount = results.stream().mapToLong(r -> r.isSuccess() ? 1 : 0).sum();
            long failureCount = results.size() - successCount;
            
            String message = String.format("批量分组完成，成功: %d, 失败: %d", successCount, failureCount);
            
            return ResponseEntity.ok(ApiResponse.success(results, message));
            
        } catch (Exception e) {
            logger.error("批量用户分组失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统错误: " + e.getMessage(), "SYSTEM_ERROR"));
        }
    }
    
    /**
     * 获取用户匹配的规则
     */
    @PostMapping("/rules/matched")
    public ResponseEntity<ApiResponse<List<Rule>>> getMatchedRules(
            @Valid @RequestBody UserContext userContext) {
        
        logger.info("获取匹配规则请求，用户ID: {}", userContext.getUserId());
        
        try {
            List<Rule> matchedRules = userGroupingService.getMatchedRules(userContext);
            return ResponseEntity.ok(ApiResponse.success(matchedRules, 
                    String.format("找到%d条匹配规则", matchedRules.size())));
            
        } catch (Exception e) {
            logger.error("获取匹配规则失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统错误: " + e.getMessage(), "SYSTEM_ERROR"));
        }
    }
    
    /**
     * 预览所有策略的分组结果
     */
    @PostMapping("/preview")
    public ResponseEntity<ApiResponse<Map<String, GroupResult>>> previewGrouping(
            @Valid @RequestBody UserContext userContext) {
        
        logger.info("预览分组结果请求，用户ID: {}", userContext.getUserId());
        
        try {
            Map<String, GroupResult> previews = userGroupingService.previewGrouping(userContext);
            return ResponseEntity.ok(ApiResponse.success(previews, 
                    String.format("预览完成，共%d种策略", previews.size())));
            
        } catch (Exception e) {
            logger.error("预览分组结果失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统错误: " + e.getMessage(), "SYSTEM_ERROR"));
        }
    }
    
    /**
     * 获取可用的分组策略
     */
    @GetMapping("/strategies")
    public ResponseEntity<ApiResponse<List<String>>> getAvailableStrategies() {
        
        try {
            List<String> strategies = userGroupingService.getAvailableStrategies();
            return ResponseEntity.ok(ApiResponse.success(strategies, 
                    String.format("共%d种可用策略", strategies.size())));
            
        } catch (Exception e) {
            logger.error("获取可用策略失败", e);
            return ResponseEntity.internalServerError()
                    .body(ApiResponse.error("系统错误: " + e.getMessage(), "SYSTEM_ERROR"));
        }
    }
    
    /**
     * 健康检查
     */
    @GetMapping("/health")
    public ResponseEntity<ApiResponse<String>> health() {
        return ResponseEntity.ok(ApiResponse.success("OK", "用户分组服务运行正常"));
    }
    
    /**
     * API响应包装类
     */
    public static class ApiResponse<T> {
        private boolean success;
        private String message;
        private String code;
        private T data;
        private long timestamp;
        
        public ApiResponse() {
            this.timestamp = System.currentTimeMillis();
        }
        
        public static <T> ApiResponse<T> success(T data, String message) {
            ApiResponse<T> response = new ApiResponse<>();
            response.success = true;
            response.message = message;
            response.data = data;
            return response;
        }
        
        public static <T> ApiResponse<T> error(String message, String code) {
            ApiResponse<T> response = new ApiResponse<>();
            response.success = false;
            response.message = message;
            response.code = code;
            return response;
        }
        
        // Getters and Setters
        public boolean isSuccess() { return success; }
        public void setSuccess(boolean success) { this.success = success; }
        
        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
        
        public String getCode() { return code; }
        public void setCode(String code) { this.code = code; }
        
        public T getData() { return data; }
        public void setData(T data) { this.data = data; }
        
        public long getTimestamp() { return timestamp; }
        public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    }
}