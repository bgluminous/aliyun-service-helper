package ink.on.central.cloud.service;

import com.aliyun.ecs20140526.Client;
import com.aliyun.ecs20140526.models.*;
import com.aliyun.teaopenapi.models.Config;
import com.heavenark.infrastructure.log.LogFactory;
import com.heavenark.infrastructure.log.Logger;
import ink.on.central.cloud.entity.config.cert.ConfigCertPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSPreemptPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSSecurityGroupPojo;
import ink.on.central.cloud.exception.AliyunServiceHelperException;
import ink.on.central.cloud.exception.AliyunServiceHelperRunningException;
import ink.on.central.cloud.manager.GlobalValManager;
import ink.on.central.cloud.utils.HttpUtil;
import ink.on.central.cloud.utils.TimeFormatUtil;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

/**
 * ECS服务逻辑
 *
 * @author BGLuminous
 * @version 1.0.0-20250822
 * @since 1.0.0-20250822
 */
public class ECSService {
  private static final Logger log = LogFactory.getLogger(ECSService.class);

  private static final String LOG_FORMAT_PREEMPT = "ECS实例[%s]%s%s";

  private static final String LOG_FORMAT_SECURITY = "ECS安全组[%s]规则[%s]%s IP[%s]%s";

  /** 创建 Client */
  @NotNull
  private static Client createClient(@NotNull ConfigCertPojo cert, String endpoint)
    throws Exception {
    return new Client(
      new Config()
        .setAccessKeyId(cert.getAccessKeyId())
        .setAccessKeySecret(cert.getAccessKeySecret())
        .setEndpoint(endpoint)
    );
  }

  /**
   * 监控抢占式实例
   *
   * @param preemptConfig 抢占式实例配置
   * @param cert          认证信息
   */
  public static void preempt(
    @NotNull ConfigECSPreemptPojo preemptConfig, @NotNull ConfigCertPojo cert
  ) {
    String instanceId = preemptConfig.getInstanceId();
    try {
      Client client = createClient(cert, preemptConfig.getEndpoint());
      // 获取信息
      String status = preemptGetInfo(client, preemptConfig);
      // 如果正在运行
      if ("Running".equals(status)) {
        log.inf(LOG_FORMAT_PREEMPT.formatted(
          instanceId, "运行正常!", TimeFormatUtil.log(preemptConfig)
        ));
        return;
      } else if ("Stopped".equals(status)) {
        log.war("ECS实例[%s]状态停止! 开始重启...".formatted(instanceId));
      }
      // 如果需要启动
      preemptUpdate(client, preemptConfig);
    } catch (Exception ex) {
      log.err(
        "ECS实例[%s]启动出错! 错误信息: %s".formatted(instanceId, ex.getMessage().split("\n")[0])
      );
    }
  }

  /**
   * 获取抢占式实例状态
   *
   * @return 状态
   *
   * @throws Exception 获取抢占式实例状态出错
   */
  private static String preemptGetInfo(
    @NotNull Client client, @NotNull ConfigECSPreemptPojo preemptConfig
  ) throws Exception {
    String instanceId = preemptConfig.getInstanceId();
    // 检查运行状态
    DescribeInstanceStatusResponse rs = client.describeInstanceStatus(
      new DescribeInstanceStatusRequest()
        .setRegionId(preemptConfig.getRegionId())
        .setInstanceId(List.of(instanceId))
    );
    int rsCode = rs.getStatusCode();
    if (rsCode != 200) {
      throw new AliyunServiceHelperRunningException(
        "请求阿里云API[DescribeInstanceStatus]失败! 状态码: %s".formatted(rsCode)
      );
    }
    List<?> instanceStatusList = rs.getBody().getInstanceStatuses().getInstanceStatus();
    if (instanceStatusList == null || instanceStatusList.isEmpty()) {
      throw new AliyunServiceHelperRunningException("ECS实例不存在");
    }
    return rs.getBody().getInstanceStatuses().getInstanceStatus().getFirst().getStatus();
  }

  /**
   * 启动抢占式实例
   *
   * @throws Exception 启动抢占式实例错误
   */
  private static void preemptUpdate(
    @NotNull Client client, @NotNull ConfigECSPreemptPojo config
  ) throws Exception {
    String instanceId = config.getInstanceId();
    StartInstanceResponse rs1 = client.startInstance(
      new StartInstanceRequest().setInstanceId(instanceId)
    );
    int rsCode = rs1.getStatusCode();
    if (rsCode != 200) {
      throw new AliyunServiceHelperRunningException(
        "请求阿里云API[StartInstance]失败! 状态码: %s".formatted(rsCode)
      );
    }
    // 启动成功
    log.inf(
      LOG_FORMAT_PREEMPT.formatted(instanceId, "启动成功!", TimeFormatUtil.log(config))
    );
    // 添加到全局变量
    GlobalValManager.push("ECSPreempt-" + instanceId, true);
  }

