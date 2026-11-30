package io.github.nomonomo.logbookkai.slack.api;

import java.util.ArrayList;
import java.util.List;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

/**
 * {@link SlackWebhookPayload} の組み立てと JSON 文字列化です。
 */
public final class SlackWebhookJson {

    private static final JsonMapper JSON = JsonMapper.builder().build();

    private SlackWebhookJson() {
    }

    /**
     * 見出しと本文のブロックを作ります。
     *
     * @param text フォールバック
     * @param title 見出し
     * @param description 本文。空なら見出しだけ
     * @return ペイロード
     */
    public static SlackWebhookPayload message(String text, String title, String description) {
        List<SlackWebhookPayload.Block> blocks = new ArrayList<>();
        blocks.add(header(title));
        if (description != null && !description.isEmpty()) {
            blocks.add(section(description));
        }
        return new SlackWebhookPayload(text, blocks);
    }

    /**
     * 見出しと艦隊ごとの欄を作ります。
     *
     * @param text フォールバック
     * @param title 見出し
     * @param fields 艦隊ごとの欄
     * @return ペイロード
     */
    public static SlackWebhookPayload messageWithFields(String text, String title, List<SlackField> fields) {
        List<SlackWebhookPayload.Block> blocks = new ArrayList<>();
        blocks.add(header(title));
        for (SlackField field : fields) {
            blocks.add(section("*" + field.name() + "*\n" + field.value()));
        }
        return new SlackWebhookPayload(text, blocks);
    }

    /**
     * JSON にします。
     *
     * @param payload ペイロード
     * @return JSON
     * @throws JacksonException 変換に失敗したとき
     */
    public static String write(SlackWebhookPayload payload) throws JacksonException {
        return JSON.writeValueAsString(payload);
    }

    private static SlackWebhookPayload.Block header(String title) {
        return new SlackWebhookPayload.Block("header", new SlackWebhookPayload.Text("plain_text", title));
    }

    private static SlackWebhookPayload.Block section(String mrkdwn) {
        return new SlackWebhookPayload.Block("section", new SlackWebhookPayload.Text("mrkdwn", mrkdwn));
    }
}
