package com.quickbite.shared.web;

import com.quickbite.shared.Money;

public record MoneyDto(String amount, String currency) {
    public static MoneyDto of (Money money) {
        return new MoneyDto(money.amount().toPlainString(), money.currency().getCurrencyCode());
    }
}
