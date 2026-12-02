package io.github.nomonomo.logbookkai.drop.gui;

import javafx.scene.control.MenuItem;

import logbook.plugin.gui.MainExtMenu;

import lombok.extern.slf4j.Slf4j;

/**
 * その他メニューからドロップ艦通知の設定を開きます。
 */
@Slf4j
public class DropNotifyMenu implements MainExtMenu {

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
                DropNotifyWindow.open(popup == null ? null : popup.getOwnerWindow());
            } catch (Exception e) {
                log.error("設定の初期化に失敗しました", e);
            }
        });
        return item;
    }
}
