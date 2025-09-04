package ink.on.central.cloud.entity.config.rds;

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
public class ConfigRDSPojo {
  /** 安全组更新 */
  private List<ConfigRDSSecurityPojo> security;

  public void runCheck(List<String> certGroupNameListTemp) {
    if (this.security != null) {
      this.security.forEach(e -> e.runCheck(certGroupNameListTemp));
    }
  }
}
