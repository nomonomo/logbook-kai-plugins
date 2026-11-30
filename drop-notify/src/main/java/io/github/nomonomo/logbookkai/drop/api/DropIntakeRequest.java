package io.github.nomonomo.logbookkai.drop.api;

/**
 * kc-intake の /drop へ送る本文です。URL は持ちません。
 *
 * @param body DropData 1 件の JSON 配列
 */
public record DropIntakeRequest(String body) {
}
