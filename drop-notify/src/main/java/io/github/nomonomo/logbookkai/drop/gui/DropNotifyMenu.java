package io.github.nomonomo.logbookkai.drop.gui;

import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.MenuItem;
import javafx.stage.Window;

import logbook.plugin.gui.MainExtMenu;

import lombok.extern.slf4j.Slf4j;

/**
 * その他メニューからドロップ艦通知の設定を開きます。
 */
@Slf4j
public class DropNotifyMenu implements MainExtMenu {

    /** 本体に通知機能があるかを探すクラス名。バイトコードから参照しない。 */
    private static final String NOTIFICATIONS = "logbook.notify.Notifications";

    /**
     * その他メニューへドロップ艦通知の設定を足します。
     *
     * @return メニュー項目
     */
    @Override
    public MenuItem getContent() {
        MenuItem item = new MenuItem("ドロップ艦通知");
        item.setOnAction(_ -> {
            try {
                var popup = item.getParentPopup();
                Window owner = popup == null ? null : popup.getOwnerWindow();
                if (!notificationsPresent(DropNotifyMenu.class.getClassLoader())) {
                    log.error("通知機能が実装されていません");
                    showNotificationsMissing(owner);
                    return;
                }
                DropNotifyWindow.open(owner);
            } catch (Exception e) {
                log.error("設定の初期化に失敗しました", e);
            }
        });
        return item;
    }

    /**
     * 本体に通知機能があるかを返します。クラスの初期化はしません。
     */
    static boolean notificationsPresent(ClassLoader loader) {
        try {
            Class.forName(NOTIFICATIONS, false, loader);
            return true;
        } catch (ClassNotFoundException _) {
            return false;
        }
    }

    private static void showNotificationsMissing(Window owner) {
        Alert alert = new Alert(AlertType.ERROR);
        alert.setTitle("ドロップ艦通知");
        alert.setHeaderText(null);
        alert.setContentText("この航海日誌には通知機能が実装されていません。");
        if (owner != null) {
            alert.initOwner(owner);
        }
        alert.showAndWait();
    }
}
