package io.github.nomonomo.logbookkai.slack.gui;

import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

import java.util.EnumMap;

import io.github.nomonomo.logbookkai.slack.api.SlackFormatter;
import io.github.nomonomo.logbookkai.slack.api.SlackWebhookClient;
import io.github.nomonomo.logbookkai.slack.bean.SlackConfig;
import io.github.nomonomo.logbookkai.slack.bean.SlackConfig.Kind;

/**
 * Slack の設定画面です。色の指定はありません。
 */
public final class SlackConfigWindow {

    private SlackConfigWindow() {
    }

    /**
     * 設定画面を開きます。
     *
     * @param owner 親ウィンドウ。無ければ null
     */
    public static void open(Window owner) {
        SlackConfig config = SlackConfig.get();
        CheckBox enable = new CheckBox("Slack通知を使用する");
        enable.setMnemonicParsing(false);
        enable.setSelected(config.isEnable());

        TextField url = new TextField(config.getIncomingWebhookUrl() == null ? "" : config.getIncomingWebhookUrl());
        url.setPromptText("Incoming Webhook URL");

        EnumMap<Kind, CheckBox> boxes = new EnumMap<>(Kind.class);
        VBox kinds = new VBox(6);
        for (Kind kind : Kind.values()) {
            CheckBox box = new CheckBox(kind.label());
            box.setMnemonicParsing(false);
            box.setSelected(config.notifies(kind));
            boxes.put(kind, box);
            kinds.getChildren().add(box);
        }

        Button test = new Button("テスト送信");
        Button ok = new Button("OK");
        Button cancel = new Button("キャンセル");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox footer = new HBox(10, spacer, ok, cancel);

        VBox root = new VBox(12,
                enable,
                new Label("Webhook URL"),
                url,
                test,
                kinds,
                footer);
        root.setPadding(new Insets(12));
        root.setPrefWidth(480);

        Stage stage = new Stage();
        stage.initModality(Modality.WINDOW_MODAL);
        if (owner != null) {
            stage.initOwner(owner);
        }
        stage.setTitle("Slackの設定");
        stage.setScene(new Scene(root));

        test.setOnAction(event -> sendTest(stage, test, url.getText()));
        ok.setOnAction(event -> {
            save(config, enable, url, boxes);
            stage.close();
        });
        cancel.setOnAction(event -> stage.close());
        stage.show();
    }

    private static void save(SlackConfig config, CheckBox enable, TextField url, EnumMap<Kind, CheckBox> boxes) {
        config.setEnable(enable.isSelected());
        config.setIncomingWebhookUrl(url.getText() == null ? "" : url.getText().trim());
        for (Kind kind : Kind.values()) {
            config.setNotifies(kind, boxes.get(kind).isSelected());
        }
        SlackConfig.store();
    }

    private static void sendTest(Stage stage, Button test, String url) {
        if (url == null || url.isBlank()) {
            alert(stage, AlertType.WARNING, "Webhook URL を入力してください");
            return;
        }
        test.setDisable(true);
        SlackWebhookClient.shared().send(new SlackFormatter().formatTest(url.trim()),
                response -> Platform.runLater(() -> {
                    test.setDisable(false);
                    alert(stage, AlertType.INFORMATION, "テスト通知を送信しました");
                }),
                error -> Platform.runLater(() -> {
                    test.setDisable(false);
                    alert(stage, AlertType.ERROR, "テスト通知の送信に失敗しました");
                }));
    }

    private static void alert(Stage stage, AlertType type, String message) {
        Alert alert = new Alert(type);
        alert.initOwner(stage);
        alert.setTitle("Slack");
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
