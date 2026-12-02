package io.github.nomonomo.logbookkai.drop.gui;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar.ButtonData;
import javafx.scene.control.ButtonType;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Spinner;
import javafx.scene.control.SpinnerValueFactory.IntegerSpinnerValueFactory;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.awt.Desktop;
import java.net.URI;

import io.github.nomonomo.logbookkai.drop.api.DropSendLog;
import io.github.nomonomo.logbookkai.drop.bean.DropNotifyConfig;

import lombok.extern.slf4j.Slf4j;

/**
 * ドロップ艦通知の設定画面です。送信をオンにするときだけ確認します。
 */
@Slf4j
public final class DropNotifyWindow {

    private static final String SITE = "https://kanlog.info/";

    private static final String NOTICE_BEFORE = "このプラグインは外部にデータを送信します。送信先は ";

    private static final String NOTICE_AFTER = " （艦これドロップ情報集計サイト）です。"
            + "戦闘結果のドロップ艦、海域、セル、敵編成、勝利ランク、サーバ番号、時刻を送ります。"
            + "個人を特定する情報は含みません。";

    private static final String NOTICE = NOTICE_BEFORE + SITE + NOTICE_AFTER;

    private DropNotifyWindow() {
    }

    /**
     * 設定画面を開きます。
     *
     * @param owner 親ウィンドウ。無ければ null
     */
    public static void open(Window owner) {
        DropNotifyConfig config = DropNotifyConfig.get();
        CheckBox enable = new CheckBox("送信する");
        enable.setMnemonicParsing(false);
        enable.setSelected(config.isEnable());

        Hyperlink site = new Hyperlink(SITE);
        site.setPadding(Insets.EMPTY);
        site.setFocusTraversable(false);
        site.setOnAction(_ -> openSite());
        TextFlow notice = new TextFlow(new Text(NOTICE_BEFORE), site, new Text(NOTICE_AFTER));
        notice.setPrefWidth(456);

        CheckBox logResult = new CheckBox("送信結果をログに出す");
        logResult.setMnemonicParsing(false);
        logResult.setSelected(config.isLogResult());

        int shownDays = config.getLogKeepDays();
        if (shownDays < 1) {
            shownDays = DropNotifyConfig.DEFAULT_KEEP_DAYS;
        }
        if (shownDays > 3650) {
            shownDays = 3650;
        }
        Spinner<Integer> days = new Spinner<>(new IntegerSpinnerValueFactory(1, 3650, shownDays));
        days.setEditable(true);
        days.setPrefWidth(90);
        CheckBox unlimited = new CheckBox("期限なし");
        unlimited.setMnemonicParsing(false);
        unlimited.setSelected(config.isLogKeepUnlimited());
        days.setDisable(unlimited.isSelected());
        HBox keep = new HBox(8, new Label("日別ログの保持日数"), days, new Label("日"), unlimited);
        keep.setAlignment(Pos.CENTER_LEFT);

        VBox root = new VBox(12, enable, notice, logResult, keep);
        root.setPadding(new Insets(12));
        root.setPrefWidth(480);

        Stage stage = new Stage();
        stage.initModality(Modality.WINDOW_MODAL);
        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.setTitle("ドロップ艦通知");
        stage.setScene(new Scene(root));

        enable.setOnAction(_ -> toggle(stage, enable, config));
        logResult.setOnAction(_ -> storeLog(logResult, config));
        unlimited.setOnAction(_ -> storeKeep(unlimited, days, config));
        days.valueProperty().addListener((_, _, _) -> storeKeep(unlimited, days, config));
        DropSendLog.apply(config.isLogResult(), config.keepDays());
        stage.show();
    }

    private static void openSite() {
        try {
            Desktop.getDesktop().browse(URI.create(SITE));
        } catch (Exception e) {
            log.error("ブラウザを開けませんでした", e);
        }
    }

    private static void storeLog(CheckBox logResult, DropNotifyConfig config) {
        try {
            config.setLogResult(logResult.isSelected());
            DropNotifyConfig.store();
            DropSendLog.apply(config.isLogResult(), config.keepDays());
        } catch (Exception e) {
            log.error("設定を保存できませんでした", e);
        }
    }

    private static void storeKeep(CheckBox unlimited, Spinner<Integer> days, DropNotifyConfig config) {
        try {
            Integer value = days.getValue();
            config.setLogKeepDays(value == null ? DropNotifyConfig.DEFAULT_KEEP_DAYS : value.intValue());
            config.setLogKeepUnlimited(unlimited.isSelected());
            days.setDisable(unlimited.isSelected());
            DropNotifyConfig.store();
            DropSendLog.apply(config.isLogResult(), config.keepDays());
        } catch (Exception e) {
            log.error("設定を保存できませんでした", e);
        }
    }

    private static void toggle(Stage stage, CheckBox enable, DropNotifyConfig config) {
        try {
            if (enable.isSelected() && !confirm(stage)) {
                enable.setSelected(false);
                return;
            }
            config.setEnable(enable.isSelected());
            DropNotifyConfig.store();
        } catch (Exception e) {
            log.error("設定を保存できませんでした", e);
        }
    }

    private static boolean confirm(Stage stage) {
        Alert alert = new Alert(AlertType.CONFIRMATION);
        alert.initOwner(stage);
        alert.setTitle("ドロップ艦通知");
        alert.setHeaderText(null);
        alert.setContentText(NOTICE.strip() + "\n\nこの内容で送信をオンにしますか？");
        ButtonType send = new ButtonType("送信する", ButtonData.OK_DONE);
        ButtonType cancel = new ButtonType("キャンセル", ButtonData.CANCEL_CLOSE);
        alert.getButtonTypes().setAll(send, cancel);
        Button sendButton = (Button) alert.getDialogPane().lookupButton(send);
        Button cancelButton = (Button) alert.getDialogPane().lookupButton(cancel);
        alert.setOnShown(_ -> {
            sendButton.setDefaultButton(false);
            cancelButton.setDefaultButton(true);
        });
        return alert.showAndWait().orElse(cancel) == send;
    }
}
