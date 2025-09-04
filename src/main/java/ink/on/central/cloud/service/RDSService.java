package ink.on.central.cloud.service;

import com.aliyun.rds20140815.Client;
import com.aliyun.rds20140815.models.DescribeDBInstanceIPArrayListRequest;
import com.aliyun.rds20140815.models.DescribeDBInstanceIPArrayListResponse;
import com.aliyun.rds20140815.models.ModifySecurityIpsRequest;
import com.aliyun.rds20140815.models.ModifySecurityIpsResponse;
import com.aliyun.teaopenapi.models.Config;
import com.heavenark.infrastructure.log.LogFactory;
import com.heavenark.infrastructure.log.Logger;
import ink.on.central.cloud.entity.config.cert.ConfigCertPojo;
import ink.on.central.cloud.entity.config.rds.ConfigRDSSecurityPojo;
import ink.on.central.cloud.exception.AliyunServiceHelperException;
import ink.on.central.cloud.exception.AliyunServiceHelperRunningException;
import ink.on.central.cloud.manager.GlobalValManager;
import ink.on.central.cloud.utils.HttpUtil;
import ink.on.central.cloud.utils.TimeFormatUtil;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * RDS服务逻辑
 *
 * @author BGLuminous
 * @version 1.0.0-20250827
 * @since 1.0.0-20250827
 */
public class RDSService {
  private static final Logger log = LogFactory.getLogger(RDSService.class);

  private static final String LOG_FORMAT = "RDS实例[%s]白名单[%s]%s IP:[%s]%s";

  /** 创建 Client */
  @NotNull
  private static Client createClient(@NotNull ConfigCertPojo cert, String endpoint)
    throws Exception {
    return new Client(
      new Config()
        .setAccessKeyId(cert.getAccessKeyId())
        .setAccessKeySecret(cert.getAccessKeySecret())
        .setEndpoint(endpoint)
    );
  }

  /**
   * 更新RDS白名单安全组
   *
   * @param config RDS更新配置
   * @param cert   认证信息
   *
   */
  public static void security(@NotNull ConfigRDSSecurityPojo config, @NotNull ConfigCertPojo cert) {
    String dbInstanceId = config.getDbInstanceId();
    try {
      Client client = createClient(cert, config.getEndpoint());
      // 获取RDS白名单放行数据
      Map<String, String> ipArrayInfo = getIPArrayListInfo(client, config);
      for (ConfigRDSSecurityPojo.IPArray configIPArray : config.getIpArray()) { // 对比并更新IP白名单
        String ipArrayName = configIPArray.getName();
        String ipArrayValue = null;
        for (Map.Entry<String, String> existentry : ipArrayInfo.entrySet()) {
          if (Objects.equals(configIPArray.getName(), existentry.getKey())) {
            ipArrayValue = existentry.getValue();
            break;
          }
        }
        // 获取新Value和已缓存Value比较判断是否跳过更新
        String cacheKey = "RDSSecurity-%s-%s".formatted(dbInstanceId, configIPArray.getName());
        String targetValue = HttpUtil.getValue(configIPArray.getProvider(), config.getRetryTimes());
        if (Objects.equals(GlobalValManager.get(cacheKey), targetValue)) { // 如果和缓存相同则跳过
          log.inf(LOG_FORMAT.formatted(
            dbInstanceId, ipArrayName, "跳过更新!", targetValue, TimeFormatUtil.log(config)
          ));
          continue;
        }
        // 检查新Value和线上Value比较判断是否跳过更新
        if (Objects.equals(targetValue, ipArrayValue)) { // 如果和当前值相同则跳过
          log.inf(LOG_FORMAT.formatted(
            dbInstanceId, ipArrayName, "跳过更新!", targetValue, TimeFormatUtil.log(config)
          ));
        } else {
          rdsUpdateIPArray(client, config, configIPArray, targetValue);
        }
        GlobalValManager.push(cacheKey, targetValue);
      }
    } catch (Exception ex) {
      String errMsg =
        "RDS实例[%s]更新错误! 错误信息: %s".formatted(dbInstanceId, ex.getMessage().split("\n")[0]);
      log.err(ex, errMsg);
    }
  }

  /**
   * 获取RDS实例IP白名单
   *
   * @return RDS实例IP白名单
   *
   * @throws Exception 获取RDS实例IP白名单时出错
   */
  @NotNull
  private static Map<String, String> getIPArrayListInfo(
    @NotNull Client client, @NotNull ConfigRDSSecurityPojo config
  ) throws Exception {
    DescribeDBInstanceIPArrayListResponse response = client.describeDBInstanceIPArrayList(
      new DescribeDBInstanceIPArrayListRequest()
        .setDBInstanceId(config.getDbInstanceId())
    );
    int rsCode = response.getStatusCode();
    if (rsCode != 200) {
      throw new AliyunServiceHelperRunningException(
        "请求阿里云API[DescribeDBInstanceIPArrayList]失败! 状态码: %s".formatted(rsCode)
      );
    }
    Map<String, String> ipArrayMap = new HashMap<>();
    response.getBody().getItems().getDBInstanceIPArray().forEach(e ->
      ipArrayMap.put(e.getDBInstanceIPArrayName(), e.getSecurityIPList())
    );
    return ipArrayMap;
  }

  private static void rdsUpdateIPArray(
    @NotNull Client client,
    @NotNull ConfigRDSSecurityPojo config,
    @NotNull ConfigRDSSecurityPojo.IPArray configIPArray,
    String targetValue
  ) throws Exception {
    String ipArrayName = configIPArray.getName();
    ModifySecurityIpsResponse rs = client.modifySecurityIps(
      new ModifySecurityIpsRequest()
        .setDBInstanceId(config.getDbInstanceId())
        .setDBInstanceIPArrayName(ipArrayName)
        .setSecurityIps(targetValue)
        .setModifyMode("add".equals(configIPArray.getUpdateMode()) ? "Append" : "Cover")
    );
    int rsCode = rs.getStatusCode();
    if (rsCode != 200) {
      throw new AliyunServiceHelperException(
        "请求阿里云API[ModifySecurityIps]失败! 错误代码: %s".formatted(rsCode)
      );
    }
    log.key(LOG_FORMAT.formatted(
      config.getDbInstanceId(), ipArrayName, "更新成功!", targetValue, TimeFormatUtil.log(config)
    ));
  }


}
