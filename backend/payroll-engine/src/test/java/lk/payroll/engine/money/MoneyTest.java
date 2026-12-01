package lk.payroll.engine.money;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import org.junit.jupiter.api.Test;

class MoneyTest {

  private static final Currency USD = Currency.getInstance("USD");

  @Test
  void normalisesAmountToCurrencyScale() {
    assertThat(Money.lkr("100").amount()).isEqualByComparingTo("100.00");
    assertThat(Money.lkr("100").amount().scale()).isEqualTo(2);
  }

  @Test
  void rejectsMoreDecimalsThanTheCurrencyAllows() {
    assertThatThrownBy(() -> Money.lkr("10.005"))
        .isInstanceOf(IllegalArgumentException.class)
        .hasMessageContaining("more decimals");
  }

  @Test
  void acceptsTrailingZerosBeyondScale() {
    assertThat(Money.lkr("10.500")).isEqualTo(Money.lkr("10.50"));
  }

  @Test
  void rejectsNulls() {
    assertThatThrownBy(() -> new Money(null, Money.LKR)).isInstanceOf(NullPointerException.class);
    assertThatThrownBy(() -> new Money(BigDecimal.ONE, null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void addsAndSubtracts() {
    Money basic = Money.lkr("100000.00");
    Money allowance = Money.lkr("20000.50");

    assertThat(basic.plus(allowance)).isEqualTo(Money.lkr("120000.50"));
    assertThat(basic.minus(allowance)).isEqualTo(Money.lkr("79999.50"));
  }

  @Test
  void epfEmployeeContributionExample() {
    // TC-PAY-010: EPF base 120,000 x 8% = 9,600
    Money epfBase = Money.lkr("120000.00");

    assertThat(epfBase.times(new BigDecimal("0.08"), RoundingMode.HALF_UP))
        .isEqualTo(Money.lkr("9600.00"));
  }

  @Test
  void timesRoundsWithTheGivenRoundingMode() {
    Money amount = Money.lkr("0.05");
    BigDecimal half = new BigDecimal("0.5"); // 0.025 before rounding

    assertThat(amount.times(half, RoundingMode.HALF_UP)).isEqualTo(Money.lkr("0.03"));
    assertThat(amount.times(half, RoundingMode.HALF_EVEN)).isEqualTo(Money.lkr("0.02"));
    assertThat(amount.times(half, RoundingMode.DOWN)).isEqualTo(Money.lkr("0.02"));
  }

  @Test
  void timesRequiresRateAndRounding() {
    Money amount = Money.lkr("1.00");
    assertThatThrownBy(() -> amount.times(null, RoundingMode.HALF_UP))
        .isInstanceOf(NullPointerException.class);
    assertThatThrownBy(() -> amount.times(BigDecimal.ONE, null))
        .isInstanceOf(NullPointerException.class);
  }

  @Test
  void convertsToAndFromMinorUnits() {
    assertThat(Money.lkr("1234.56").toMinor()).isEqualTo(123456L);
    assertThat(Money.ofMinor(123456L, Money.LKR)).isEqualTo(Money.lkr("1234.56"));
  }

  @Test
  void zeroAndNegative() {
    assertThat(Money.zero(Money.LKR).isNegative()).isFalse();
    assertThat(Money.lkr("-0.01").isNegative()).isTrue();
  }

  @Test
  void comparesAmounts() {
    assertThat(Money.lkr("30000.00")).isLessThan(Money.lkr("30000.01"));
    assertThat(Money.lkr("30000.00").compareTo(Money.lkr("30000"))).isZero();
  }

  @Test
  void refusesToMixCurrencies() {
    Money lkr = Money.lkr("1.00");
    Money usd = new Money(BigDecimal.ONE, USD);

    assertThatThrownBy(() -> lkr.plus(usd)).hasMessageContaining("Currency mismatch");
    assertThatThrownBy(() -> lkr.minus(usd)).hasMessageContaining("Currency mismatch");
    assertThatThrownBy(() -> lkr.compareTo(usd)).hasMessageContaining("Currency mismatch");
    assertThatThrownBy(() -> lkr.plus(null)).isInstanceOf(NullPointerException.class);
  }

  @Test
  void printsCurrencyAndPlainAmount() {
    assertThat(Money.lkr("1500000")).hasToString("LKR 1500000.00");
  }
}
