package ink.on.central.cloud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.heavenark.infrastructure.log.LogFactory;
import com.heavenark.infrastructure.log.Logger;
import ink.on.central.cloud.manager.ConfigManager;
import ink.on.central.cloud.manager.CronManager;
import ink.on.central.cloud.manager.GlobalValManager;
import ink.on.central.cloud.manager.IntervalManager;
import org.jetbrains.annotations.NotNull;

/**
 * 主入口
 *
 * @author BGLuminous
 * @version 1.0.0-20250820
 * @since 1.0.0-20250820
 */
public class Entrance {
  private static final Logger log = LogFactory.getLogger(Entrance.class);

  /**
   * 入口
   *
   * @param args 参数
   */
  public static void main(String @NotNull [] args) {
    // 加载配置文件
    String filepath = null;
    for (String arg : args) {
      if (arg.startsWith("--config=")) {
        filepath = arg.substring("--config=".length());
      }
    }
    ConfigManager.init(filepath);
    //初始化任务
    IntervalManager.init();
    CronManager.init();

    if (ConfigManager.getConfig().getDebug()) {
      debug();
    }
  }

  @SuppressWarnings({ "BusyWait", "squid:S2142" })
  private static void debug() {
    Thread debugThread = new Thread(() -> {
      Gson gson = new GsonBuilder().setPrettyPrinting().create();
      log.deb("配置文件信息: %s".formatted(gson.toJson(ConfigManager.getConfig())));
      while (!Thread.currentThread().isInterrupted()) {
        // 循环打印全局变量存储库
        log.deb(
          "DEBUG INFO: ↓↓↓↓↓↓%n全局变量存储库: %s%n定时任务列表: %s%n↑↑↑↑↑".formatted(
            gson.toJson(GlobalValManager.getGlobalValMap()),
            gson.toJson(CronManager.getTaskList())
          )
        );
        try {
          Thread.sleep(ConfigManager.getConfig().getDebugLogInterval() * 1000L);
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt(); // 重新设置中断状态
          break; // 退出循环
        }
      }
    });
    debugThread.setName("DebugThread-" + debugThread.threadId());
    debugThread.start();
    Runtime.getRuntime().addShutdownHook(new Thread(() -> {
      if (debugThread.isAlive()) {
        log.war("Debug线程退出...");
        debugThread.interrupt();
        try {
          debugThread.join(5000); // 等待最多5秒让线程优雅退出
        } catch (InterruptedException e) {
          Thread.currentThread().interrupt();
        }
      }
    }));
  }

}
