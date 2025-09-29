# aliyun-service-helper

阿里云服务助手是一个自动化工具，用于管理和维护阿里云上的各种服务资源，包括ECS实例、RDS数据库和DNS记录等。该工具通过定时任务机制，自动执行预定义的操作，帮助用户简化云资源管理。

--------------------------------

## 功能特性

- **ECS实例管理**：
  - 抢占式实例掉线后自动启动
  - 安全组规则自动更新

- **RDS数据库管理**：
  - 白名单自动更新

- **DNS记录管理**：
  - 域名解析记录自动更新

- **调度方式**：
  - 支持Interval（固定间隔）和Cron（定时表达式）两种调度模式

- **多凭证支持**：
  - 支持全局凭证和任务级凭证配置
  - 凭证分组管理

## 快速开始

### 1. Release CLI 部署

```bash
java -jar aliyun-service-helper.jar --config=/path/to/settings.yml
```

### 2. Docker 部署

```bash
docker run -d --name aliyun-service-helper -v /data/settings.yml:/settings.yml bgluminous/aliyun-service-helper:latest
```

### 3. Docker-Compose 部署

```yaml
services:
  aliyun-service-helper:
    image: bgluminous/aliyun-service-helper:latest
    container_name: aliyun-service-helper
    restart: unless-stopped
    volumes:
      - /etc/localtime:/etc/localtime:ro
      - /data/settings.yml:/settings.yml
```

--------------------------------

## 配置说明

### 指定配置文件

```
--config=/path/to/config.yml
```

如果未指定配置文件路径，程序将尝试加载`/settings.yml`文件。

### 全局配置项

> 全局配置:

| 配置项                    | 类型      | 必填 | 默认值   | 说明                                      |
|------------------------|---------|----|-------|-----------------------------------------|
| debug                  | Boolean | 否  | false | 阿里云API接入点（如ecs.cn-beijing.aliyuncs.com） |
| debugLogInterval       | Integer | 否  | 30    | debug模式下，每多少秒打印一次日志                     |
| accessKeyId            | String  | 否  | NULL  | 阿里云访问密钥ID（全局默认凭证）                       |
| accessKeySecret        | String  | 否  | NULL  | 阿里云访问密钥Secret（全局默认凭证）                   |
| ipApi                  | String  | 否  | NULL  | 获取当前IP的API地址                            |
| responseType           | String  | 否  | json  | IP API返回数据类型（json/text），默认为json         |
| responseJsonIpNodeName | String  | 否  | data  | JSON响应中IP地址字段名，默认为data                  |
| retryDelay             | Integer | 否  | 5     | 操作失败后的重试间隔（秒），默认为5                      |

> 凭证配置

| 配置项                  | 类型     | 必填 | 默认值  | 说明                  |
|----------------------|--------|----|------|---------------------|
| cert.groupName       | String | 是  | NULL | 组名（任务中引用）           |
| cert.accessKeyId     | String | 是  | NULL | 该组的AccessKey ID     |
| cert.accessKeySecret | String | 是  | NULL | 该组的AccessKey Secret |

> ECS配置-抢占式实例配置

| 配置项                    | 类型     | 必填 | 默认值      | 说明                                   |
|------------------------|--------|----|----------|--------------------------------------|
| ecs.preempt.certGroup  | String | 否  | NULL     | 凭证组名（引用cert中的groupName）不设置则使用全局变量    |
| ecs.preempt.endpoint   | String | 是  | NULL     | ECS接入点（如ecs.cn-beijing.aliyuncs.com） |
| ecs.preempt.regionId   | String | 是  | NULL     | 区域ID（如cn-beijing）                    |
| ecs.preempt.instanceId | String | 是  | NULL     | 实例ID                                 |
| ecs.preempt.timerMode  | String | 否  | interval | 调度模式（interval/cron）                  |
| ecs.preempt.cron       | String | ？  | NULL     | Cron表达式（timerMode=cron时必填）           |
| ecs.preempt.interval   | String | ？  | 360      | 间隔时间（秒，timerMode=interval时必填）        |

> ECS配置-安全组规则更新

