package ink.on.central.cloud.entity.config.cert;

import ink.on.central.cloud.exception.AliyunServiceConfigInitError;
import lombok.Data;

/**
 * 配置文件-证书
 *
 * @author BGLuminous
 * @version 1.0.0-20250820
 * @since 1.0.0-20250820
 */
@Data
public class ConfigCertPojo {
  /** 证书组名称 */
  private String groupName;
  /** accessKeyId */
  private String accessKeyId;
  /** accessKeySecret */
  private String accessKeySecret;

  public void runCheck() {
    if (groupName == null || accessKeyId == null || accessKeySecret == null) {
      throw new AliyunServiceConfigInitError(
        "证书组名称、accessKeyId、accessKeySecret不能为空! Current: %s".formatted(toString())
      );
    }
  }

}
