package ink.on.central.cloud.utils;

import com.google.gson.Gson;

/**
 * JSON工具类
 *
 * @author BGLuminous
 * @version 1.0.0-20250828
 * @since 1.0.0-202508228
 */
public class JsonUtil {
  private static final Gson gson = new Gson();

  private JsonUtil() {
  }

  /**
   * 将对象转换为JSON字符串
   *
   * @param object 要转换的对象
   *
   * @return JSON字符串
   */
  public static String toJson(Object object) {
    return gson.toJson(object);
  }

  /**
   * 将JSON字符串转换为指定类型的对象
   *
   * @param json  JSON字符串
   * @param clazz 目标类的Class对象
   * @param <T>   目标类型
   *
   * @return 转换后的对象
   */
  public static <T> T fromJson(String json, Class<T> clazz) {
    return gson.fromJson(json, clazz);
  }

}