| 配置项                         | 类型     | 必填 | 默认值      | 说明                                   |
|-----------------------------|--------|----|----------|--------------------------------------|
| ecs.preempt.certGroup       | String | 否  | NULL     | 凭证组名（引用cert中的groupName）不设置则使用全局变量    |
| ecs.preempt.endpoint        | String | 是  | NULL     | ECS接入点（如ecs.cn-beijing.aliyuncs.com） |
| ecs.preempt.regionId        | String | 是  | NULL     | 区域ID（如cn-beijing）                    |
| ecs.preempt.securityGroupId | String | 是  | NULL     | 安全组ID                                |
| ecs.preempt.description     | String | 是  | NULL     | 规则描述                                 |
| ecs.preempt.provider        | String | 否  | NULL     | 提供IP地址的接口，不设置则使用全局                   |
| ecs.preempt.timerMode       | String | 否  | interval | 调度模式（interval/cron）                  |
| ecs.preempt.cron            | String | ？  | NULL     | Cron表达式（timerMode=cron时必填）           |
| ecs.preempt.interval        | String | ？  | 360      | 间隔时间（秒，timerMode=interval时必填）        |
| ecs.preempt.retryTimes      | String | 否  | 3        | 重试次数，默认3次                            |

> RDS配置-白名单更新

| 配置项                       | 类型            | 必填 | 默认值      | 说明                                   |
|---------------------------|---------------|----|----------|--------------------------------------|
| rds.security.certGroup    | String        | 否  | NULL     | 凭证组名（引用cert中的groupName）不设置则使用全局变量    |
| rds.security.endpoint     | String        | 是  | NULL     | ECS接入点（如rds.cn-beijing.aliyuncs.com） |
| rds.security.dbInstanceId | String        | 是  | NULL     | 区域ID（如cn-beijing）                    |
| rds.security.timerMode    | String        | 否  | interval | 调度模式（interval/cron）                  |
| rds.security.cron         | String        | ？  | NULL     | Cron表达式（timerMode=cron时必填）           |
| rds.security.interval     | String        | ？  | 360      | 间隔时间（秒，timerMode=interval时必填）        |
| rds.security.retryTimes   | String        | 否  | 3        | 重试次数，默认3次                            |
| rds.security.ipArray      | List<IPArray> | 是  | NULL     | 配置列表                                 |

> RDS配置-白名单更新-IPArray

| 配置项                             | 类型     | 必填 | 默认值  | 说明                 |
|---------------------------------|--------|----|------|--------------------|
| rds.security.ipArray.name       | String | 是  | NULL | 白名单分组名             |
| rds.security.ipArray.updateMode | String | 是  | NULL | 更新模式（add/override） |
| rds.security.ipArray.provider   | String | 否  | NULL | IP提供API            |

> DNS配置-域名解析记录更新

| 配置项                     | 类型            | 必填 | 默认值      | 说明                                     |
|-------------------------|---------------|----|----------|----------------------------------------|
| rds.security.certGroup  | String        | 否  | NULL     | 凭证组名（引用cert中的groupName）不设置则使用全局变量      |
| rds.security.endpoint   | String        | 是  | NULL     | ECS接入点（alidns.cn-beijing.aliyuncs.com） |
| rds.security.domainName | String        | 是  | NULL     | 域名                                     |
| rds.security.timerMode  | String        | 否  | interval | 调度模式（interval/cron）                    |
| rds.security.cron       | String        | ？  | NULL     | Cron表达式（timerMode=cron时必填）             |
| rds.security.interval   | String        | ？  | 360      | 间隔时间（秒，timerMode=interval时必填）          |
| rds.security.retryTimes | String        | 否  | 3        | 重试次数，默认3次                              |
| rds.security.records    | List<IPArray> | 是  | NULL     | 配置列表                                   |

> DNS配置-域名解析记录更新-Records

| 配置项                           | 类型     | 必填 | 默认值  | 说明      |
|-------------------------------|--------|----|------|---------|
| rds.security.records.rr       | String | 是  | NULL | 主机记录    |
| rds.security.records.type     | String | 是  | NULL | 记录类型    |
| rds.security.records.provider | String | 否  | NULL | IP提供API |

-------------------------------

### demo-config.yml

