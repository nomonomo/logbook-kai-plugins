package io.github.nomonomo.logbookkai.drop.bean;

import java.util.function.Supplier;

import logbook.bean.ConfigDefaults;
import logbook.internal.Config;

import lombok.Data;

/**
 * ドロップ艦通知の設定です。初期状態では送りません。
 */
@Data
public class DropNotifyConfig implements ConfigDefaults {

    /** 日別ログを残す初期日数 */
    public static final int DEFAULT_KEEP_DAYS = 30;

    /** ドロップ情報を送る。初期値はオフ */
    private boolean enable = false;

    /** 送信結果をログへ出す。初期値はオフ */
    private boolean logResult = false;

    /** 日別ログを残す日数。期限なしのときは使わない */
    private int logKeepDays = DEFAULT_KEEP_DAYS;

    /** 日別ログを消さない */
    private boolean logKeepUnlimited = false;

    /**
     * 未設定の項目へ初期値を入れます。boolean の初期値はフィールド宣言です。
     */
    @Override
    public void applyDefaults() {
        if (this.logKeepDays < 1) {
            this.logKeepDays = DEFAULT_KEEP_DAYS;
        }
    }

    /**
     * 日別ログを残す日数を返します。期限なしのときは 0 です。
     *
     * @return 残す日数。消さないときは 0
     */
    public int keepDays() {
        if (this.logKeepUnlimited) {
            return 0;
        }
        if (this.logKeepDays < 1) {
            return DEFAULT_KEEP_DAYS;
        }
        return this.logKeepDays;
    }

    /**
     * プラグインのクラスローダで設定を読みます。
     *
     * @return 設定
     */
    public static DropNotifyConfig get() {
        return load(() -> Config.getDefault().get(DropNotifyConfig.class, DropNotifyConfig::new));
    }

    /**
     * 読み込み済みの設定を書き込みます。
     */
    public static void store() {
        load(() -> {
            Config.getDefault().store(DropNotifyConfig.class);
            return null;
        });
    }

    private static <T> T load(Supplier<T> action) {
        ClassLoader previous = Thread.currentThread().getContextClassLoader();
        Thread.currentThread().setContextClassLoader(DropNotifyConfig.class.getClassLoader());
        try {
            return action.get();
        } finally {
            Thread.currentThread().setContextClassLoader(previous);
        }
    }
}
