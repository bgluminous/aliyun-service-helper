package org.slf4j.ark;

import com.heavenark.infrastructure.log.ArkLogLoader;
import com.heavenark.infrastructure.log.LogFactoryForSlf4j;
import com.heavenark.infrastructure.log.Logger;
import com.heavenark.infrastructure.log.model.ArkLogType;
import org.slf4j.helpers.MarkerIgnoringBase;

import java.util.regex.Matcher;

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
    this.logger.ver(msg);
  }

  public void trace(String format, Object arg) {
    if (this.isTraceEnabled()) {
      this.logger.ver(
        format.replaceFirst(
          "(\\{})", arg != null ? Matcher.quoteReplacement(arg.toString()) : "null"
        )
      );
    }
  }

  public void trace(String format, Object arg1, Object arg2) {
    if (this.isTraceEnabled()) {
      String formatted = format;
      if (formatted.contains("{}")) {
        formatted = formatted.replaceFirst(
          "\\{}", arg1 != null ? Matcher.quoteReplacement(arg1.toString()) : "null"
        );
      }
      if (formatted.contains("{}")) {
        formatted = formatted.replaceFirst(
          "\\{}", arg2 != null ? Matcher.quoteReplacement(arg2.toString()) : "null"
        );
      }
      this.logger.ver(formatted);
    }
  }

  public void trace(String format, Object... arguments) {
    if (this.isDebugEnabled()) {
      String formatted = format;
      for (Object argument : arguments) {
        if (formatted.contains("{}")) {
          formatted = formatted.replaceFirst("\\{}",
            argument != null ? Matcher.quoteReplacement(argument.toString()) : "null");
        }
      }
      this.logger.ver(formatted, arguments);
    }
  }

  public void trace(String msg, Throwable t) {
    this.logger.ver(t, msg);
  }

  public boolean isDebugEnabled() {
    return !ArkLogLoader.shouldSkip(ArkLogType.DEB);
  }

  public void debug(String msg) {
    this.logger.deb(msg);
  }

  public void debug(String format, Object arg) {
    if (this.isDebugEnabled()) {
      this.logger.deb(
        format.replaceFirst(
          "(\\{})", arg != null ? Matcher.quoteReplacement(arg.toString()) : "null"
        )
      );
    }
  }

  public void debug(String format, Object arg1, Object arg2) {
    if (this.isDebugEnabled()) {
      String formatted = format;
      if (formatted.contains("{}")) {
        formatted = formatted.replaceFirst(
          "\\{}", arg1 != null ? Matcher.quoteReplacement(arg1.toString()) : "null"
        );
      }
      if (formatted.contains("{}")) {
        formatted = formatted.replaceFirst(
          "\\{}", arg2 != null ? Matcher.quoteReplacement(arg2.toString()) : "null"
        );
      }
      this.logger.deb(formatted);
    }
  }

  public void debug(String format, Object... arguments) {
    if (this.isDebugEnabled()) {
      String formatted = format;
      for (Object argument : arguments) {
        if (formatted.contains("{}")) {
          formatted = formatted.replaceFirst("\\{}",
            argument != null ? Matcher.quoteReplacement(argument.toString()) : "null");
        }
      }
      this.logger.deb(formatted, arguments);
    }
  }

  public void debug(String msg, Throwable t) {
    this.debug(msg);
  }

  public boolean isInfoEnabled() {
    return !ArkLogLoader.shouldSkip(ArkLogType.INF);
  }

  public void info(String msg) {
    this.logger.inf(msg);
  }

  public void info(String format, Object arg) {
    if (this.isInfoEnabled()) {
      this.logger.inf(
        format.replaceFirst(
          "(\\{})", arg != null ? Matcher.quoteReplacement(arg.toString()) : "null"
        )
      );
    }
  }

  public void info(String format, Object arg1, Object arg2) {
    if (this.isInfoEnabled()) {
      String formatted = format;
      if (formatted.contains("{}")) {
        formatted = formatted.replaceFirst(
          "\\{}", arg1 != null ? Matcher.quoteReplacement(arg1.toString()) : "null"
        );
      }
      if (formatted.contains("{}")) {
        formatted = formatted.replaceFirst(
          "\\{}", arg2 != null ? Matcher.quoteReplacement(arg2.toString()) : "null"
        );
      }
      this.logger.inf(formatted);
    }
  }

  public void info(String format, Object... arguments) {
    if (this.isDebugEnabled()) {
      String formatted = format;
      for (Object argument : arguments) {
        if (formatted.contains("{}")) {
          formatted = formatted.replaceFirst("\\{}",
            argument != null ? Matcher.quoteReplacement(argument.toString()) : "null");
        }
      }
      this.logger.inf(formatted, arguments);
    }
  }

  public void info(String msg, Throwable t) {
    this.info(msg);
  }

  public boolean isWarnEnabled() {
    return !ArkLogLoader.shouldSkip(ArkLogType.WAR);
  }

  public void warn(String msg) {
    this.logger.war(msg);
  }

  public void warn(String format, Object arg) {
    if (this.isWarnEnabled()) {
      this.logger.war(
        format.replaceFirst(
          "(\\{})", arg != null ? Matcher.quoteReplacement(arg.toString()) : "null"
        )
      );
    }
  }

  public void warn(String format, Object... arguments) {
    if (this.isDebugEnabled()) {
      String formatted = format;
      for (Object argument : arguments) {
        if (formatted.contains("{}")) {
          formatted = formatted.replaceFirst("\\{}",
            argument != null ? Matcher.quoteReplacement(argument.toString()) : "null");
        }
      }
      this.logger.war(formatted, arguments);
    }
  }

  public void warn(String format, Object arg1, Object arg2) {
    if (this.isWarnEnabled()) {
      String formatted = format;
      if (formatted.contains("{}")) {
        formatted = formatted.replaceFirst(
          "\\{}", arg1 != null ? Matcher.quoteReplacement(arg1.toString()) : "null"
        );
      }
      if (formatted.contains("{}")) {
        formatted = formatted.replaceFirst(
          "\\{}", arg2 != null ? Matcher.quoteReplacement(arg2.toString()) : "null"
        );
      }
      this.logger.war(formatted);
    }
  }

  public void warn(String msg, Throwable t) {
    this.logger.war(t, msg);
  }

  public boolean isErrorEnabled() {
    return !ArkLogLoader.shouldSkip(ArkLogType.ERR);
  }

  public void error(String msg) {
    this.logger.err(msg);
  }

  public void error(String format, Object arg) {
    if (this.isErrorEnabled()) {
      this.logger.err(
        format.replaceFirst(
          "(\\{})", arg != null ? Matcher.quoteReplacement(arg.toString()) : "null"
        )
      );
    }
  }

  public void error(String format, Object arg1, Object arg2) {
    if (this.isErrorEnabled()) {
      String formatted = format;
      if (formatted.contains("{}")) {
        formatted = formatted.replaceFirst(
          "\\{}", arg1 != null ? Matcher.quoteReplacement(arg1.toString()) : "null"
        );
      }
      if (formatted.contains("{}")) {
        formatted = formatted.replaceFirst(
          "\\{}", arg2 != null ? Matcher.quoteReplacement(arg2.toString()) : "null"
        );
      }
      this.logger.err(formatted);
    }
  }

  public void error(String format, Object... arguments) {
    if (this.isDebugEnabled()) {
      String formatted = format;
      for (Object argument : arguments) {
        if (formatted.contains("{}")) {
          formatted = formatted.replaceFirst("\\{}",
            argument != null ? Matcher.quoteReplacement(argument.toString()) : "null");
        }
      }
      this.logger.err(formatted, arguments);
    }
  }

  public void error(String msg, Throwable t) {
    this.logger.err(t, msg);
  }
}
