package ink.on.central.cloud.manager;

import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ConcurrentHashMap;

/**
 * MiraBot全局变量管理器
 *
 * @author BGLuminous
 * @version 1.0.0-20250519
 * @since 1.0.0-20250519
 */
public class GlobalValManager {
  /** 全局 K/V 变量存储Map */
  private final ConcurrentHashMap<String, Object> globalValMap = new ConcurrentHashMap<>();

  /** 使用静态内部类 Holder 实现懒加载单例 */
  private static final class Holder {
    private static final GlobalValManager INSTANCE = new GlobalValManager();
  }

  /** 获取全部全局变量 */
  public static ConcurrentHashMap<String, Object> getGlobalValMap() {
    return Holder.INSTANCE.globalValMap;
  }

  /**
   * 获取一个全局变量
   *
   * @param key 键
   * @param <T> 变量类型
   */
  @SuppressWarnings("unchecked")
  public static <T> T get(@NotNull String key) {
    return (T) Holder.INSTANCE.globalValMap.get(key);
  }

  /**
   * 推送一个全局变量
   *
   * @param key 键
   * @param obj 值
   */
  public static void push(String key, Object obj) {
    Holder.INSTANCE.globalValMap.put(key, obj);
  }

}
