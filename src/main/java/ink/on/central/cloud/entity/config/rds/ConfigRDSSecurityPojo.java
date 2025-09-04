package ink.on.central.cloud.entity.config.rds;

import ink.on.central.cloud.exception.AliyunServiceConfigInitError;
import ink.on.central.cloud.utils.CheckUtil;
import lombok.Data;

import java.util.List;

/**
 * 配置文件-RDS功能设置
 *
 * @author BGLuminous
 * @version 1.0.0-20250820
 * @since 1.0.0-20250820
 */
@Data
public class ConfigRDSSecurityPojo {
  /** 归属凭证组, 不设置则使用全局AccessId和Secret */
  private String certGroup;
  /** 接入点 */
  private String endpoint;
  /** 实例ID */
  private String dbInstanceId;
  /** 白名单分组信息 */
  private List<IPArray> ipArray;

  /** 运行模式 interval/cron */
  private String timerMode = "interval";
  /** 定时任务cron表达式，只在cron模式下有效 */
  private String cron;
  /** 定时任务间隔，单位秒，只在interval模式下有效 */
  private Integer interval;
  /** 重试次数，默认3次 */
  private Integer retryTimes = 3;

  public void runCheck(List<String> certGroupNameListTemp) {
    // 检查凭证组
    if (this.certGroup != null) {
      if (!certGroupNameListTemp.contains(this.certGroup)) {
        throw new AliyunServiceConfigInitError("凭证组 %s 不存在!".formatted(this.certGroup));
      }
    }
    // 检查必须的配置
    if (endpoint == null || dbInstanceId == null) {
      throw new AliyunServiceConfigInitError(
        "缺少必要配置! endpoint[%s], dbInstanceId[%s]".formatted(this.endpoint, this.dbInstanceId)
      );
    }
    if (this.ipArray == null || this.ipArray.isEmpty()) {
      throw new AliyunServiceConfigInitError(
        "缺少必要配置! ipArray[%s]".formatted(this.ipArray)
      );
    }
    for (IPArray array : ipArray) {
      array.runCheck();
    }
    // 检查通用配置
    CheckUtil.runCheckRoot(this.timerMode, this.cron, this.interval, this.retryTimes);
  }

  @Data
  public static class IPArray {
    /** 安全组名称 */
    private String name;
    /** 提供IP地址的接口，不设置则使用全局 */
    private String provider;
    /** 更新模式 add/override */
    private String updateMode;

    public void runCheck() {
      if (this.name == null || this.name.isEmpty()) {
        throw new AliyunServiceConfigInitError("缺少必要配置! name[%s]".formatted(this.name));
      }
      if (!"add".equals(this.updateMode) && !"override".equals(this.updateMode)) {
        throw new AliyunServiceConfigInitError(
          "updateMode只有add/override两种模式! Current[%s]".formatted(this.updateMode)
        );
      }
    }
  }

}
