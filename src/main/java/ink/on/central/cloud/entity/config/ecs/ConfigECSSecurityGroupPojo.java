package ink.on.central.cloud.entity.config.ecs;

import ink.on.central.cloud.exception.AliyunServiceConfigInitError;
import ink.on.central.cloud.utils.CheckUtil;
import lombok.Data;

import java.util.List;

/**
 * 配置文件-抢占式实例保持在线
 *
 * @author BGLuminous
 * @version 1.0.0-20250820
 * @since 1.0.0-20250820
 */
@Data
public class ConfigECSSecurityGroupPojo {
  /** 归属凭证组, 不设置则使用全局AccessId和Secret */
  private String certGroup;
  /** 接入点 */
  private String endpoint;
  /** 区域ID */
  private String regionId;
  /** 安全组ID */
  private String securityGroupId;
  /** 目标条目描述 */
  private String description;
  /** 提供IP地址的接口，不设置则使用全局 */
  private String provider;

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
    if (
      this.endpoint == null || this.regionId == null
        || this.securityGroupId == null || this.description == null
    ) {
      throw new AliyunServiceConfigInitError(
        "缺少必要配置! endpoint[%s], regionId[%s], securityGroupId[%s], description[%s]"
          .formatted(this.endpoint, this.regionId, this.securityGroupId, this.description)
      );
    }
    // 检查通用配置
    CheckUtil.runCheckRoot(this.timerMode, this.cron, this.interval, this.retryTimes);
  }
}
