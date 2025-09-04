package ink.on.central.cloud.entity;

import ink.on.central.cloud.entity.config.cert.ConfigCertPojo;
import ink.on.central.cloud.entity.config.dns.ConfigDNSPojo;
import ink.on.central.cloud.entity.config.ecs.ConfigECSPojo;
import ink.on.central.cloud.entity.config.rds.ConfigRDSPojo;
import ink.on.central.cloud.exception.AliyunServiceConfigInitError;
import lombok.Data;

import java.util.ArrayList;
import java.util.List;

/**
 * 配置文件-总配置文件
 *
 * @author BGLuminous
 * @version 1.0.0-20250820
 * @since 1.0.0-20250820
 */
@Data
public class ConfigMainPojo {
  /** 是否开启debug模式，默认为 False */
  private Boolean debug = false;
  /** debug模式下，每多少秒打印一次日志，默认30秒 */
  private Integer debugLogInterval = 30;
  /** accessKeyId, 全局设置，如果任务中没有指定certGroup则使用该配置 */
  private String accessKeyId;
  /** accessKeySecret, 全局设置，如果任务中没有指定certGroup则使用该配置 */
  private String accessKeySecret;
  /** responseType, 全局设置，如果任务中没有指定provider则使用该配置 */
  private String ipApi;
  /** 提供IP地址的接口返回的数据类型: text/json(默认为json), 全局设置，ipApi和provider的返回值都会使用该配置 */
  private String responseType = "json";
  /** 提供IP地址的接口在Json模式下提供IP的字段名(默认为data), 全局设置，ipApi和provider的返回值都会使用该配置 */
  private String responseJsonIpNodeName = "data";
  /** 获取IP出错后的重试间隔时间（单位：秒） */
  private Integer retryDelay = 5;

  /** 凭证信息 */
  private List<ConfigCertPojo> cert;
  /** ECS功能配置 */
  private ConfigECSPojo ecs;
  /** RDS功能配置 */
  private ConfigRDSPojo rds;
  /** DNS功能配置 */
  private List<ConfigDNSPojo> dns;

  public void runCheck() {
    List<String> certGroupNameListTemp = new ArrayList<>();
    boolean hasLess1Job = false;
    // 检查凭证
    if (this.cert == null || this.cert.isEmpty()) {
      if (accessKeySecret == null || accessKeyId == null) {
        throw new AliyunServiceConfigInitError("缺少凭证信息! 全局 或 certGroup 请至少设置一种");
      }
    } else {
      this.cert.forEach(e -> {
        e.runCheck();
        if (certGroupNameListTemp.contains(e.getGroupName())) {
          throw new AliyunServiceConfigInitError("凭证组名重复!");
        } else {
          certGroupNameListTemp.add(e.getGroupName());
        }
      });
    }

    // 检查responseType和responseJsonIpNodeName
    if (!"json".equals(this.responseType) && !"text".equals(this.responseType)) {
      throw new AliyunServiceConfigInitError("responseType只能为json或text");
    }
    if (
      "json".equals(this.responseType)
        && (this.responseJsonIpNodeName == null || this.responseJsonIpNodeName.isEmpty())
    ) {
      throw new AliyunServiceConfigInitError("responseType为json时, responseJsonIpNodeName不能为空");
    }

    // 检查retryDelay
    if (this.retryDelay < 0) {
      throw new AliyunServiceConfigInitError("retryDelay不能小于0!");
    }

    // 检查ECS配置
    if (ecs != null) {
      ecs.runCheck(certGroupNameListTemp);
      hasLess1Job = true;
    }
    // 检查RDS配置
    if (rds != null) {
      rds.runCheck(certGroupNameListTemp);
      hasLess1Job = true;
    }
    // 检查DNS配置
    if (dns != null && !dns.isEmpty()) {
      dns.forEach(ConfigDNSPojo::runCheck);
      hasLess1Job = true;
    }

    if (!hasLess1Job) {
      throw new AliyunServiceConfigInitError("没有配置任何任务!");
    }
  }

}
