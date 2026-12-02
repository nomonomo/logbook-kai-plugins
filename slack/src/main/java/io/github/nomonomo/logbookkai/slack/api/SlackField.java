package io.github.nomonomo.logbookkai.slack.api;

/**
 * 遠征開始の 1 艦隊です。
 *
 * @param name 艦隊名
 * @param value 遠征の内容
 */
public record SlackField(String name, String value) {
}
