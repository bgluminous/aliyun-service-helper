package ink.on.central.cloud.service;

import com.aliyun.alidns20150109.Client;
import com.aliyun.alidns20150109.models.*;
import com.aliyun.teaopenapi.models.Config;
import com.heavenark.infrastructure.log.LogFactory;
import com.heavenark.infrastructure.log.Logger;
import ink.on.central.cloud.entity.config.cert.ConfigCertPojo;
import ink.on.central.cloud.entity.bo.AliyunSDKGetDNSRecordBo;
import ink.on.central.cloud.entity.config.dns.ConfigDNSPojo;
import ink.on.central.cloud.exception.AliyunServiceHelperRunningException;
import ink.on.central.cloud.manager.GlobalValManager;
import ink.on.central.cloud.utils.TimeFormatUtil;
import ink.on.central.cloud.utils.HttpUtil;
import org.jetbrains.annotations.NotNull;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/**
 * DNS服务逻辑
 *
 * @author BGLuminous
 * @version 1.0.0-20250826
 * @since 1.0.0-20250826
 */
public class DNSService {
  private static final Logger log = LogFactory.getLogger(DNSService.class);

  private static final String LOG_FORMAT = "DNS解析[%s-%s]%s Value:[%s]%s";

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
   * 更新DNS记录
   *
   * @param config DNS更新配置
   * @param cert   认证信息
   */
  public static void record(@NotNull ConfigDNSPojo config, @NotNull ConfigCertPojo cert) {
    String domain = config.getDomainName();
    try {
      Client client = createClient(cert, config.getEndpoint());
      Map<String, AliyunSDKGetDNSRecordBo> recordInfo = dnsGetInfo(client, domain);
      for (ConfigDNSPojo.Record configRecord : config.getRecords()) {
        boolean isExist = false;
        AliyunSDKGetDNSRecordBo recordPojo = null;
        for (Map.Entry<String, AliyunSDKGetDNSRecordBo> entry : recordInfo.entrySet()) {
          if (Objects.equals(entry.getKey(), configRecord.getRr() + configRecord.getType())) {
            recordPojo = entry.getValue();
            isExist = true;
            break;
          }
        }
        //获取Value信息
        String cacheKey = "DNSValueCache-%s-%s".formatted(domain, configRecord.getRr());
        // 获取新Value和已缓存Value比较
        String newValue = HttpUtil.getValue(configRecord.getProvider(), config.getRetryTimes());
        if (Objects.equals(GlobalValManager.get(cacheKey), newValue)) {
          // 如果和缓存相同则跳过
          log.inf(LOG_FORMAT.formatted(
            domain, configRecord.getRr(), "跳过更新!", newValue, TimeFormatUtil.log(config)
          ));
          continue;
        }
        if (isExist) { // 更新DNS
          if (Objects.equals(newValue, recordPojo.getValue())) {
            log.inf(LOG_FORMAT.formatted(
              domain, configRecord.getRr(), "跳过更新!", newValue, TimeFormatUtil.log(config)
            ));
            GlobalValManager.push(cacheKey, newValue);
            continue;
          }
          dnsUpdate(client, config, configRecord, recordPojo.getRecordId(), newValue);
        } else { // 新建不存在的DNS
          dnsCreate(client, config, configRecord, newValue);
        }
        GlobalValManager.push(cacheKey, newValue);
      }
    } catch (Exception ex) {
      log.err(
        ex, "DNS[%s]更新出错! 错误信息: %s".formatted(domain, ex.getMessage().split("\n")[0])
      );
    }
  }

  /**
   * 获取DNS信息
   *
   * @throws Exception 获取DNS信息错误
   */
  @NotNull
  private static Map<String, AliyunSDKGetDNSRecordBo> dnsGetInfo(
    @NotNull Client client, String domainName
  ) throws Exception {
    DescribeDomainRecordsResponse rs = client.describeDomainRecords(
      new DescribeDomainRecordsRequest().setDomainName(domainName).setPageSize(500L)
    );
    int rsCode = rs.getStatusCode();
    if (rsCode != 200) {
      throw new AliyunServiceHelperRunningException(
        "请求阿里云API[DescribeDomainRecords]失败! 状态码: %s".formatted(rsCode)
      );
    }
    Map<String, AliyunSDKGetDNSRecordBo> recordMap = new HashMap<>();
    rs.getBody().getDomainRecords().getRecord().forEach(record ->
      recordMap.put(
        record.getRR() + record.getType(),
        AliyunSDKGetDNSRecordBo.from(record.getRecordId(), record.getRR(), record.getValue())
      ));
    return recordMap;
  }

  /**
   * 创建DNS
   *
   * @throws Exception 创建DNS错误
   */
  private static void dnsCreate(
    @NotNull Client client,
    @NotNull ConfigDNSPojo config,
    @NotNull ConfigDNSPojo.Record record,
    String newValue
  ) throws Exception {
    AddDomainRecordResponse response = client.addDomainRecord(
      new AddDomainRecordRequest()
        .setDomainName(config.getDomainName())
        .setRR(record.getRr())
        .setType(record.getType())
        .setValue(newValue)
    );
    int rsCode = response.getStatusCode();
    if (rsCode != 200) {
      throw new AliyunServiceHelperRunningException(
        "请求阿里云API[AddDomainRecord]失败! 状态码: %s".formatted(rsCode)
      );
    }
    log.key(LOG_FORMAT.formatted(
      config.getDomainName(), record.getRr(), "创建成功!", newValue, TimeFormatUtil.log(config)
    ));
  }

  /**
   * 更新DNS记录
   *
   * @throws Exception 更新DNS记录异常
   */
  private static void dnsUpdate(
    @NotNull Client client,
    @NotNull ConfigDNSPojo config,
    @NotNull ConfigDNSPojo.Record record,
    String recordId,
    String newValue
  ) throws Exception {
    UpdateDomainRecordResponse response = client.updateDomainRecord(
      new UpdateDomainRecordRequest()
        .setRecordId(recordId)
        .setType(record.getType())
        .setRR(record.getRr())
        .setValue(newValue)
    );
    int rsCode = response.getStatusCode();
    if (rsCode != 200) {
      throw new AliyunServiceHelperRunningException(
        "请求阿里云API[UpdateDomainRecord]失败! 状态码: %s".formatted(rsCode)
      );
    }
    log.key(LOG_FORMAT.formatted(
      config.getDomainName(), record.getRr(), "更新成功!", newValue, TimeFormatUtil.log(config)
    ));
  }


}
