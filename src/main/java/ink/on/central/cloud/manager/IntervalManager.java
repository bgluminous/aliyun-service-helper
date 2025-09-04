package ink.on.central.cloud.manager;

import ink.on.central.cloud.entity.config.cert.ConfigCertPojo;
import ink.on.central.cloud.entity.config.dns.ConfigDNSPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSPreemptPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSSecurityGroupPojo;
import ink.on.central.cloud.entity.config.rds.ConfigRDSPojo;
import ink.on.central.cloud.entity.config.rds.ConfigRDSSecurityPojo;
import ink.on.central.cloud.service.DNSService;
import ink.on.central.cloud.service.ECSService;
import ink.on.central.cloud.service.RDSService;

import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/**
 * 间隔执行任务管理器
 *
 * @author BGLuminous
 * @version 1.0.0-20250822
 * @since 1.0.0-20250822
 */
public class IntervalManager {
  /** 间隔执行线程池 */
  private final ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(
    4,
    r -> {
      Thread t = new Thread(r, "IntervalsPool-" + Thread.currentThread().threadId());
      t.setDaemon(true);
      return t;
    }
  );

  /** 单例 */
  private static class Holder {
    private static final IntervalManager INSTANCE = new IntervalManager();
  }

  /** 初始化 */
  public static void init() {
    Holder.INSTANCE.internalInit();
  }

  /** 初始化 */
  public void internalInit() {
    // 初始化ECS任务
    initEcsTask();
    // 初始化RDS任务
    initRdsTask();
    // 初始化DNS任务
    initDnsTask();
  }

  /** 初始化ECS任务 */
  private void initEcsTask() {
    ConfigECSPojo ecsConfig = ConfigManager.getConfig().getEcs();
    if (ecsConfig != null) {
      List<ConfigECSPreemptPojo> preemptConfigList = ecsConfig.getPreempt();
      if (preemptConfigList != null) {
        preemptConfigList.forEach(e -> {
            if ("interval".equals(e.getTimerMode())) {
              ConfigCertPojo cert = ConfigManager.getCert(e.getCertGroup());
              this.scheduler.scheduleWithFixedDelay(
                () -> ECSService.preempt(e, cert), 0, e.getInterval(), TimeUnit.SECONDS
              );
            }
          }
        );
      }
      List<ConfigECSSecurityGroupPojo> securityGroupConfigList = ecsConfig.getSecurityGroup();
      if (securityGroupConfigList != null) {
        securityGroupConfigList.forEach(e -> {
            if ("interval".equals(e.getTimerMode())) {
              ConfigCertPojo cert = ConfigManager.getCert(e.getCertGroup());
              this.scheduler.scheduleAtFixedRate(
                () -> ECSService.securityGroup(e, cert), 0, e.getInterval(), TimeUnit.SECONDS
              );
            }
          }
        );
      }
    }
  }

  /** 初始化RDS任务 */
  private void initRdsTask() {
    ConfigRDSPojo rdsConfig = ConfigManager.getConfig().getRds();
    if (rdsConfig != null) {
      List<ConfigRDSSecurityPojo> securityConfigList = rdsConfig.getSecurity();
      if (securityConfigList != null) {
        securityConfigList.forEach(e -> {
            if ("interval".equals(e.getTimerMode())) {
              ConfigCertPojo cert = ConfigManager.getCert(e.getCertGroup());
              this.scheduler.scheduleAtFixedRate(
                () -> RDSService.security(e, cert), 0, e.getInterval(), TimeUnit.SECONDS
              );
            }
          }
        );
      }
    }
  }

  /** 初始化DNS任务 */
  private void initDnsTask() {
    List<ConfigDNSPojo> dnsConfig = ConfigManager.getConfig().getDns();
    if (dnsConfig != null) {
      dnsConfig.forEach(e -> {
          if ("interval".equals(e.getTimerMode())) {
            ConfigCertPojo cert = ConfigManager.getCert(e.getCertGroup());
            this.scheduler.scheduleAtFixedRate(
              () -> DNSService.record(e, cert), 0, e.getInterval(), TimeUnit.SECONDS
            );
          }
        }
      );
    }
  }

}
