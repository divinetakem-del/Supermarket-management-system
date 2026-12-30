package cm.isj.supergest.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

/** VAT arithmetic in whole FCFA. BigDecimal avoids the rounding errors of double. */
public final class Money {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private Money() {
    }

    /** VAT on an amount, rounded to the nearest franc. */
    public static long vat(long amount, BigDecimal rate) {
        return BigDecimal.valueOf(amount)
                .multiply(rate)
                .divide(HUNDRED, 0, RoundingMode.HALF_UP)
                .longValueExact();
    }
}
