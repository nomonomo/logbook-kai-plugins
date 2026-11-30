package io.github.nomonomo.logbookkai.drop;

import java.io.StringWriter;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import jakarta.json.Json;
import jakarta.json.JsonArrayBuilder;
import jakarta.json.JsonObjectBuilder;
import jakarta.json.JsonWriter;

import logbook.notify.Notification;
import logbook.notify.NotificationListener;
import logbook.notify.ShipDropped;
import logbook.notify.ShipDropped.DroppedItem;

import io.github.nomonomo.logbookkai.drop.api.DropIntakeClient;
import io.github.nomonomo.logbookkai.drop.api.DropIntakeRequest;
import io.github.nomonomo.logbookkai.drop.bean.DropNotifyConfig;

import lombok.extern.slf4j.Slf4j;

/**
 * ドロップ艦通知を kc-intake の DropData にします。
 * 送信がオンのときだけ外部へ送り、JSON は debug ログへ残します。
 * 版とサーバ番号はここで作ります。
 */
@Slf4j(topic = "logbook.notify.drop")
public final class DropNotifyLogListener implements NotificationListener {

    /** DropData の版 */
    static final int VERSION = 1;

    /** ホスト名の先頭。w11t.kancolle-server.com の 11 */
    private static final Pattern SERVER_HOST = Pattern.compile("^w(\\d{1,2})t(?:\\.|$)", Pattern.CASE_INSENSITIVE);

    /**
     * ドロップ艦通知を debug ログへ書き、送信がオンなら外部へ送ります。
     *
     * @param event 通知
     */
    @Override
    public void onNotify(Notification event) {
        if (!(event instanceof ShipDropped dropped)) {
            return;
        }
        log.debug("{}", toJson(dropped));
        String body = toBody(DropNotifyConfig.get(), dropped);
        if (body != null) {
            DropIntakeClient.shared().send(new DropIntakeRequest(body));
        }
    }

    /**
     * 送る JSON 配列を作ります。オフ、または艦 ID が -2 のときは送りません。
     *
     * @param config 設定
     * @param dropped ドロップ艦
     * @return 本文。送らないときは null
     */
    static String toBody(DropNotifyConfig config, ShipDropped dropped) {
        if (config == null || !config.isEnable() || dropped.dropShipId() == -2) {
            return null;
        }
        return "[" + toJson(dropped) + "]";
    }

    /**
     * 通知を DropData の JSON にします。
     *
     * @param dropped ドロップ艦
     * @return DropData
     */
    static String toJson(ShipDropped dropped) {
        JsonObjectBuilder object = Json.createObjectBuilder()
                .add("v", VERSION)
                .add("mid", dropped.mapArea() * 10 + dropped.mapNo())
                .add("cno", dropped.cell())
                .add("efm", dropped.enemyFormation())
                .add("mlv", dropped.difficulty())
                .add("sid", dropped.dropShipId())
                .add("ocnt", dropped.ownedShipCount())
                .add("rank", dropped.rank())
                .add("es1", ids(dropped.enemyShips()));
        if (dropped.enemyCombinedShips() != null) {
            object.add("es2", ids(dropped.enemyCombinedShips()));
        }
        object.add("dt", dropped.endedAt())
                .add("srv", serverId(dropped.host()));
        if (dropped.items() != null) {
            JsonArrayBuilder items = Json.createArrayBuilder();
            for (DroppedItem item : dropped.items()) {
                JsonObjectBuilder one = Json.createObjectBuilder()
                        .add("id", item.itemId())
                        .add("ocnt", item.ownedCount());
                if (item.count() != null) {
                    one.add("cnt", item.count());
                }
                items.add(one);
            }
            object.add("its", items);
        }
        StringWriter writer = new StringWriter();
        try (JsonWriter json = Json.createWriter(writer)) {
            json.writeObject(object.build());
        }
        return writer.toString();
    }

    /**
     * ホスト名の wXXt からサーバ番号を取り出します。
     *
     * @param host ホスト名
     * @return 0 から 20 の番号。取れなければ空文字
     */
    static String serverId(String host) {
        if (host == null || host.isBlank()) {
            return "";
        }
        Matcher matcher = SERVER_HOST.matcher(host.trim());
        if (!matcher.find()) {
            return "";
        }
        int id = Integer.parseInt(matcher.group(1));
        if (id < 0 || id > 20) {
            return "";
        }
        return Integer.toString(id);
    }

    private static JsonArrayBuilder ids(List<Integer> ids) {
        JsonArrayBuilder array = Json.createArrayBuilder();
        for (Integer id : ids) {
            array.add(id.intValue());
        }
        return array;
    }
}
