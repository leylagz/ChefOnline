package com.chefonline.dto.wallet;

import java.math.BigDecimal;

public record WalletResponse(

        BigDecimal balance,

        BigDecimal reservedBalance,

        String currency

) {
}
