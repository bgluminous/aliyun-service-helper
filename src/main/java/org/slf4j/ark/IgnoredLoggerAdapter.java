package org.slf4j.ark;


import com.heavenark.infrastructure.log.ArkLogLoader;
import com.heavenark.infrastructure.log.LogFactoryForSlf4j;
import com.heavenark.infrastructure.log.Logger;
import com.heavenark.infrastructure.log.model.ArkLogType;
import org.slf4j.helpers.MarkerIgnoringBase;

@SuppressWarnings("all")
public class IgnoredLoggerAdapter extends MarkerIgnoringBase {
  private final transient Logger logger;

  public IgnoredLoggerAdapter(String name) {
    this.logger = LogFactoryForSlf4j.getLogger(name);
  }

  public boolean isTraceEnabled() {
    return !ArkLogLoader.shouldSkip(ArkLogType.VER);
  }

  public void trace(String msg) {

  }

  public void trace(String format, Object arg) {

  }

  public void trace(String format, Object arg1, Object arg2) {

  }

  public void trace(String format, Object... arguments) {

  }

  public void trace(String msg, Throwable t) {
    this.logger.ver(t, msg);
  }

  public boolean isDebugEnabled() {
    return !ArkLogLoader.shouldSkip(ArkLogType.DEB);
  }

  public void debug(String msg) {

  }

  public void debug(String format, Object arg) {

  }

  public void debug(String format, Object arg1, Object arg2) {

  }

  public void debug(String format, Object... arguments) {

  }

  public void debug(String msg, Throwable t) {
    this.debug(msg);
  }

  public boolean isInfoEnabled() {
    return !ArkLogLoader.shouldSkip(ArkLogType.INF);
  }

  public void info(String msg) {

  }

  public void info(String format, Object arg) {

  }

  public void info(String format, Object arg1, Object arg2) {

  }

  public void info(String format, Object... arguments) {

  }

  public void info(String msg, Throwable t) {
    this.info(msg);
  }

  public boolean isWarnEnabled() {
    return !ArkLogLoader.shouldSkip(ArkLogType.WAR);
  }

  public void warn(String msg) {

  }

  public void warn(String format, Object arg) {

  }

  public void warn(String format, Object... arguments) {

  }

  public void warn(String format, Object arg1, Object arg2) {

  }

  public void warn(String msg, Throwable t) {

  }

  public boolean isErrorEnabled() {
    return !ArkLogLoader.shouldSkip(ArkLogType.ERR);
  }

  public void error(String msg) {

  }

  public void error(String format, Object arg) {

  }

  public void error(String format, Object arg1, Object arg2) {

  }

  public void error(String format, Object... arguments) {

  }

  public void error(String msg, Throwable t) {

  }
}
