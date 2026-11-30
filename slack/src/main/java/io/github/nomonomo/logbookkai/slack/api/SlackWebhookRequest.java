package io.github.nomonomo.logbookkai.slack.api;

/**
 * Slack Webhook へ送る確定済みリクエストです。URL はログに出しません。
 *
 * @param url Webhook URL
 * @param body JSON 本文
 * @param expectedStatus 成功とみなす HTTP ステータス
 * @param channelName ログに出すチャネル名
 */
public record SlackWebhookRequest(
        String url,
        String body,
        int expectedStatus,
        String channelName) {
}
