package ink.on.central.cloud.entity.bo;

import lombok.Data;
import lombok.experimental.Accessors;

/**
 * 业务实体-阿里云DNS记录中转实体
 *
 * @author BGLuminous
 * @version 1.0.0-20250826
 * @since 1.0.0-20250826
 */
@Accessors(chain = true)
@Data
public class AliyunSDKGetDNSRecordBo {
  /** RR */
  private String rr;
  /** 记录ID */
  private String recordId;
  /** 记录值 */
  private String value;

  public static AliyunSDKGetDNSRecordBo from(String recordId, String rr, String value) {
    return new AliyunSDKGetDNSRecordBo()
      .setRecordId(recordId)
      .setRr(rr)
      .setValue(value);
  }

}
