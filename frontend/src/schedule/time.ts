export function timeText(ms: number, fast: boolean) {
  return new Intl.DateTimeFormat('uk-UA', {
    timeZone: 'Europe/Kyiv',
    hour: '2-digit',
    minute: '2-digit',
    ...(fast ? { second: '2-digit' } : {}),
    hourCycle: 'h23',
  }).format(ms)
}
export function dateText(ms: number) {
  return new Intl.DateTimeFormat('uk-UA', {
    timeZone: 'Europe/Kyiv',
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  }).format(ms)
}
export function dateTime(value: string | null | undefined) {
  const ms = value ? Date.parse(value) : NaN
  return Number.isFinite(ms)
    ? new Intl.DateTimeFormat('uk-UA', {
        timeZone: 'Europe/Kyiv',
        dateStyle: 'short',
        timeStyle: 'medium',
      }).format(ms)
    : '—'
}
export function windowStart(at: number, scale: number, offset: number) {
  if (scale !== 3600) {
    const block = 24 * scale * 1000
    return Math.floor(at / block) * block + offset * block
  }
  const date = new Date(at)
  date.setHours(0, 0, 0, 0)
  date.setDate(date.getDate() + offset)
  return date.getTime()
}
export function getSlots(start: number, scale: number) {
  if (scale !== 3600) return Array.from({ length: 7 }, (_, i) => start + i * 4 * scale * 1000)
  return Array.from({ length: 7 }, (_, i) => {
    const d = new Date(start)
    d.setHours(i * 4, 0, 0, 0)
    return d.getTime()
  })
}
