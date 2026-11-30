package io.github.nomonomo.logbookkai.drop.api;

import org.slf4j.LoggerFactory;

import ch.qos.logback.classic.Level;
import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.LoggerContext;
import ch.qos.logback.classic.encoder.PatternLayoutEncoder;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.Appender;
import ch.qos.logback.core.rolling.RollingFileAppender;
import ch.qos.logback.core.rolling.TimeBasedRollingPolicy;

import lombok.extern.slf4j.Slf4j;

/**
 * 送信結果を logs/drop-send.log へ出します。本体の logback.xml と同じ相対パスです。
 * オフのあいだは appender を作りません。
 */
@Slf4j
public final class DropSendLog {

    /** 送信前の debug ログとは別のロガー */
    static final String LOGGER_NAME = "logbook.notify.drop.send";

    private static final String APPENDER_NAME = "DROP_SEND";

    /** 作業ディレクトリからの相対パス。logback.xml の logs/ と同じ解決になる */
    private static final String FILE = "logs/drop-send.log";

    private static final String FILE_PATTERN = "logs/%d{yyyy-MM,aux}/drop-send-%d{yyyy-MM-dd}.log";

    /** いまの appender に渡した保持日数。未作成は -1 */
    private static int appliedKeepDays = -1;

    private DropSendLog() {
    }

    /**
     * 送信結果ログのオンオフと保持日数を反映します。オンのときだけファイルを用意します。
     *
     * @param enabled 出すなら true
     * @param keepDays 日別ログを残す日数。0 以下は期限なし
     */
    public static synchronized void apply(boolean enabled, int keepDays) {
        try {
            int history = keepDays < 1 ? 0 : keepDays;
            Logger logger = logger();
            logger.setAdditive(false);
            if (!enabled) {
                logger.setLevel(Level.OFF);
                return;
            }
            Appender<ILoggingEvent> existing = logger.getAppender(APPENDER_NAME);
            if (existing != null && (appliedKeepDays != history || !existing.isStarted())) {
                logger.detachAppender(APPENDER_NAME);
                existing.stop();
                existing = null;
            }
            if (existing == null) {
                logger.addAppender(fileAppender(logger.getLoggerContext(), history));
                appliedKeepDays = history;
            }
            logger.setLevel(Level.INFO);
        } catch (Exception e) {
            log.error("送信結果ログを設定できませんでした", e);
        }
    }

    /**
     * 送信結果を 1 行で書きます。呼び出し前に {@link #apply(boolean, int)} します。
     *
     * @param message ステータスと本文
     */
    static void info(String message) {
        logger().info(message);
    }

    /**
     * 応答があったときのメッセージを返します。
     *
     * @param status HTTP ステータス
     * @param body 送った JSON
     * @return ログメッセージ
     */
    static String statusMessage(int status, String body) {
        return "status=" + status + " " + body;
    }

    /**
     * 応答が無いときのメッセージを返します。例外メッセージは含めません。
     *
     * @param errorType 例外の型
     * @param body 送ろうとした JSON
     * @return ログメッセージ
     */
    static String failureMessage(Class<?> errorType, String body) {
        String name = errorType == null ? "Exception" : errorType.getSimpleName();
        return "status=- error=" + name + " " + body;
    }

    private static Logger logger() {
        return (Logger) LoggerFactory.getLogger(LOGGER_NAME);
    }

    private static RollingFileAppender<ILoggingEvent> fileAppender(LoggerContext context, int history) {
        PatternLayoutEncoder encoder = new PatternLayoutEncoder();
        encoder.setContext(context);
        encoder.setPattern("%date{ISO8601} %msg%n");
        encoder.start();

        RollingFileAppender<ILoggingEvent> appender = new RollingFileAppender<>();
        appender.setContext(context);
        appender.setName(APPENDER_NAME);
        appender.setFile(FILE);
        appender.setEncoder(encoder);

        TimeBasedRollingPolicy<ILoggingEvent> policy = new TimeBasedRollingPolicy<>();
        policy.setContext(context);
        policy.setParent(appender);
        policy.setFileNamePattern(FILE_PATTERN);
        if (history > 0) {
            policy.setMaxHistory(history);
            policy.setCleanHistoryOnStart(true);
        }
        policy.start();

        appender.setRollingPolicy(policy);
        appender.start();
        return appender;
    }
}
