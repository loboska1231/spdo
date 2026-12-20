import { test } from 'vitest'
import assert from 'node:assert/strict'
import { fixture } from './fixture'
import { Forecast } from '../src/schedule/Forecast'
import { validDuration } from '../src/rules'
test('Ротація 48/40 та черга резерву', () => {
  const fixed = Date.parse('2026-12-20T10:00:00Z')
  const data = fixture(fixed)
  const t = new Forecast(data, 1).run(fixed + 192_000)
  assert.equal(t.warning, null)
  const kind = (id: number, sec: number, result = t) =>
    result.segments
      .get(id)
      ?.find((s) => s.start <= fixed + sec * 1000 && s.end > fixed + sec * 1000)?.kind
  assert.equal(kind(1, 0), 'WORKING')
  assert.equal(kind(5, 0), 'RESERVE')
  assert.equal(kind(1, 48), 'MAINTENANCE')
  assert.equal(kind(5, 48), 'WORKING')
  assert.equal(kind(1, 88), 'RESERVE')
  assert.equal(kind(1, 96), 'WORKING')
  assert.equal(kind(5, 96), 'MAINTENANCE')
  for (let i = 0; i < 192; i++)
    assert.equal(
      Array.from({ length: 8 }, (_, m) => kind(m + 1, i)).filter((x) => x === 'WORKING')
        .length,
      4,
    )
  const limited = new Forecast(fixture(fixed, 2), 1).run(fixed + 120_000)
  assert.equal(
    Array.from({ length: 8 }, (_, m) => kind(m + 1, 70, limited)).filter(
      (x) => x === 'WAITING_RESOURCE',
    ).length,
    3,
  )
  assert.ok(
    Array.from({ length: 8 }, (_, m) => kind(m + 1, 97, limited)).filter(
      (x) => x === 'WORKING',
    ).length < 4,
  )
})
test('Тривалість кратна 4', () => {
  assert.equal(validDuration(4), true)
  assert.equal(validDuration(48), true)
  assert.equal(validDuration(40), true)
  assert.equal(validDuration(10), false)
  assert.equal(validDuration(0), false)
  assert.equal(validDuration(8.5), false)
})
