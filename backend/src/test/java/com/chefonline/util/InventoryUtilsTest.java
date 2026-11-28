package com.chefonline.util;

import com.chefonline.enums.Unit;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class InventoryUtilsTest {

    @Test
    void shouldNormalizeIngredientName() {

        assertEquals(
                "kartof",
                InventoryUtils.normalizeName("  KARTOF  ")
        );
    }

    @Test
    void shouldConvertKilogramToGram() {

        BigDecimal result =
                InventoryUtils.normalizeQuantity(
                        new BigDecimal("2"),
                        Unit.KILOGRAM
                );

        assertEquals(
                0,
                result.compareTo(new BigDecimal("2000"))
        );

        assertEquals(
                Unit.GRAM,
                InventoryUtils.normalizeUnit(Unit.KILOGRAM)
        );
    }

    @Test
    void shouldConvertLiterToMilliliter() {

        BigDecimal result =
                InventoryUtils.normalizeQuantity(
                        new BigDecimal("1.5"),
                        Unit.LITER
                );

        assertEquals(
                0,
                result.compareTo(new BigDecimal("1500"))
        );

        assertEquals(
                Unit.MILLILITER,
                InventoryUtils.normalizeUnit(Unit.LITER)
        );
    }
}
