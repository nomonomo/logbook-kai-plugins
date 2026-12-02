package io.github.nomonomo.logbookkai.slack.api;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonInclude;

/**
 * Slack Incoming Webhook の JSON 本文です。色は付けません。
 *
 * @param text 通知のフォールバック
 * @param blocks Block Kit
 */
@JsonInclude(JsonInclude.Include.NON_EMPTY)
public record SlackWebhookPayload(String text, List<Block> blocks) {

    /**
     * 1 ブロックです。
     *
     * @param type header または section
     * @param text 表示する文
     */
    public record Block(String type, Text text) {
    }

    /**
     * ブロックの文です。
     *
     * @param type plain_text または mrkdwn
     * @param text 表示する文
     */
    public record Text(String type, String text) {
    }
}
