package com.chefonline.util;

import com.chefonline.enums.Unit;

import java.math.BigDecimal;
import java.text.Normalizer;
import java.util.Locale;

public final class InventoryUtils {

    private InventoryUtils() {
    }

    public static String normalizeName(String name) {

        return Normalizer.normalize(name, Normalizer.Form.NFC)
                .strip()
                .replaceAll("(?U)\\s+", " ")
                .toLowerCase(Locale.ROOT)
                .replace("i\u0307", "i");
    }

    public static BigDecimal normalizeQuantity(
            BigDecimal quantity, Unit unit) {

        return switch (unit) {
            case KILOGRAM, LITER ->
                    quantity.multiply(BigDecimal.valueOf(1000));

            default -> quantity;
        };
    }

    public static Unit normalizeUnit(Unit unit) {

        return switch (unit) {
            case KILOGRAM -> Unit.GRAM;
            case LITER -> Unit.MILLILITER;
            default -> unit;
        };
    }
}
