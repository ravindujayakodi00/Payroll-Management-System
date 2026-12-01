package lk.payroll.engine.money;

import static org.assertj.core.api.Assertions.assertThat;

import net.jqwik.api.ForAll;
import net.jqwik.api.Property;
import net.jqwik.api.constraints.LongRange;

/** Property-based tests: invariants that must hold for thousands of random amounts. */
class MoneyPropertiesTest {

  private static final long LIMIT = 1_000_000_000_000L; // LKR 10 billion in cents

  @Property
  void additionIsCommutative(
      @ForAll @LongRange(min = -LIMIT, max = LIMIT) long a,
      @ForAll @LongRange(min = -LIMIT, max = LIMIT) long b) {
    Money x = Money.ofMinor(a, Money.LKR);
    Money y = Money.ofMinor(b, Money.LKR);

    assertThat(x.plus(y)).isEqualTo(y.plus(x));
  }

  @Property
  void subtractingWhatWasAddedRestoresTheOriginal(
      @ForAll @LongRange(min = -LIMIT, max = LIMIT) long a,
      @ForAll @LongRange(min = -LIMIT, max = LIMIT) long b) {
    Money x = Money.ofMinor(a, Money.LKR);
    Money y = Money.ofMinor(b, Money.LKR);

    assertThat(x.plus(y).minus(y)).isEqualTo(x);
  }

  @Property
  void minorUnitConversionIsLossless(@ForAll @LongRange(min = -LIMIT, max = LIMIT) long cents) {
    assertThat(Money.ofMinor(cents, Money.LKR).toMinor()).isEqualTo(cents);
  }
}
