# 用户分组规则引擎使用指南

## 系统概述

这是一个基于Spring Boot的用户分组规则引擎系统，采用面向对象 + 策略模式 + 规则引擎抽象的设计思路。核心把「条件收集」「规则匹配」「分组执行」三个核心环节解耦，让每个模块都能独立扩展。

## 核心特性

### 1. 条件抽象
- 统一的「条件项」接口，支持会员、部门、职级等多种用户属性
- 易于扩展新的条件类型
- 类型安全的条件验证

### 2. 规则抽象  
- 灵活的「分组策略」，支持优先级、随机、权重等策略
- 新增策略只需实现统一接口
- 支持规则优先级和权重配置

### 3. 流程解耦
- **条件收集器**: 负责从用户上下文中提取条件
- **规则管理器**: 负责规则的管理和匹配
- **分组执行器**: 负责执行最终的分组逻辑

## 快速开始

### 1. 启动应用

```bash
mvn spring-boot:run
```

应用启动后会在控制台输出演示结果，展示不同用户的分组效果。

### 2. 访问H2控制台

打开浏览器访问: http://localhost:8080/h2-console

连接信息:
- JDBC URL: `jdbc:h2:mem:testdb`
- 用户名: `sa`
- 密码: (空)

## API接口

### 1. 单个用户分组

```bash
POST /api/v1/grouping/single
Content-Type: application/json

{
  "userId": "user-001",
  "membership": true,
  "department": "development", 
  "level": "senior"
}
```

### 2. 批量用户分组

```bash
POST /api/v1/grouping/batch
Content-Type: application/json

[
  {
    "userId": "user-001",
    "membership": true,
    "department": "development",
    "level": "senior"
  },
  {
    "userId": "user-002", 
    "membership": false,
    "department": "sales",
    "level": "junior"
  }
]
```

### 3. 异步用户分组

```bash
POST /api/v1/grouping/async
Content-Type: application/json

{
  "userId": "user-001",
  "membership": true,
  "department": "development",
  "level": "senior"
}
```

### 4. 获取匹配的规则

```bash
POST /api/v1/grouping/rules/matched
Content-Type: application/json

{
  "userId": "user-001",
  "membership": true,
  "department": "development", 
  "level": "senior"
}
```

### 5. 预览所有策略结果

```bash
POST /api/v1/grouping/preview
Content-Type: application/json

{
  "userId": "user-001",
  "membership": true,
  "department": "development",
  "level": "senior"
}
```

### 6. 获取可用策略

```bash
GET /api/v1/grouping/strategies
```

### 7. 健康检查

```bash
GET /api/v1/grouping/health
```

## 默认规则

系统预置了以下规则:

1. **VIP会员高优先级规则**: VIP会员 → high-priority (优先级: 1, 权重: 10)
2. **开发部门技术规则**: 开发部门 → technical (优先级: 5, 权重: 8)  
3. **高级人员专家规则**: 高级人员 → expert (优先级: 3, 权重: 7)
4. **普通会员标准规则**: 普通会员 → standard (优先级: 10, 权重: 5)
5. **VIP开发人员规则**: VIP+开发 → core-developer (优先级: 1, 权重: 15)
6. **高级VIP规则**: 高级+VIP → super-vip (优先级: 1, 权重: 20)
7. **访客分组规则**: 非会员+非开发 → guest (优先级: 50, 权重: 2)
8. **默认分组规则**: 无条件 → default (优先级: 100, 权重: 1)

## 分组策略

### 1. 优先级策略 (priority)
选择优先级最高的规则（数值越小优先级越高）

### 2. 随机策略 (random)  
从匹配的规则中随机选择一个分组

### 3. 权重策略 (weighted)
根据权重进行概率选择，权重越高被选中概率越大

## 扩展指南

### 1. 添加新的条件类型

```java
public class CustomCondition extends AbstractCondition {
    public CustomCondition(Object value) {
        super("custom", value, "custom", "自定义条件");
    }
    
    // 实现特定的验证逻辑
    @Override
    public boolean isValid() {
        // 自定义验证逻辑
        return true;
    }
}
```

### 2. 添加新的分组策略

```java
@Component
public class CustomGroupingStrategy implements GroupingStrategy {
    @Override
    public String getName() {
        return "custom";
    }
    
    @Override
    public String getDescription() {
        return "自定义分组策略";
    }
    
    @Override
    public String selectGroup(List<Rule> matchedRules) {
        // 自定义分组逻辑
        return "custom-group";
    }
    
    @Override
    public boolean isApplicable(List<Rule> rules) {
        return true;
    }
}
```

### 3. 数据库持久化

系统已提供JPA实体和Repository接口，支持规则的数据库持久化:

- `RuleEntity`: 规则实体
- `GroupingHistoryEntity`: 分组历史实体  
- `RuleRepository`: 规则数据访问层
- `GroupingHistoryRepository`: 分组历史数据访问层

## 配置说明

在 `application.yml` 中可以配置:

```yaml
rule-engine:
  default-group: "default"      # 默认分组
  enable-caching: true          # 启用缓存
  cache-size: 1000            # 缓存大小
  cache-ttl: 3600             # 缓存过期时间(秒)
```

## 监控和日志

系统提供详细的日志记录，包括:
- 规则匹配过程
- 分组执行时间  
- 成功/失败统计
- 异常信息

日志级别可通过 `logging.level.com.rulecollection` 调整。

## 性能考虑

1. **批量处理**: 支持批量用户分组，提高处理效率
2. **异步执行**: 提供异步API，避免阻塞
3. **策略缓存**: 缓存分组策略实例
4. **规则索引**: 数据库层面的规则查询优化

## 常见问题

### Q: 如何添加新的用户属性?
A: 继承 `AbstractCondition` 类并实现特定的条件逻辑。

### Q: 如何实现复杂的条件逻辑?
A: 可以在 `Rule.matches()` 方法中实现AND、OR、NOT等复杂逻辑。

### Q: 如何处理规则冲突?
A: 通过优先级和权重机制，确保规则匹配的一致性。

### Q: 如何进行A/B测试?
A: 使用随机策略或基于用户ID的哈希策略进行分组。