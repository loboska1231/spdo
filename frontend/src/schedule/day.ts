import type { Segment } from './history'
export const zone = 'Europe/Kyiv'
const kyiv = new Intl.DateTimeFormat('sv-SE', {
  timeZone: zone,
  year: 'numeric',
  month: '2-digit',
  day: '2-digit',
  hour: '2-digit',
  minute: '2-digit',
  second: '2-digit',
  hourCycle: 'h23',
})
function localStamp(ms: number) {
  return Date.parse(kyiv.format(ms).replace(' ', 'T') + 'Z')
}
// Convert each wall-clock boundary separately for daylight saving transitions.
export function daySlots(at: number, offset: number) {
  const midnight = Math.floor(localStamp(at) / 86400000) * 86400000 + offset * 86400000
  return Array.from({ length: 7 }, (_, i) => {
    const wall = midnight + i * 14400000
    let utc = wall
    for (let j = 0; j < 2; j++) utc += wall - localStamp(utc)
    return utc
  })
}
export function stateAt(rows: Segment[], at: number) {
  return rows.find((row) => row.start <= at && at < row.end)
}
