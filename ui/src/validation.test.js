import assert from 'node:assert/strict';
import { test } from 'node:test';
import { validateValue } from './validation.js';

test('accepts canonical integers across the signed 64-bit range', () => {
  for (const text of ['0', '7', '-7', '10', '9223372036854775807', '-9223372036854775808']) {
    assert.equal(validateValue(text), null, text);
  }
});

test('rejects anything that is not a canonical integer', () => {
  for (const text of ['', ' ', ' 5', '5\n', 'abc', '1.0', '1e3', '0x10', '1,000', '-', '--5', '+5', '05', '-05', '-0', '٥']) {
    assert.equal(typeof validateValue(text), 'string', JSON.stringify(text));
  }
});

test('rejects integers just outside the signed 64-bit range', () => {
  assert.match(validateValue('9223372036854775808'), /between/);
  assert.match(validateValue('-9223372036854775809'), /between/);
});
