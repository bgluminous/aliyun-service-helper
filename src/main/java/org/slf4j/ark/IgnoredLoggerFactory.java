package org.slf4j.ark;


import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;

public class IgnoredLoggerFactory implements ILoggerFactory {
  ConcurrentMap<String, Logger> loggerMap = new ConcurrentHashMap<>();

  public IgnoredLoggerFactory() {
    // use for SLF4F init
  }

  public Logger getLogger(String name) {
    Logger simpleLogger = this.loggerMap.get(name);
    if (simpleLogger != null) {
      return simpleLogger;
    } else {
      Logger newInstance = new IgnoredLoggerAdapter(name);
      Logger oldInstance = this.loggerMap.putIfAbsent(name, newInstance);
      return oldInstance == null ? newInstance : oldInstance;
    }
  }

  @SuppressWarnings("unused")
  void reset() {
    this.loggerMap.clear();
  }
}
