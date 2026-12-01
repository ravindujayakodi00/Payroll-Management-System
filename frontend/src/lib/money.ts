/**
 * Display-only money formatting. The backend sends amounts as integer minor units (cents) in a
 * string, e.g. "123456" = LKR 1,234.56. The frontend NEVER calculates money (see CLAUDE.md);
 * it only formats what the API returns, using string operations so no precision is lost.
 */
export function formatMinorUnits(minor: string, currency = "LKR", fractionDigits = 2): string {
  if (!/^-?\d+$/.test(minor)) {
    throw new Error(`Invalid minor-unit amount: ${minor}`);
  }
  const negative = minor.startsWith("-");
  const digits = (negative ? minor.slice(1) : minor).padStart(fractionDigits + 1, "0");
  const whole = digits.slice(0, digits.length - fractionDigits).replace(/^0+(?=\d)/, "");
  const fraction = digits.slice(digits.length - fractionDigits);
  const groupedWhole = whole.replace(/\B(?=(\d{3})+(?!\d))/g, ",");
  const isZero = /^0*$/.test(digits);
  return `${negative && !isZero ? "-" : ""}${currency} ${groupedWhole}.${fraction}`;
}
