package ink.on.central.cloud.entity.config.ecs;

import lombok.Data;

import java.util.List;

/**
 * 配置文件-ECS功能配置
 *
 * @author BGLuminous
 * @version 1.0.0-20250820
 * @since 1.0.0-20250820
 */
@Data
public class ConfigECSPojo {
  /** 抢占式实例配置 */
  private List<ConfigECSPreemptPojo> preempt;
  /** 安全组更新配置 */
  private List<ConfigECSSecurityGroupPojo> securityGroup;

  public void runCheck(List<String> certGroupNameListTemp) {
    // 检查抢占式实例配置
    if(this.preempt != null && !this.preempt.isEmpty()){
      this.preempt.forEach(e -> e.runCheck(certGroupNameListTemp));
    }
    // 检查安全组更新配置
    if(this.securityGroup != null && !this.securityGroup.isEmpty()){
      this.securityGroup.forEach(e -> e.runCheck(certGroupNameListTemp));
    }
  }

}
