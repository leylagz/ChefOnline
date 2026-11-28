package com.chefonline.enums;

import java.math.BigDecimal;

public enum Difficulty {

    EASY("0.20"),
    MEDIUM("0.50"),
    HARD("1.00"),
    VERY_HARD("1.50");

    private final BigDecimal reward;

    Difficulty(String reward) {
        this.reward = new BigDecimal(reward);
    }

    public BigDecimal getReward() {
        return reward;
    }
}
