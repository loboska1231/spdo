import { useState } from 'react'
import type { Snapshot } from '../types'
import { Forecast } from '../schedule/Forecast'
import type { Segment } from '../schedule/history'
import { timeText, dateText, windowStart, getSlots } from '../schedule/time'

const configured = Number(import.meta.env.VITE_SECONDS_PER_HOUR)
const defaultScale = configured >= 1 ? configured : 3600

export function Schedule({ data }: { data: Snapshot }) {
  const [scale, setScale] = useState(defaultScale)
  const [offset, setOffset] = useState(0)
  const fast = scale !== 3600
  const start = windowStart(data.at, scale, offset)
  const slots = getSlots(start, scale)
  const { segments, warning } = new Forecast(data, scale).run(slots[6])
  const working = data.machines.filter((m) => m.status === 'WORKING').length
  const minimum = data.lifecycle.minWorkingCount
  const clock = (time: number) => timeText(time, fast)
  return (
    <section>
      <div className="row">
        <h1>Графік машин</h1>
        <span>
          Оновлено {dateText(data.at)} · {timeText(data.at, true)}
        </span>
      </div>
      <div className="stats">
        <b className={working < minimum ? 'danger' : ''}>
          У роботі {working} / {minimum} мін.
        </b>
        <span>У резерві {data.queue.length}</span>
        <span>
          Вільних працівників {data.resources.freeEmployees} з{' '}
          {data.resources.availableEmployees}
        </span>
      </div>
      <div className="row controls">
        <button aria-label="Попередній період" onClick={() => setOffset(offset - 1)}>
          ‹
        </button>
        <b>
          {dateText(start)} {fast && clock(start)}
        </b>
        <button aria-label="Наступний період" onClick={() => setOffset(offset + 1)}>
          ›
        </button>
        <button onClick={() => setOffset(0)}>Зараз</button>
        <select
          aria-label="Масштаб прогнозу"
          value={scale}
          onChange={(e) => {
            setScale(Number(e.target.value))
            setOffset(0)
          }}
        >
          <option value={3600}>Фіксовано по 4</option>
          <option value={1800}>2 години</option>
          <option value={900}>1 година</option>
          <option value={450}>30 хвилин</option>
          {defaultScale !== 900 && defaultScale !== 3600 && (
            <option value={defaultScale}>{defaultScale} с = 1 год</option>
          )}
        </select>
      </div>
      {fast && <p>Масштаб графіка має збігатися з налаштуванням сервера.</p>}
      {warning && <p>{warning}</p>}
      {data.historyErrors.length > 0 && (
        <p role="alert">Не завантажено історію машин з ID {data.historyErrors.join(', ')}</p>
      )}
      <div className="scroll">
        <table className="timeline">
          <thead>
            <tr>
              <th>Машина</th>
              {slots.slice(0, 6).map((from, i) => (
                <th
                  key={from}
                  className={from <= data.at && slots[i + 1] > data.at ? 'now' : ''}
                >
                  {clock(from)} – {clock(slots[i + 1])}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {data.machines.map((m) => (
              <tr key={m.id}>
                <th>{m.name}</th>
                {slots.slice(0, 6).map((from, i) => (
                  <Cell
                    key={from}
                    rows={segments.get(m.id) ?? []}
                    from={from}
                    to={slots[i + 1]}
                  />
                ))}
              </tr>
            ))}
          </tbody>
        </table>
      </div>
      <footer>
        <span className="WORKING">Робота</span>
        <span className="MAINTENANCE">ТО</span>
        <span className="RESERVE">Резерв</span>
        <span className="forecast">Прогноз</span>— Немає даних
      </footer>
    </section>
  )
}

function Cell({ rows, from, to }: { rows: Segment[]; from: number; to: number }) {
  const parts = rows.filter((s) => s.start < to && s.end > from)
  const labels = [...new Set(parts.map((s) => s.label))]
  const details = parts.map((s) => {
    const time =
      timeText(Math.max(from, s.start), true) + ' – ' + timeText(Math.min(to, s.end), true)
    return time + ' ' + s.label + (s.predicted ? ' (прогноз)' : '')
  })
  return (
    <td title={details.join('\n')}>
      {parts.map((s, index) => {
        const start = Math.max(from, s.start)
        const end = Math.min(to, s.end)
        const left = ((start - from) / (to - from)) * 100
        const width = ((end - start) / (to - from)) * 100
        return (
          <i
            key={index}
            className={s.kind + (s.predicted ? ' forecast' : '')}
            style={{ left: left + '%', width: width + '%' }}
          />
        )
      })}
      <span>{labels.join(' -->' ) || '—'}</span>
    </td>
  )
}
