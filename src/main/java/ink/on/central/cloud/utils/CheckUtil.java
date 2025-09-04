package ink.on.central.cloud.utils;

import ink.on.central.cloud.exception.AliyunServiceConfigInitError;
import org.quartz.CronExpression;

/**
 * 检查工具类
 *
 * @author BGLuminous
 * @version 1.0.0-20250822
 * @since 1.0.0-20250822
 */
public class CheckUtil {

  private CheckUtil() {
  }

  /** 检查通用参数 */
  public static void runCheckRoot(
    String timerMode, String cron, Integer interval, Integer retryTimes
  ) {
    // 检查运行模式
    if (!"interval".equals(timerMode) && !"cron".equals(timerMode)) {
      throw new AliyunServiceConfigInitError(
        "timerMode只有interval/cron两种模式! Current[%s]".formatted(timerMode)
      );
    }
    // 检查定时任务CRON表达式
    if (timerMode.equals("cron")) {
      if (cron == null || cron.isEmpty()) {
        throw new AliyunServiceConfigInitError("Cron模式下必须设置表达式!");
      }
      try {
        new CronExpression(cron);
      } catch (Exception ex) {
        throw new AliyunServiceConfigInitError(
          "Cron表达式格式错误! Current[%s] 错误信息: %s".formatted(cron, ex.getMessage())
        );
      }
    }
    // 检查定时任务间隔
    if ("interval".equals(timerMode)) {
      if (interval == null) {
        throw new AliyunServiceConfigInitError("Interval模式下必须设置间隔时间!");
      }
      if (interval <= 0) {
        throw new AliyunServiceConfigInitError("定时任务间隔不能小于0! interval[%s]".formatted(interval));
      }
    }
    // 检查定时任务重试次数
    if (retryTimes != null && retryTimes < 0) {
      throw new AliyunServiceConfigInitError("定时任务重试次数不可以小于0! retryTimes[%s]".formatted(retryTimes));
    }
  }

}
