package ru.fastdelivery.domain.common.price;

import ru.fastdelivery.domain.common.currency.Currency;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * @param amount   значение цены
 * @param currency валюта цены
 */
public record Price(
        BigDecimal amount,
        Currency currency) {

    private static final int KOPECK_SCALE = 2;

    public Price {
        if (isLessThanZero(amount)) {
            throw new IllegalArgumentException("Price Amount cannot be below Zero!");
        }
    }

    private static boolean isLessThanZero(BigDecimal price) {
        return BigDecimal.ZERO.compareTo(price) > 0;
    }

    public Price multiply(BigDecimal amount) {
        return new Price(amount.multiply(this.amount), this.currency);   // было this.amount.multiply(amount)
    }

    public Price max(Price price) {
        if (!currency.equals(price.currency)) {
            throw new IllegalArgumentException("Cannot compare Prices in difference Currency!");
        }
        return new Price(this.amount.max(price.amount), this.currency);
    }

    /**
     * Стоимость, округлённая до одной копейки в большую сторону.
     *
     * @return округлённая стоимость
     */
    public Price roundUpToKopeck() {
        return new Price(amount.setScale(KOPECK_SCALE, RoundingMode.CEILING), currency);
    }
}
