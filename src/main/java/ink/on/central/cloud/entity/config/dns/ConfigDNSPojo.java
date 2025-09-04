package ink.on.central.cloud.entity.config.dns;

import ink.on.central.cloud.exception.AliyunServiceConfigInitError;
import ink.on.central.cloud.utils.CheckUtil;
import lombok.Data;

import java.util.List;

/**
 * 配置文件-DNS功能设置
 *
 * @author BGLuminous
 * @version 1.0.0-20250820
 * @since 1.0.0-20250820
 */
@Data
public class ConfigDNSPojo {
  /** 归属凭证组 */
  private String certGroup;
  /** 接入点 */
  private String endpoint;
  /** 域名 */
  private String domainName;
  /** 记录 */
  private List<Record> records;

  /** 运行模式 interval/cron */
  private String timerMode = "interval";
  /** 定时任务cron表达式，只在cron模式下有效 */
  private String cron;
  /** 定时任务间隔，单位秒，只在interval模式下有效 */
  private Integer interval;
  /** 重试次数，默认3次 */
  private Integer retryTimes = 3;

  public void runCheck() {
    // 检查必要的配置
    if (this.endpoint == null || this.domainName == null) {
      throw new AliyunServiceConfigInitError(
        "缺少必要配置! endpoint[%s], domainName[%s]".formatted(this.endpoint, this.domainName)
      );
    }
    if (this.records == null || this.records.isEmpty()) {
      throw new AliyunServiceConfigInitError("缺少必要配置! records[%s]".formatted(this.records));
    }
    for (Record record : this.records) {
      record.runCheck();
    }
    // 检查通用配置
    CheckUtil.runCheckRoot(this.timerMode, this.cron, this.interval, this.retryTimes);
  }

  @Data
  public static class Record {
    /** 记录 */
    private String rr;
    /** 记录类型 */
    private String type;
    /** 提供IP地址的接口，不设置则使用全局 */
    private String provider;

    public void runCheck() {
      if (this.rr == null || this.rr.isEmpty()) {
        throw new AliyunServiceConfigInitError("缺少必要配置! rr[%s], type[%s]".formatted(this.rr, this.type));
      }
    }
  }

}
