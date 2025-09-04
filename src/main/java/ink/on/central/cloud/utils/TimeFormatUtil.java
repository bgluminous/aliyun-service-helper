package ink.on.central.cloud.utils;

import ink.on.central.cloud.entity.config.dns.ConfigDNSPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSPreemptPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSSecurityGroupPojo;
import ink.on.central.cloud.entity.config.rds.ConfigRDSSecurityPojo;
import org.jetbrains.annotations.NotNull;
import org.quartz.CronExpression;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Date;

/**
 * 时间格式化工具类
 *
 * @author BGLuminous
 * @version 1.0.0-20250822
 * @since 1.0.0-20250822
 */
public class TimeFormatUtil {
  private static final DateTimeFormatter FORMATTER =
    DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
      .withZone(ZoneId.systemDefault());

  private TimeFormatUtil() {
  }

  /** 获取下一次运行时间 */
  @NotNull
  public static String genNextRunTimeStr(long offsetSeconds) {
    return FORMATTER.format(Instant.ofEpochMilli(System.currentTimeMillis() + offsetSeconds * 1000));
  }

  /** 获取下下一次运行时间 */
  private static @NotNull String genNextRunTimeStr(Date nextDate) {
    return FORMATTER.format(nextDate.toInstant());
  }

  /** 生成下次运行时间日志 */
  @NotNull
  public static String log(@NotNull Object config) {
    String timerMode;
    String cron;
    Integer interval;

    switch (config) {
      case ConfigECSSecurityGroupPojo securityConfig -> {
        timerMode = securityConfig.getTimerMode();
        cron = securityConfig.getCron();
        interval = securityConfig.getInterval();
      }
      case ConfigECSPreemptPojo preemptConfig -> {
        timerMode = preemptConfig.getTimerMode();
        cron = preemptConfig.getCron();
        interval = preemptConfig.getInterval();
      }
      case ConfigRDSSecurityPojo rdsConfig -> {
        timerMode = rdsConfig.getTimerMode();
        cron = rdsConfig.getCron();
        interval = rdsConfig.getInterval();
      }
      case ConfigDNSPojo dnsConfig -> {
        timerMode = dnsConfig.getTimerMode();
        cron = dnsConfig.getCron();
        interval = dnsConfig.getInterval();
      }
      default -> {
        return "Unknown!";
      }
    }

    if ("cron".equals(timerMode)) {
      try {
        CronExpression cronExpression = new CronExpression(cron);
        Date nextDate = cronExpression.getNextValidTimeAfter(new Date());
        return " 下次执行时间: %s".formatted(TimeFormatUtil.genNextRunTimeStr(nextDate));
      } catch (Exception ex) {
        return "Unknown!";
      }
    }
    return " 下次执行时间: %s".formatted(TimeFormatUtil.genNextRunTimeStr(interval));
  }
}
