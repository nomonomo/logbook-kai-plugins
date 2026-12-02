package io.github.nomonomo.logbookkai.slack.bean;

import java.util.EnumSet;
import java.util.function.Supplier;

import logbook.bean.ConfigDefaults;
import logbook.internal.Config;

import lombok.Data;

/**
 * Slack 通知の設定。出す種別は {@link #notify} にまとめる。色は持たない。
 */
@Data
public class SlackConfig implements ConfigDefaults {

    /**
     * Slack で出す通知。既定のオンオフを持つ。
     */
    public enum Kind {
        /** 遠征完了 */
        MISSION("遠征完了時", true),
        /** 遠征開始 */
        MISSION_STARTED("遠征開始（第二〜第四艦隊）", true),
        /** 入渠完了 */
        NDOCK("入渠完了時", true),
        /** 遠征条件を満たしていない */
        MISSION_CONDITION("遠征条件が満たされていない場合", false),
        /** 母港給糧 */
        PORT_SUPPLY("母港給糧完了予定時刻", true),
        /** 疲労回復 */
        COND("疲労回復予定時刻", false),
        /** 出撃時の大破 */
        BADLY_SORTIE("出撃時に大破艦がいる場合", false),
        /** 進撃時の大破 */
        BADLY_ADVANCE("進撃時に大破艦がいる場合", false),
        /** ギミック */
        GIMMICK("ギミックの達成", false),
        /** ラストダンス */
        LAST_DANCE("ラストダンス", false);

        private final String label;

        private final boolean enabledByDefault;

        Kind(String label, boolean enabledByDefault) {
            this.label = label;
            this.enabledByDefault = enabledByDefault;
        }

        /**
         * 設定画面の表示名を返します。
         *
         * @return 表示名
         */
        public String label() {
            return this.label;
        }

        /**
         * 初期状態で通知するかを返します。
         *
         * @return 通知するなら true
         */
        public boolean enabledByDefault() {
            return this.enabledByDefault;
        }
    }

    /** 通知全体を使う。オフなら URL があっても送らない */
    private boolean enable = true;

    /** Incoming Webhook URL */
    private String incomingWebhookUrl = "";

    /** 通知する種別 */
    private EnumSet<Kind> notify = defaultNotify();

    /**
     * その種別を通知するかを返します。
     *
     * @param kind 種別
     * @return 通知するなら true
     */
    public boolean notifies(Kind kind) {
        return this.notify != null && this.notify.contains(kind);
    }

    /**
     * その種別の通知を切り替えます。
     *
     * @param kind 種別
     * @param enabled 通知するなら true
     */
    public void setNotifies(Kind kind, boolean enabled) {
        if (this.notify == null) {
            this.notify = EnumSet.noneOf(Kind.class);
        }
        if (enabled) {
            this.notify.add(kind);
        } else {
            this.notify.remove(kind);
        }
    }

    /**
     * 未設定の通知種別へ初期値を入れます。
     */
    @Override
    public void applyDefaults() {
        if (this.notify == null) {
            this.notify = defaultNotify();
        }
    }

    /**
     * プラグインのクラスローダで設定を読みます。
     *
     * @return 設定
     */
    public static SlackConfig get() {
        return load(() -> Config.getDefault().get(SlackConfig.class, SlackConfig::new));
    }

    /**
     * 読み込み済みの設定を書き込みます。
     */
    public static void store() {
        load(() -> {
            Config.getDefault().store(SlackConfig.class);
            return null;
        });
    }

    private static <T> T load(Supplier<T> action) {
        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(SlackConfig.class.getClassLoader());
        try {
            return action.get();
        } finally {
            Thread.currentThread().setContextClassLoader(previous);
        }
    }

    private static EnumSet<Kind> defaultNotify() {
        EnumSet<Kind> kinds = EnumSet.noneOf(Kind.class);
        for (Kind kind : Kind.values()) {
            if (kind.enabledByDefault()) {
                kinds.add(kind);
            }
        }
        return kinds;
    }
}
