package io.github.nomonomo.logbookkai.drop.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.concurrent.Executor;

import logbook.internal.ThreadManager;

import io.github.nomonomo.logbookkai.drop.bean.DropNotifyConfig;

import lombok.extern.slf4j.Slf4j;

/**
 * ドロップ情報を仮想スレッドで POST します。URL はログに出しません。
 */
@Slf4j
public final class DropIntakeClient {

    /** 送信元の名前。版はスラッシュの後ろに付ける */
    static final String PLUGIN_NAME = "logbook-kai-drop-notify";

    /**
     * 名前が解決しない受付先です。本番の受付先は https://api.kanlog.info/drop です。
     */
    private static final URI ENDPOINT = URI.create("https://api.kanlog.info.invalid/drop");

    private static final int NO_CONTENT = 204;

    private static final Duration REQUEST_TIMEOUT = Duration.ofSeconds(20);

    private static final DropIntakeClient SHARED = new DropIntakeClient();

    private final HttpClient client;

    private final Executor executor;

    /**
     * 共有のクライアントを返します。
     *
     * @return クライアント
     */
    public static DropIntakeClient shared() {
        return SHARED;
    }

    /**
     * 仮想スレッドで送るクライアントを作ります。
     */
    public DropIntakeClient() {
        this(
                HttpClient.newBuilder()
                        .connectTimeout(Duration.ofSeconds(10))
                        .build(),
                ThreadManager.getExecutorService());
    }

    DropIntakeClient(HttpClient client, Executor executor) {
        this.client = client;
        this.executor = executor;
    }

    /**
     * リクエストを送ります。呼び出し元のスレッドでは待ちません。
     *
     * @param request 本文
     */
    public void send(DropIntakeRequest request) {
        this.executor.execute(() -> this.post(request));
    }

    /**
     * プラグイン名に版を足した送信元を返します。版が無ければ名前だけです。
     *
     * @param version プラグインの版。無ければ null
     * @return Kc-Intake-Sender の値
     */
    static String sender(String version) {
        if (version == null || version.isBlank()) {
            return PLUGIN_NAME;
        }
        return PLUGIN_NAME + "/" + version.trim();
    }

    private void post(DropIntakeRequest request) {
        try {
            HttpRequest httpRequest = HttpRequest.newBuilder(ENDPOINT)
                    .timeout(REQUEST_TIMEOUT)
                    .header("Content-Type", "application/json")
                    .header("Kc-Intake-Sender", sender())
                    .POST(HttpRequest.BodyPublishers.ofString(request.body()))
                    .build();
            HttpResponse<String> response = this.client.send(httpRequest, HttpResponse.BodyHandlers.ofString());
            recordResult(DropSendLog.statusMessage(response.statusCode(), request.body()));
            if (response.statusCode() != NO_CONTENT) {
                log.error("ドロップ情報の送信に失敗しました status={}", response.statusCode());
            }
        } catch (Exception e) {
            recordResult(DropSendLog.failureMessage(e.getClass(), request.body()));
            log.error("ドロップ情報の送信に失敗しました", e);
        }
    }

    private static void recordResult(String message) {
        try {
            DropNotifyConfig config = DropNotifyConfig.get();
            boolean enabled = config != null && config.isLogResult();
            int keepDays = config == null ? 0 : config.keepDays();
            DropSendLog.apply(enabled, keepDays);
            if (enabled) {
                DropSendLog.info(message);
            }
        } catch (Exception e) {
            log.error("送信結果を記録できませんでした", e);
        }
    }

    private static String sender() {
        return sender(DropIntakeClient.class.getPackage().getImplementationVersion());
    }
}
