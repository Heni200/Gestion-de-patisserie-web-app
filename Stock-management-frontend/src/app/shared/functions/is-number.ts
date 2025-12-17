/**
 * Returns true if the value is a real number (not NaN).
 * Acts as a type-guard: the compiler knows `value` is a number in the true branch.
 *
 * @author Zied DAMMAK
 */
export function isNumber(value: unknown): value is number {
  return typeof value === 'number' && !Number.isNaN(value);
}
