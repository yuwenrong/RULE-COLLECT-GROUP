package com.rulecollection.entity;

import javax.persistence.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * 规则实体类
 * 用于数据库持久化存储规则配置
 */
@Entity
@Table(name = "rules", indexes = {
    @Index(name = "idx_rule_id", columnList = "ruleId"),
    @Index(name = "idx_enabled", columnList = "enabled"),
    @Index(name = "idx_priority", columnList = "priority"),
    @Index(name = "idx_target_group", columnList = "targetGroup")
})
public class RuleEntity {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(name = "rule_id", nullable = false, unique = true, length = 100)
    private String ruleId;
    
    @Column(name = "name", nullable = false, length = 200)
    private String name;
    
    @Column(name = "description", length = 1000)
    private String description;
    
    @Column(name = "target_group", nullable = false, length = 100)
    private String targetGroup;
    
    @Column(name = "conditions", columnDefinition = "TEXT")
    private String conditions; // JSON格式存储条件列表
    
    @Column(name = "priority", nullable = false)
    private Integer priority = 100;
    
    @Column(name = "weight", nullable = false)
    private Double weight = 1.0;
    
    @Column(name = "enabled", nullable = false)
    private Boolean enabled = true;
    
    @Column(name = "metadata", columnDefinition = "TEXT")
    private String metadata; // JSON格式存储元数据
    
    @Column(name = "created_by", length = 100)
    private String createdBy;
    
    @Column(name = "updated_by", length = 100)
    private String updatedBy;
    
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;
    
    @Version
    private Long version; // 乐观锁版本号
    
    // 默认构造函数
    public RuleEntity() {}
    
    // 带参构造函数
    public RuleEntity(String ruleId, String name, String description, String targetGroup) {
        this.ruleId = ruleId;
        this.name = name;
        this.description = description;
        this.targetGroup = targetGroup;
    }
    
    // Getters and Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    
    public String getRuleId() { return ruleId; }
    public void setRuleId(String ruleId) { this.ruleId = ruleId; }
    
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getTargetGroup() { return targetGroup; }
    public void setTargetGroup(String targetGroup) { this.targetGroup = targetGroup; }
    
    public String getConditions() { return conditions; }
    public void setConditions(String conditions) { this.conditions = conditions; }
    
    public Integer getPriority() { return priority; }
    public void setPriority(Integer priority) { this.priority = priority; }
    
    public Double getWeight() { return weight; }
    public void setWeight(Double weight) { this.weight = weight; }
    
    public Boolean getEnabled() { return enabled; }
    public void setEnabled(Boolean enabled) { this.enabled = enabled; }
    
    public String getMetadata() { return metadata; }
    public void setMetadata(String metadata) { this.metadata = metadata; }
    
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    
    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }
    
    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
    
    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
    
    public Long getVersion() { return version; }
    public void setVersion(Long version) { this.version = version; }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        
        RuleEntity that = (RuleEntity) o;
        return ruleId != null && ruleId.equals(that.ruleId);
    }
    
    @Override
    public int hashCode() {
        return ruleId != null ? ruleId.hashCode() : 0;
    }
    
    @Override
    public String toString() {
        return "RuleEntity{" +
                "id=" + id +
                ", ruleId='" + ruleId + '\'' +
                ", name='" + name + '\'' +
                ", targetGroup='" + targetGroup + '\'' +
                ", priority=" + priority +
                ", weight=" + weight +
                ", enabled=" + enabled +
                '}';
    }
}