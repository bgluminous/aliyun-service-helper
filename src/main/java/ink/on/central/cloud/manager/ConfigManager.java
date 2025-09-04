package ink.on.central.cloud.manager;

import ink.on.central.cloud.entity.ConfigMainPojo;
import ink.on.central.cloud.entity.config.cert.ConfigCertPojo;
import ink.on.central.cloud.exception.AliyunServiceConfigInitError;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.yaml.snakeyaml.Yaml;

import java.io.FileInputStream;
import java.io.InputStream;

/**
 * 配置文件管理器
 *
 * @author BGLuminous
 * @version 1.0.0-20250820
 * @since 1.0.0-20250820
 */
public class ConfigManager {
  /** 配置 */
  private ConfigMainPojo config;

  /** 单例模式 */
  private static class Holder {
    private static final ConfigManager INSTANCE = new ConfigManager();
  }

  /** 获取配置 */
  public static ConfigMainPojo getConfig() {
    return Holder.INSTANCE.config;
  }

  /** 初始化 */
  public static void init(@Nullable String filepath) {
    Holder.INSTANCE.internalInit(filepath);
  }

  /** 初始化 */
  private void internalInit(@Nullable String filepath) {
    // 读取配置文件
    String currentPath = filepath == null ? "/settings.yml" : filepath;
    try (InputStream is = new FileInputStream(currentPath)) {
      this.config = new Yaml().loadAs(is, ConfigMainPojo.class);
    } catch (Exception ex) {
      throw new AliyunServiceConfigInitError("读取配置文件错误! 错误信息: %s".formatted(ex.getMessage()));
    }
    // 验证配置文件
    this.config.runCheck();
  }

  /** 获取验证信息组 */
  @NotNull
  public static ConfigCertPojo getCert(@Nullable String certGroupName) {
    if (certGroupName != null) {
      for (ConfigCertPojo configCertPojo : Holder.INSTANCE.config.getCert()) {
        if (certGroupName.equals(configCertPojo.getGroupName())) {
          return configCertPojo;
        }
      }
    }
    ConfigCertPojo configCertPojo = new ConfigCertPojo();
    configCertPojo.setGroupName("default");
    configCertPojo.setAccessKeyId(Holder.INSTANCE.config.getAccessKeyId());
    configCertPojo.setAccessKeySecret(Holder.INSTANCE.config.getAccessKeySecret());
    return configCertPojo;
  }

  /** 获取响应类型 */
  public static String getResponseType() {
    return Holder.INSTANCE.config.getResponseType();
  }

  /** 获取响应的json节点名称 */
  public static String getResponseJsonIpNodeName() {
    return Holder.INSTANCE.config.getResponseJsonIpNodeName();
  }

}
