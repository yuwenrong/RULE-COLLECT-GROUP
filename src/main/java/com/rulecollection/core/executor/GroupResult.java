package com.rulecollection.core.executor;

import com.rulecollection.core.rule.Rule;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 分组结果
 */
public class GroupResult {
    
    private String selectedGroup;
    private List<Rule> matchedRules;
    private String strategy;
    private LocalDateTime executionTime;
    private boolean success;
    private String message;
    private long executionTimeMs;
    
    public GroupResult(String selectedGroup, List<Rule> matchedRules, String strategy) {
        this.selectedGroup = selectedGroup;
        this.matchedRules = matchedRules;
        this.strategy = strategy;
        this.executionTime = LocalDateTime.now();
        this.success = true;
    }
    
    public GroupResult(String selectedGroup, List<Rule> matchedRules, String strategy, 
                    boolean success, long executionTimeMs, String errorMessage) {
        this.selectedGroup = selectedGroup;
        this.matchedRules = matchedRules;
        this.strategy = strategy;
        this.executionTime = LocalDateTime.now();
        this.success = success;
        this.message = errorMessage;
        this.executionTimeMs = executionTimeMs;
    }
    
    public GroupResult(String message) {
        this.message = message;
        this.executionTime = LocalDateTime.now();
        this.success = false;
    }
    
    // Getters and Setters
    public String getSelectedGroup() {
        return selectedGroup;
    }
    
    public void setSelectedGroup(String selectedGroup) {
        this.selectedGroup = selectedGroup;
    }
    
    public List<Rule> getMatchedRules() {
        return matchedRules;
    }
    
    public void setMatchedRules(List<Rule> matchedRules) {
        this.matchedRules = matchedRules;
    }
    
    public String getStrategy() {
        return strategy;
    }
    
    public void setStrategy(String strategy) {
        this.strategy = strategy;
    }
    
    public LocalDateTime getExecutionTime() {
        return executionTime;
    }
    
    public void setExecutionTime(LocalDateTime executionTime) {
        this.executionTime = executionTime;
    }
    
    public boolean isSuccess() {
        return success;
    }
    
    public void setSuccess(boolean success) {
        this.success = success;
    }
    
    public String getMessage() {
        return message;
    }
    
    public void setMessage(String message) {
        this.message = message;
    }
    
    public long getExecutionTimeMs() {
        return executionTimeMs;
    }
    
    public void setExecutionTimeMs(long executionTimeMs) {
        this.executionTimeMs = executionTimeMs;
    }
    
    // 为了兼容性，添加 getStrategyUsed 方法
    public String getStrategyUsed() {
        return strategy;
    }
    
    public String getErrorMessage() {
        return message;
    }
}