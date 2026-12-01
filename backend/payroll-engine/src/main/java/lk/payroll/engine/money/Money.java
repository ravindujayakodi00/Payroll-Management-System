package lk.payroll.engine.money;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Objects;

/**
 * An immutable amount of money in one currency.
 *
 * <p>Rules (see CLAUDE.md): money is never a {@code double}. Every amount is held at the currency's
 * minor-unit scale (LKR = 2 decimals). Operations that can create extra decimals (multiplying by a
 * rate) require an explicit {@link RoundingMode}, so every rounding decision is visible in code and
 * traceable to a rule pack.
 */
public record Money(BigDecimal amount, Currency currency) implements Comparable<Money> {

  public static final Currency LKR = Currency.getInstance("LKR");

  public Money {
    Objects.requireNonNull(amount, "amount");
    Objects.requireNonNull(currency, "currency");
    int scale = currency.getDefaultFractionDigits();
    if (amount.stripTrailingZeros().scale() > scale) {
      throw new IllegalArgumentException(
          "Amount " + amount + " has more decimals than " + currency + " allows (" + scale + ")");
    }
    amount = amount.setScale(scale, RoundingMode.UNNECESSARY);
  }

  /** Creates an LKR amount from a decimal string, e.g. {@code Money.lkr("150000.00")}. */
  public static Money lkr(String amount) {
    return new Money(new BigDecimal(amount), LKR);
  }

  public static Money zero(Currency currency) {
    return new Money(BigDecimal.ZERO, currency);
  }

  /** Creates money from integer minor units (cents), the format used for storage. */
  public static Money ofMinor(long minorUnits, Currency currency) {
    return new Money(BigDecimal.valueOf(minorUnits, currency.getDefaultFractionDigits()), currency);
  }

  /** Integer minor units (cents) for storage. Exact; never rounds. */
  public long toMinor() {
    return amount.movePointRight(currency.getDefaultFractionDigits()).longValueExact();
  }

  public Money plus(Money other) {
    requireSameCurrency(other);
    return new Money(amount.add(other.amount), currency);
  }

  public Money minus(Money other) {
    requireSameCurrency(other);
    return new Money(amount.subtract(other.amount), currency);
  }

  /**
   * Multiplies by a rate (e.g. {@code 0.08} for EPF), rounding to the currency scale.
   *
   * @param rounding must come from the applicable rule pack, never chosen ad hoc
   */
  public Money times(BigDecimal rate, RoundingMode rounding) {
    Objects.requireNonNull(rate, "rate");
    Objects.requireNonNull(rounding, "rounding");
    BigDecimal result =
        amount.multiply(rate).setScale(currency.getDefaultFractionDigits(), rounding);
    return new Money(result, currency);
  }

  public boolean isNegative() {
    return amount.signum() < 0;
  }

  @Override
  public int compareTo(Money other) {
    requireSameCurrency(other);
    return amount.compareTo(other.amount);
  }

  private void requireSameCurrency(Money other) {
    Objects.requireNonNull(other, "other");
    if (!currency.equals(other.currency)) {
      throw new IllegalArgumentException(
          "Currency mismatch: " + currency + " vs " + other.currency);
    }
  }

  @Override
  public String toString() {
    return currency.getCurrencyCode() + " " + amount.toPlainString();
  }
}
