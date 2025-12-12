package com.rulecollection.repository;

import com.rulecollection.entity.RuleEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 规则数据访问层接口
 */
@Repository
public interface RuleRepository extends JpaRepository<RuleEntity, Long> {
    
    /**
     * 根据规则ID查找规则
     */
    Optional<RuleEntity> findByRuleId(String ruleId);
    
    /**
     * 检查规则ID是否存在
     */
    boolean existsByRuleId(String ruleId);
    
    /**
     * 查找所有启用的规则
     */
    List<RuleEntity> findByEnabledTrue();
    
    /**
     * 查找所有禁用的规则
     */
    List<RuleEntity> findByEnabledFalse();
    
    /**
     * 根据目标分组查找规则
     */
    List<RuleEntity> findByTargetGroup(String targetGroup);
    
    /**
     * 根据优先级范围查找规则
     */
    List<RuleEntity> findByPriorityBetween(Integer minPriority, Integer maxPriority);
    
    /**
     * 根据权重范围查找规则
     */
    List<RuleEntity> findByWeightBetween(Double minWeight, Double maxWeight);
    
    /**
     * 根据创建者查找规则
     */
    List<RuleEntity> findByCreatedBy(String createdBy);
    
    /**
     * 模糊搜索规则（按名称或描述）
     */
    @Query("SELECT r FROM RuleEntity r WHERE " +
           "LOWER(r.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(r.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<RuleEntity> searchRules(@Param("keyword") String keyword, Pageable pageable);
    
    /**
     * 查找指定优先级以下的启用规则
     */
    List<RuleEntity> findByEnabledTrueAndPriorityLessThanOrderByPriorityAsc(Integer priority);
    
    /**
     * 查找指定权重以上的启用规则
     */
    List<RuleEntity> findByEnabledTrueAndWeightGreaterThanOrderByWeightDesc(Double weight);
    
    /**
     * 批量更新规则启用状态
     */
    @Modifying
    @Query("UPDATE RuleEntity r SET r.enabled = :enabled, r.updatedBy = :updatedBy WHERE r.ruleId IN :ruleIds")
    int batchUpdateEnabled(@Param("ruleIds") List<String> ruleIds, 
                          @Param("enabled") Boolean enabled, 
                          @Param("updatedBy") String updatedBy);
    
    /**
     * 统计各目标分组的规则数量
     */
    @Query("SELECT r.targetGroup, COUNT(r) FROM RuleEntity r GROUP BY r.targetGroup")
    List<Object[]> countByTargetGroup();
    
    /**
     * 统计启用和禁用的规则数量
     */
    @Query("SELECT r.enabled, COUNT(r) FROM RuleEntity r GROUP BY r.enabled")
    List<Object[]> countByEnabled();
    
    /**
     * 查找最近创建的规则
     */
    List<RuleEntity> findTop10ByOrderByCreatedAtDesc();
    
    /**
     * 查找最近更新的规则
     */
    List<RuleEntity> findTop10ByOrderByUpdatedAtDesc();
    
    /**
     * 根据条件查找规则（动态查询）
     */
    @Query("SELECT r FROM RuleEntity r WHERE " +
           "(:targetGroup IS NULL OR r.targetGroup = :targetGroup) AND " +
           "(:enabled IS NULL OR r.enabled = :enabled) AND " +
           "(:createdBy IS NULL OR r.createdBy = :createdBy)")
    Page<RuleEntity> findRulesByConditions(@Param("targetGroup") String targetGroup,
                                          @Param("enabled") Boolean enabled,
                                          @Param("createdBy") String createdBy,
                                          Pageable pageable);
}