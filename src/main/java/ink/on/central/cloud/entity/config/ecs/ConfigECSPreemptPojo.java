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
public class ConfigECSPreemptPojo {
  /** 归属凭证组 */
  private String certGroup;
  /** 接入点 */
  private String endpoint;
  /** 区域ID */
  private String regionId;
  /** 实例ID */
  private String instanceId;

  /** 运行模式 interval/cron */
  private String timerMode = "interval";
  /** 定时任务cron表达式，只在cron模式下有效 */
  private String cron;
  /** 定时任务间隔，单位秒，只在interval模式下有效 */
  private Integer interval = 360;

  public void runCheck(List<String> certGroupNameListTemp) {
    // 检查凭证组
    if (this.certGroup != null) {
      if (!certGroupNameListTemp.contains(this.certGroup)) {
        throw new AliyunServiceConfigInitError("凭证组 %s 不存在!".formatted(this.certGroup));
      }
    }
    // 检查必须的配置
    if (this.endpoint == null || this.regionId == null || this.instanceId == null) {
      throw new AliyunServiceConfigInitError(
        "缺少必要配置! endpoint[%s], regionId[%s], instanceId[%s]"
          .formatted(this.endpoint, this.regionId, this.instanceId)
      );
    }
    // 检查通用配置
    CheckUtil.runCheckRoot(this.timerMode, this.cron, this.interval,null);
  }
}
