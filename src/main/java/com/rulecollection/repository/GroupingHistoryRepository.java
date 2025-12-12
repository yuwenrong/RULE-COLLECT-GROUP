package com.rulecollection.repository;

import com.rulecollection.entity.GroupingHistoryEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 分组历史记录数据访问层接口
 */
@Repository
public interface GroupingHistoryRepository extends JpaRepository<GroupingHistoryEntity, Long> {
    
    /**
     * 根据用户ID查找分组历史
     */
    List<GroupingHistoryEntity> findByUserIdOrderByCreatedAtDesc(String userId);
    
    /**
     * 根据用户ID分页查找分组历史
     */
    Page<GroupingHistoryEntity> findByUserIdOrderByCreatedAtDesc(String userId, Pageable pageable);
    
    /**
     * 根据选中的分组查找历史记录
     */
    List<GroupingHistoryEntity> findBySelectedGroupOrderByCreatedAtDesc(String selectedGroup);
    
    /**
     * 根据策略名称查找历史记录
     */
    List<GroupingHistoryEntity> findByStrategyUsedOrderByCreatedAtDesc(String strategyUsed);
    
    /**
     * 查找成功分组的历史记录
     */
    List<GroupingHistoryEntity> findBySuccessTrueOrderByCreatedAtDesc();
    
    /**
     * 查找失败分组的历史记录
     */
    List<GroupingHistoryEntity> findBySuccessFalseOrderByCreatedAtDesc();
    
    /**
     * 根据时间范围查找历史记录
     */
    @Query("SELECT h FROM GroupingHistoryEntity h WHERE " +
           "h.createdAt BETWEEN :startTime AND :endTime ORDER BY h.createdAt DESC")
    List<GroupingHistoryEntity> findByTimeRange(@Param("startTime") LocalDateTime startTime,
                                               @Param("endTime") LocalDateTime endTime);
    
    /**
     * 根据执行时间范围查找历史记录
     */
    @Query("SELECT h FROM GroupingHistoryEntity h WHERE " +
           "h.executionTimeMs BETWEEN :minTime AND :maxTime ORDER BY h.executionTimeMs DESC")
    List<GroupingHistoryEntity> findByExecutionTimeRange(@Param("minTime") Long minTime,
                                                        @Param("maxTime") Long maxTime);
    
    /**
     * 统计各分组的数量
     */
    @Query("SELECT h.selectedGroup, COUNT(h) FROM GroupingHistoryEntity h GROUP BY h.selectedGroup")
    List<Object[]> countBySelectedGroup();
    
    /**
     * 统计各策略的使用次数
     */
    @Query("SELECT h.strategyUsed, COUNT(h) FROM GroupingHistoryEntity h GROUP BY h.strategyUsed")
    List<Object[]> countByStrategyUsed();
    
    /**
     * 统计成功和失败的次数
     */
    @Query("SELECT h.success, COUNT(h) FROM GroupingHistoryEntity h GROUP BY h.success")
    List<Object[]> countBySuccess();
    
    /**
     * 计算平均执行时间
     */
    @Query("SELECT AVG(h.executionTimeMs) FROM GroupingHistoryEntity h WHERE h.success = true")
    Double getAverageExecutionTime();
    
    /**
     * 查找执行时间超过阈值的记录
     */
    @Query("SELECT h FROM GroupingHistoryEntity h WHERE h.executionTimeMs > :threshold ORDER BY h.executionTimeMs DESC")
    List<GroupingHistoryEntity> findByExecutionTimeGreaterThan(@Param("threshold") Long threshold);
    
    /**
     * 根据用户ID和成功状态查找记录
     */
    List<GroupingHistoryEntity> findByUserIdAndSuccessOrderByCreatedAtDesc(String userId, Boolean success);
    
    /**
     * 查找最近的分组记录
     */
    List<GroupingHistoryEntity> findTop10ByOrderByCreatedAtDesc();
    
    /**
     * 查找特定用户最近的分组记录
     */
    List<GroupingHistoryEntity> findTop5ByUserIdOrderByCreatedAtDesc(String userId);
    
    /**
     * 查找包含错误信息的记录
     */
    List<GroupingHistoryEntity> findByErrorMessageIsNotNullOrderByCreatedAtDesc();
    
    /**
     * 根据多个条件查询历史记录
     */
    @Query("SELECT h FROM GroupingHistoryEntity h WHERE " +
           "(:userId IS NULL OR h.userId = :userId) AND " +
           "(:selectedGroup IS NULL OR h.selectedGroup = :selectedGroup) AND " +
           "(:strategyUsed IS NULL OR h.strategyUsed = :strategyUsed) AND " +
           "(:success IS NULL OR h.success = :success) AND " +
           "h.createdAt BETWEEN :startTime AND :endTime " +
           "ORDER BY h.createdAt DESC")
    Page<GroupingHistoryEntity> findByMultipleConditions(@Param("userId") String userId,
                                                         @Param("selectedGroup") String selectedGroup,
                                                         @Param("strategyUsed") String strategyUsed,
                                                         @Param("success") Boolean success,
                                                         @Param("startTime") LocalDateTime startTime,
                                                         @Param("endTime") LocalDateTime endTime,
                                                         Pageable pageable);
    
    /**
     * 统计指定时间段内的分组数量
     */
    @Query("SELECT COUNT(h) FROM GroupingHistoryEntity h WHERE " +
           "h.createdAt BETWEEN :startTime AND :endTime")
    Long countByTimeRange(@Param("startTime") LocalDateTime startTime,
                         @Param("endTime") LocalDateTime endTime);
}