  /**
   * 更新安全组信息
   *
   * @param config 配置
   * @param cert   验证信息
   */
  public static void securityGroup(
    @NotNull ConfigECSSecurityGroupPojo config, @NotNull ConfigCertPojo cert
  ) {
    String securityGroupId = config.getSecurityGroupId();
    String description = config.getDescription();
    try {
      String cacheKey =
        "ECSSecurityIPCache-%s-%s".formatted(securityGroupId, config.getDescription());
      // 获取新IP和已缓存IP比较
      String newIP = HttpUtil.getValue(config.getProvider(), config.getRetryTimes());
      if (Objects.equals(GlobalValManager.get(cacheKey), newIP)) {
        log.inf(LOG_FORMAT_SECURITY.formatted(
          securityGroupId, description, "跳过更新!", newIP, TimeFormatUtil.log(config)
        ));
        return;
      }
      // 没有缓存或者和缓存不同
      // 获取当前配置ID
      Client client = createClient(cert, config.getEndpoint());
      String ruleId = securityGroupGetInfo(client, config, newIP);
      // 判断是否跳过
      if ("PASS".equals(ruleId)) {
        log.inf(LOG_FORMAT_SECURITY.formatted(
          securityGroupId, description, "跳过更新!", newIP, TimeFormatUtil.log(config)
        ));
        GlobalValManager.push(cacheKey, newIP);
        return;
      }
      // 开始更新配置信息
      securityGroupUpdate(client, config, ruleId, newIP);
      // 更新缓存
      GlobalValManager.push(cacheKey, newIP);
    } catch (Exception ex) {
      log.err(
        ex,
        "ECS安全组[%s]规则[%s]更新出错! 错误信息: %s"
          .formatted(securityGroupId, description, ex.getMessage().split("\n")[0])
      );
    }
  }

  /**
   * 获取目标安全组规则ID
   *
   * @return 特别规定如果返回值为PASS则跳过更新
   *
   * @throws Exception 获取安全组规则出错
   */
  private static String securityGroupGetInfo(
    @NotNull Client client, @NotNull ConfigECSSecurityGroupPojo config, String newIP
  ) throws Exception {
    String securityGroupId = config.getSecurityGroupId();
    DescribeSecurityGroupAttributeResponse response = client.describeSecurityGroupAttribute(
      new DescribeSecurityGroupAttributeRequest()
        .setRegionId(config.getRegionId())
        .setNicType("internet")
        .setDirection("all")
        .setSecurityGroupId(securityGroupId)
    );
    int rsCode = response.getStatusCode();
    if (rsCode != 200) {
      throw new AliyunServiceHelperRunningException(
        "请求阿里云API[DescribeSecurityGroupAttribute]失败! 状态码: %s".formatted(rsCode)
      );
    }
    AtomicReference<String> ruleId = new AtomicReference<>(null);
    AtomicReference<String> ip = new AtomicReference<>(null);
    // 查找目标安全组规则
    response.getBody().getPermissions().getPermission().forEach(e -> {
      if (Objects.equals(e.getDescription(), config.getDescription())) {
        ruleId.set(e.getSecurityGroupRuleId());
        ip.set(e.getSourceCidrIp());
      }
    });
    if (ruleId.get() == null) {
      throw new AliyunServiceHelperException("未找到规则[%s]".formatted(config.getDescription()));
    }
    // 检查是否需要跳过更新, 如果跳过则返回PASS
    return Objects.equals(ip.get(), newIP) ? "PASS" : ruleId.get();
  }

  /**
   * 更新安全组规则
   *
   * @throws Exception 更新安全组规则错误
   */
  private static void securityGroupUpdate(
    @NotNull Client client, @NotNull ConfigECSSecurityGroupPojo config, String ruleId, String newIP
  ) throws Exception {
    String securityGroupId = config.getSecurityGroupId();
    String description = config.getDescription();
    ModifySecurityGroupRuleResponse response = client.modifySecurityGroupRule(
      new ModifySecurityGroupRuleRequest()
        .setRegionId(config.getRegionId())
        .setSecurityGroupId(securityGroupId)
        .setSecurityGroupRuleId(ruleId)
        .setSourceCidrIp(newIP)
    );
    int rsCode = response.getStatusCode();
    if (rsCode != 200) {
      throw new AliyunServiceHelperRunningException(
        "请求阿里云API[ModifySecurityGroupRule]失败! 状态码: %s".formatted(rsCode)
      );
    }
    log.key(LOG_FORMAT_SECURITY.formatted(
      securityGroupId, description, newIP, "更新成功!", TimeFormatUtil.log(config)
    ));
  }

}
