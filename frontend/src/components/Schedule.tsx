import { useState } from 'react'
import type { Snapshot } from '../types'
import { Forecast } from '../schedule/Forecast'
import type { Segment } from '../schedule/history'
import { timeText, dateText } from '../schedule/time'
import { daySlots, stateAt } from '../schedule/day'

export function Schedule({ data }: { data: Snapshot }) {
  const [offset, setOffset] = useState(0)
  const slots = daySlots(data.at, offset)
  const start = slots[0]
  const { segments, warning } = new Forecast(data, 3600).run(slots[6])
  const maintenance = data.lifecycle.stages.filter((stage) => stage.type === 'MAINTENANCE')
  const colors = new Map(
    maintenance.map((stage, i) => [
      stage.name,
      'hsl(' +
        (55 - (13 * i) / Math.max(1, maintenance.length - 1)) +
        ' 94% ' +
        (87 - (33 * i) / Math.max(1, maintenance.length - 1)) +
        '%)',
    ]),
  )
  const columns = slots.slice(0, 6).map((from, i) => {
    const current = from <= data.at && data.at < slots[i + 1]
    const at = current ? data.at : from
    const cells = data.machines.map((m) => {
      const rows = segments.get(m.id) ?? []
      const state = stateAt(rows, at)
      const missing =
        !m.archived &&
        (!m.registeredAt || Date.parse(m.registeredAt) <= at) &&
        (!state || state.kind === 'UNKNOWN')
      return { state, rows, missing }
    })
    return {
      from,
      current,
      cells,
      count: cells.filter((cell) => cell.state?.kind === 'WORKING').length,
    }
  })
  const working = data.machines.filter((m) => m.status === 'WORKING').length
  const minimum = data.lifecycle.minWorkingCount
  const clock = (time: number) => timeText(time, false)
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
        <b>{dateText(start)} · Київ</b>
        <button aria-label="Наступний період" onClick={() => setOffset(offset + 1)}>
          ›
        </button>
        <button onClick={() => setOffset(0)}>Зараз</button>
      </div>
      <p>
        Стан на початок інтервалу, у поточній колонці — зараз. Наведіть курсор для перегляду
        змін.
      </p>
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
                  {clock(from)} – {i === 5 ? '24:00' : clock(slots[i + 1])}
                </th>
              ))}
            </tr>
          </thead>
          <tbody>
            {data.machines.map((m, index) => (
              <tr key={m.id} className={m.archived ? 'archive' : ''}>
                <th>{m.name}</th>
                {m.archived ? (
                  <td colSpan={6}>Архів</td>
                ) : (
                  columns.map((col, i) => (
                    <Cell
                      colors={colors}
                      key={col.from}
                      {...col.cells[index]}
                      from={col.from}
                      to={slots[i + 1]}
                    />
                  ))
                )}
              </tr>
            ))}
          </tbody>
          <tfoot>
            <tr>
              <th>Укомплектованість</th>
              {columns.map((col) => {
                const unknown = col.cells.some((c) => c.missing)
                const enough = col.count >= minimum
                const names = data.machines
                  .filter((_, i) => col.cells[i].state?.kind === 'WORKING')
                  .map((m) => m.name)
                return (
                  <td
                    key={col.from}
                    title={'Працюють: ' + (names.join(', ') || '—')}
                    className={enough ? 'ok' : unknown ? '' : 'deficit'}
                  >
                    {col.count} / {minimum}
                    {unknown && !enough
                      ? ' · невідомо'
                      : !enough
                        ? ' · бракує ' + (minimum - col.count)
                        : ''}
                  </td>
                )
              })}
            </tr>
          </tfoot>
        </table>
      </div>
      <footer>
        <span className="WORKING">Робота</span>
        {maintenance.map((s) => (
          <span key={s.id} style={{ background: colors.get(s.name) }}>
            {s.name}
          </span>
        ))}
        <span className="archive">Архів</span>
        <span className="RESERVE">Резерв</span>
        <span>* Прогноз</span>
        <span>≈ Відновлений резерв</span>— Немає даних
      </footer>
    </section>
  )
}

function Cell({
  colors,
  rows,
  from,
  to,
  state,
}: {
  colors: Map<string, string>
  state: Segment | undefined
  rows: Segment[]
  from: number
  to: number
}) {
  const parts = rows.filter((s) => s.start < to && s.end > from)

  const details = parts.map((s) => {
    const time =
      timeText(Math.max(from, s.start), true) + ' – ' + timeText(Math.min(to, s.end), true)
    return (
      time +
      ' ' +
      s.label +
      (s.inferred ? ' (відновлено за початком циклу)' : '') +
      (s.predicted ? ' (прогноз)' : '')
    )
  })
  return (
    <td title={details.join('\n')}>
      <i
        className={state?.kind}
        style={{
          backgroundColor: state?.kind === 'MAINTENANCE' ? colors.get(state.label) : undefined,
        }}
      />
      <span>
        {state?.label ?? '—'}
        {state?.inferred ? ' ≈' : state?.predicted ? ' *' : ''}
      </span>
    </td>
  )
}
