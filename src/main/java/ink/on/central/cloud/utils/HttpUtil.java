package ink.on.central.cloud.utils;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import ink.on.central.cloud.exception.AliyunServiceHelperException;
import ink.on.central.cloud.exception.AliyunServiceHelperRunningException;
import ink.on.central.cloud.manager.ConfigManager;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.Map;

/**
 * HTTP工具类
 *
 * @author BGLuminous
 * @version 1.0.0-20250825
 * @since 1.0.0-202508225
 */
public class HttpUtil {

  private HttpUtil() {
  }

  /**
   * 通过Http Get请求获取值
   */
  @NotNull
  public static String getValue(String api, int retryTimes) throws AliyunServiceHelperException {
    api = api == null ? ConfigManager.getConfig().getIpApi() : api;
    String rsIP;
    for (int i = 0; i < retryTimes; i++) {
      try {
        rsIP = getValue(api);
        if (rsIP != null) {
          return rsIP;
        }
      } catch (Exception ex) {
        if (i == retryTimes - 1) {
          throw ex;
        }
      }
    }
    throw new AliyunServiceHelperRunningException("UnknownError!");
  }

  /**
   * 通过Http Get请求获取值
   */
  private static String getValue(String api) throws AliyunServiceHelperException {
    URI uri = URI.create(api);
    HttpRequest request = HttpRequest.newBuilder(uri).build();
    String res = "null";
    try (HttpClient client = HttpClient.newHttpClient()) {
      HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
      res = response.body();
      if ("json".compareToIgnoreCase(ConfigManager.getResponseType()) != 0) {
        // Text模式
        return res;
      }
      // Json模式
      Map<String, String> node = new Gson().fromJson(res, new TypeToken<Map<String, String>>() {
      }.getType());
      return node.get(ConfigManager.getResponseJsonIpNodeName());
    } catch (IOException | InterruptedException e) {
      throw new AliyunServiceHelperException(
        "获取IP错误! 无法请求目标服务[%s] Source:[%s]".formatted(api, res)
      );
    } catch (Exception ex) {
      throw new AliyunServiceHelperException(
        "获取IP错误! 错误信息[%s] Source:[%s]".formatted(ex.getMessage(), res)
      );
    }
  }

}
