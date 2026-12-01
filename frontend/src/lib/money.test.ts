import { describe, expect, it } from "vitest";
import { formatMinorUnits } from "./money";

describe("formatMinorUnits", () => {
  it("formats cents as LKR with thousands separators", () => {
    expect(formatMinorUnits("15000000")).toBe("LKR 150,000.00");
    expect(formatMinorUnits("123456")).toBe("LKR 1,234.56");
  });

  it("handles amounts below one rupee", () => {
    expect(formatMinorUnits("5")).toBe("LKR 0.05");
    expect(formatMinorUnits("0")).toBe("LKR 0.00");
  });

  it("handles negative amounts (e.g. recoveries)", () => {
    expect(formatMinorUnits("-960000")).toBe("-LKR 9,600.00");
    expect(formatMinorUnits("-0")).toBe("LKR 0.00");
  });

  it("keeps precision beyond JavaScript's safe integer range", () => {
    expect(formatMinorUnits("900719925474099312")).toBe("LKR 9,007,199,254,740,993.12");
  });

  it("rejects anything that is not an integer string", () => {
    expect(() => formatMinorUnits("12.5")).toThrow("Invalid minor-unit amount");
    expect(() => formatMinorUnits("abc")).toThrow("Invalid minor-unit amount");
  });
});
