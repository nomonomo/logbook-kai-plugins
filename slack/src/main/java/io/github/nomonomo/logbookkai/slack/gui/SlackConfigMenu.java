package io.github.nomonomo.logbookkai.slack.gui;

import javafx.scene.control.MenuItem;

import logbook.plugin.gui.MainExtMenu;

import lombok.extern.slf4j.Slf4j;

/**
 * その他メニューから Slack の設定を開きます。
 */
@Slf4j
public class SlackConfigMenu implements MainExtMenu {

    /**
     * その他メニューへ Slack の設定を足します。
     *
     * @return メニュー項目
     */
    @Override
    public MenuItem getContent() {
        MenuItem item = new MenuItem("Slack");
        item.setOnAction(event -> {
            try {
                var popup = item.getParentPopup();
                SlackConfigWindow.open(popup == null ? null : popup.getOwnerWindow());
            } catch (Exception e) {
                log.error("設定の初期化に失敗しました", e);
            }
        });
        return item;
    }
}
