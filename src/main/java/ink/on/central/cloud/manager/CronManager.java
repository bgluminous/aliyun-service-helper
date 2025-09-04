package ink.on.central.cloud.manager;

import ink.on.central.cloud.entity.config.cert.ConfigCertPojo;
import ink.on.central.cloud.entity.config.dns.ConfigDNSPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSPreemptPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSSecurityGroupPojo;
import ink.on.central.cloud.entity.config.rds.ConfigRDSPojo;
import ink.on.central.cloud.entity.config.rds.ConfigRDSSecurityPojo;
import ink.on.central.cloud.exception.AliyunServiceHelperInitializationError;
import ink.on.central.cloud.service.DNSService;
import ink.on.central.cloud.service.ECSService;
import ink.on.central.cloud.service.RDSService;
import ink.on.central.cloud.utils.JsonUtil;
import org.jetbrains.annotations.NotNull;
import org.quartz.*;
import org.quartz.impl.StdSchedulerFactory;
import org.quartz.impl.matchers.GroupMatcher;

import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.Set;

/**
 * 定时任务管理器
 *
 * @author BGLuminous
 * @version 1.0.0-20250828
 * @since 1.0.0-20250828
 */
public class CronManager {
  /** 定时任务执行器 */
  private Scheduler scheduler;

  /** 单例 */
  private static class Holder {
    private static final CronManager INSTANCE = new CronManager();
  }

  /** 获取所有任务列表 */
  public static Set<JobKey> getTaskList() {
    try {
      return Holder.INSTANCE.scheduler.getJobKeys(GroupMatcher.anyGroup());
    } catch (Exception ex) {
      return Collections.emptySet();
    }
  }

  /** 初始化 */
  public static void init() {
    Holder.INSTANCE.internalInit();
  }

  /** 初始化 */
  private void internalInit() {
    // 初始化定时任务执行器
    try {
      Properties props = new Properties();
      props.put("org.quartz.threadPool.threadNamePrefix", "ScheduledPool");
      props.put("org.quartz.threadPool.threadCount", "5");
      props.put("org.quartz.threadPool.threadPriority", "5");
      this.scheduler = new StdSchedulerFactory(props).getScheduler();
      this.scheduler.start();
    } catch (Exception ex) {
      throw new AliyunServiceHelperInitializationError(
        "定时任务执行器初始化错误! 错误信息: %s".formatted(ex.getMessage())
      );
    }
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
            if ("cron".equals(e.getTimerMode())) {
              ConfigCertPojo cert = ConfigManager.getCert(e.getCertGroup());
              registerJob(
                EcsPreemptJob.class, e.getInstanceId(), "ECS-Preempt", cert, e.getCron(), e
              );
            }
          }
        );
      }
      List<ConfigECSSecurityGroupPojo> securityGroupConfigList = ecsConfig.getSecurityGroup();
      if (securityGroupConfigList != null) {
        securityGroupConfigList.forEach(e -> {
            if ("cron".equals(e.getTimerMode())) {
              ConfigCertPojo cert = ConfigManager.getCert(e.getCertGroup());
              String identity = "%s-%s".formatted(e.getSecurityGroupId(), e.getDescription());
              registerJob(
                ECSSecurityGroupJob.class, identity, "ECS-SecurityGroup", cert, e.getCron(), e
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
            if ("cron".equals(e.getTimerMode())) {
              ConfigCertPojo cert = ConfigManager.getCert(e.getCertGroup());
              registerJob(
                RDSSecurityJob.class, e.getDbInstanceId(), "RDS-Security", cert, e.getCron(), e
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
          if ("cron".equals(e.getTimerMode())) {
            ConfigCertPojo cert = ConfigManager.getCert(e.getCertGroup());
            registerJob(
              DNSRecordJob.class, e.getDomainName(), "DNS-Record", cert, e.getCron(), e
            );
          }
        }
      );
    }
  }

  /** 注册任务 */
  private void registerJob(
    Class<? extends Job> jobClass,
    String identity,
    String group,
    ConfigCertPojo cert,
    String cron,
    Object o
  ) {
    try {
      JobDetail job = JobBuilder.newJob(jobClass)
        .withIdentity(identity, group)
        .usingJobData("config", JsonUtil.toJson(o))
        .usingJobData("cert", JsonUtil.toJson(cert))
        .build();
      CronTrigger trigger = TriggerBuilder.newTrigger()
        .withIdentity("Trigger" + identity, group)
        .startNow()
        .withSchedule(CronScheduleBuilder.cronSchedule(cron))
        .build();
      this.scheduler.scheduleJob(job, trigger);
    } catch (Exception ex) {
      throw new AliyunServiceHelperInitializationError(
        "定时任务初始化错误! 错误信息: %s".formatted(ex.getMessage())
      );
    }
  }

  /** ECS抢占式任务执行器 */
  public static class EcsPreemptJob implements Job {
    @Override
    public void execute(@NotNull JobExecutionContext context) {
      String configJson = context.getJobDetail().getJobDataMap().getString("config");
      String certJson = context.getJobDetail().getJobDataMap().getString("cert");
      ECSService.preempt(
        JsonUtil.fromJson(configJson, ConfigECSPreemptPojo.class),
        JsonUtil.fromJson(certJson, ConfigCertPojo.class)
      );
    }
  }

  /** ECS安全组任务执行器 */
  public static class ECSSecurityGroupJob implements Job {
    @Override
    public void execute(@NotNull JobExecutionContext context) {
      String configJson = context.getJobDetail().getJobDataMap().getString("config");
      String certJson = context.getJobDetail().getJobDataMap().getString("cert");
      ECSService.securityGroup(
        JsonUtil.fromJson(configJson, ConfigECSSecurityGroupPojo.class),
        JsonUtil.fromJson(certJson, ConfigCertPojo.class)
      );
    }
  }

  /** RDS安全组任务执行器 */
  public static class RDSSecurityJob implements Job {
    @Override
    public void execute(@NotNull JobExecutionContext context) {
      String configJson = context.getJobDetail().getJobDataMap().getString("config");
      String certJson = context.getJobDetail().getJobDataMap().getString("cert");
      RDSService.security(
        JsonUtil.fromJson(configJson, ConfigRDSSecurityPojo.class),
        JsonUtil.fromJson(certJson, ConfigCertPojo.class)
      );
    }
  }

  /** DNS任务执行器 */
  public static class DNSRecordJob implements Job {
    @Override
    public void execute(@NotNull JobExecutionContext context) {
      String configJson = context.getJobDetail().getJobDataMap().getString("config");
      String certJson = context.getJobDetail().getJobDataMap().getString("cert");
      DNSService.record(
        JsonUtil.fromJson(configJson, ConfigDNSPojo.class),
        JsonUtil.fromJson(certJson, ConfigCertPojo.class)
      );
    }
  }

}
