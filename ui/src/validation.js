const MIN = -(2n ** 63n);
const MAX = 2n ** 63n - 1n;

/** Returns a message explaining why the text is not a valid stack value, or null if it is valid. */
export function validateValue(text) {
  if (text === '') {
    return 'Enter a whole number to push.';
  }
  if (!/^[+-]?[0-9]+$/.test(text)) {
    return 'Only whole numbers are allowed, for example 42 or -7.';
  }
  if (!/^(0|-?[1-9][0-9]*)$/.test(text)) {
    return 'Write the number without a "+", leading zeros or "-0".';
  }
  const value = BigInt(text);
  if (value < MIN || value > MAX) {
    return `The number must be between ${MIN} and ${MAX}.`;
  }
  return null;
}
