package com.rulecollection.entity;

import javax.persistence.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

/**
 * 分组历史记录实体
 * 记录用户分组的历史信息，用于审计和分析
 */
@Entity
@Table(name = "grouping_history", indexes = {
    @Index(name = "idx_user_id", columnList = "userId"),
    @Index(name = "idx_selected_group", columnList = "selectedGroup"),
    @Index(name = "idx_strategy_used", columnList = "strategyUsed"),
    @Index(name = "idx_execution_time", columnList = "executionTime"),
    @Index(name = "idx_created_at", columnList = "createdAt")
})
public class GroupingHistoryEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "user_id", nullable = false, length = 100)
    private String userId;
    
    @Column(name = "user_context", columnDefinition = "TEXT")
    private String userContext; // JSON格式存储用户上下文
    
    @Column(name = "selected_group", nullable = false, length = 100)
    private String selectedGroup;
    
    @Column(name = "matched_rules", columnDefinition = "TEXT")
    private String matchedRules; // JSON格式存储匹配的规则列表
    
    @Column(name = "strategy_used", nullable = false, length = 100)
    private String strategyUsed;
    
    @Column(name = "execution_time_ms", nullable = false)
    private Long executionTimeMs;
    
    @Column(name = "success", nullable = false)
    private Boolean success;
    
    @Column(name = "error_message", length = 1000)
    private String errorMessage;
    
    @Column(name = "client_ip", length = 50)
    private String clientIp;
    
    @Column(name = "user_agent", length = 500)
    private String userAgent;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    // 默认构造函数
    public GroupingHistoryEntity() {}
    
    // 带参构造函数
    public GroupingHistoryEntity(String userId, String selectedGroup, String strategyUsed, 
                               Long executionTimeMs, Boolean success) {
        this.userId = userId;
        this.selectedGroup = selectedGroup;
        this.strategyUsed = strategyUsed;
        this.executionTimeMs = executionTimeMs;
        this.success = success;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getUserContext() { return userContext; }
    public void setUserContext(String userContext) { this.userContext = userContext; }
    
    public String getSelectedGroup() { return selectedGroup; }
    public void setSelectedGroup(String selectedGroup) { this.selectedGroup = selectedGroup; }
    
    public String getMatchedRules() { return matchedRules; }
    public void setMatchedRules(String matchedRules) { this.matchedRules = matchedRules; }
    
    public String getStrategyUsed() { return strategyUsed; }
    public void setStrategyUsed(String strategyUsed) { this.strategyUsed = strategyUsed; }
    
    public Long getExecutionTimeMs() { return executionTimeMs; }
    public void setExecutionTimeMs(Long executionTimeMs) { this.executionTimeMs = executionTimeMs; }
    
    public Boolean getSuccess() { return success; }
    public void setSuccess(Boolean success) { this.success = success; }
    
    public String getErrorMessage() { return errorMessage; }
    public void setErrorMessage(String errorMessage) { this.errorMessage = errorMessage; }
    
    public String getClientIp() { return clientIp; }
    public void setClientIp(String clientIp) { this.clientIp = clientIp; }
    
    public String getUserAgent() { return userAgent; }
    public void setUserAgent(String userAgent) { this.userAgent = userAgent; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        GroupingHistoryEntity that = (GroupingHistoryEntity) o;
        return id != null && id.equals(that.id);
    }
    
    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : 0;
    }
    
    @Override
    public String toString() {
        return "GroupingHistoryEntity{" +
                "id=" + id +
                ", userId='" + userId + '\'' +
                ", selectedGroup='" + selectedGroup + '\'' +
                ", strategyUsed='" + strategyUsed + '\'' +
                ", executionTimeMs=" + executionTimeMs +
                ", success=" + success +
                ", createdAt=" + createdAt +
                '}';
    }
}