```yaml
accessKeyId: XXXXXX
accessKeySecret: XXXXXXX
ipApi: https://???
responseType: "json"
responseJsonIpNodeName: "data"
retryDelay: 5
#debug: true
#debugLogInterval: 300

cert:
  - groupName: 组名（任务中引用）
    accessKeyId: 该组的AccessKey ID
    accessKeySecret: 该组的AccessKey Secret
  - groupName: 组名（任务中引用）
    accessKeyId: 该组的AccessKey ID
    accessKeySecret: 该组的AccessKey Secret

ecs:
  preempt:
    - certGroup: 凭证组名（引用cert中的groupName）不设置则使用全局变量
      endpoint: ECS接入点（如ecs.cn-beijing.aliyuncs.com）
      regionId: 区域ID（如cn-beijing）
      instanceId: 实例ID
      timerMode: 调度模式（interval/cron）
      interval: 间隔时间（秒，timerMode=interval时必填）
      cron: Cron表达式（timerMode=cron时必填）
      retryTimes: 重试次数，默认3次
    - certGroup: 凭证组名（引用cert中的groupName）不设置则使用全局变量
      endpoint: ECS接入点（如ecs.cn-beijing.aliyuncs.com）
      regionId: 区域ID（如cn-beijing）
      instanceId: 实例ID
      timerMode: 调度模式（interval/cron）
      interval: 间隔时间（秒，timerMode=interval时必填）
      cron: Cron表达式（timerMode=cron时必填）
      retryTimes: 重试次数，默认3次

  securityGroup:
    - certGroup: 凭证组名（引用cert中的groupName）不设置则使用全局变量
      endpoint: ECS接入点（如ecs.cn-beijing.aliyuncs.com）
      regionId: 区域ID（如cn-beijing）
      securityGroupId: 安全组ID
      description: 规则描述
      provider: https://???
      timerMode: 调度模式（interval/cron）
      interval: 间隔时间（秒，timerMode=interval时必填）
      cron: Cron表达式（timerMode=cron时必填）
      retryTimes: 重试次数，默认3次

rds:
  security:
    - certGroup: 凭证组名（引用cert中的groupName）不设置则使用全局变量
      endpoint: ECS接入点（rds.cn-beijing.aliyuncs.com）
      dbInstanceId: 数据库实例ID
      timerMode: 调度模式（interval/cron）
      interval: 间隔时间（秒，timerMode=interval时必填）
      cron: Cron表达式（timerMode=cron时必填）
      retryTimes: 重试次数，默认3次
      ipArray:
        - name: 白名单分组名
          updateMode: 更新模式（add/override）
          provider: https://???
        - name: 白名单分组名
          updateMode: 更新模式（add/override）
          provider: https://???

dns:
  - certGroup: 凭证组名（引用cert中的groupName）不设置则使用全局变量
    endpoint: ECS接入点（如alidns.cn-beijing.aliyuncs.com）
    domainName: 域名
    timerMode: 调度模式（interval/cron）
    interval: 间隔时间（秒，timerMode=interval时必填）
    cron: Cron表达式（timerMode=cron时必填）
    retryTimes: 重试次数，默认3次
    records:
      - rr: www
        provider: https://???
        type: A
      - rr: @
        provider: https://???
        type: A

```

--------------------------------

## 调度模式说明

### Interval模式

Interval模式按照固定的时间间隔执行任务。配置示例：

```yaml
timerMode: interval
interval: 300  # 每300秒（5分钟）执行一次
```

### Cron模式

Cron模式使用Cron表达式来定义任务执行时间。配置示例：

```yaml
timerMode: cron
cron: "0 0 */1 * * ?"  # 每小时执行一次
```

--------------------------------

## 更新模式说明

### Add模式

Add模式会在现有规则基础上添加新的IP地址，不会影响已有的规则。

### Override模式

Override模式会用新的IP地址完全替换现有规则。

--------------------------------

## 日志和调试

程序使用标准日志记录机制记录运行状态和错误信息。可以通过以下方式启用调试模式：

在配置文件中添加：

```yaml
debug: true
```

启用调试模式后，程序会定期输出配置信息和全局变量状态，便于问题排查。

--------------------------------

## 故障排除

### 日志查看

程序运行时会输出详细日志，包括：

- 启动信息
- 配置加载状态
- 任务调度信息
- 任务执行结果
- 错误信息

--------------------------------

## 开发指南

### 项目结构

```
aliyun-service-helper/
├── src/
│   └── main/
│       ├── java/
│       │   └── ink/on/central/cloud/
│       │       ├── entity/         # 配置实体类
│       │       ├── exception/      # 自定义异常类
│       │       ├── manager/        # 管理器类
│       │       ├── service/        # 服务实现类
│       │       ├── utils/          # 工具类
│       │       └── Entrance.java   # 程序入口
│       └── resources/
│           └── ark.yml             # 日志默认配置文件
├── pom.xml                         # Maven配置文件
└── README.md                       # 说明文档
```

--------------------------------
## Stargazers over time

[![Stargazers over time](https://starchart.cc/bgluminous/aliyun-service-helper.svg?variant=adaptive)](https://starchart.cc/bgluminous/aliyun-service-helper)


--------------------------------

## 许可证

Apache License 2.0

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0

Unless required by applicable law or agreed to in writing, software
distributed under the License is distributed on an "AS IS" BASIS,
WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
See the License for the specific language governing permissions and
limitations under the License.
