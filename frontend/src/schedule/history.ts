import type { MachineStatus, Snapshot } from '../types'
import { statusLabel } from '../types'

export interface Segment {
  start: number
  end: number
  kind: MachineStatus | 'UNKNOWN'
  label: string
  predicted: boolean
  inferred?: boolean
}

// Для старих машин без дати реєстрації відновлюємо лише початковий резерв.
export function readHistory(data: Snapshot) {
  const result = new Map<number, Segment[]>()
  let first = Infinity
  for (const history of Object.values(data.history)) {
    for (const entry of history)
      if (!entry.reserve) first = Math.min(first, Date.parse(entry.startedAt))
  }
  for (const machine of data.machines) {
    const rows: Segment[] = []
    result.set(machine.id, rows)
    const entries = [...(data.history[machine.id] ?? [])]
    entries.sort((a, b) => Date.parse(a.startedAt) - Date.parse(b.startedAt))
    if (
      !machine.registeredAt &&
      !machine.archived &&
      !data.historyErrors.includes(machine.id) &&
      entries.length &&
      !entries[0].reserve &&
      first < Date.parse(entries[0].startedAt)
    ) {
      rows.push({
        start: first,
        end: Date.parse(entries[0].startedAt),
        kind: 'RESERVE',
        label: 'Резерв',
        predicted: false,
        inferred: true,
      })
    }
    for (const entry of entries) {
      if (entry.reserve && entry.finishedAt) {
        rows.push({
          start: Date.parse(entry.startedAt),
          end: Date.parse(entry.finishedAt),
          kind: 'RESERVE',
          label: 'Резерв',
          predicted: false,
        })
        continue
      }
      const stage = data.lifecycle.stages.find((s) =>
        entry.stageId ? s.id === entry.stageId : s.name === entry.stageName,
      )
      const kind = stage ? (stage.type === 'WORK' ? 'WORKING' : 'MAINTENANCE') : 'UNKNOWN'
      const start = Date.parse(entry.startedAt)
      const end = entry.finishedAt ? Math.min(data.at, Date.parse(entry.finishedAt)) : data.at
      if (end > start)
        rows.push({
          start,
          end,
          kind,
          label: kind === 'WORKING' ? 'Працює' : (stage?.name ?? entry.stageName),
          predicted: false,
        })
    }
    const kind = machine.status
    const queue = data.queue.find((q) => q.machineId === machine.id)
    const since =
      kind === 'RESERVE' ? (queue?.createdAt ?? machine.registeredAt) : machine.stageStartedAt
    if (!since || kind === 'INACTIVE' || kind === 'WAITING_RESOURCE') continue
    const start = Math.max(Date.parse(since), rows.at(-1)?.end ?? 0)
    const label = kind === 'MAINTENANCE' ? machine.currentStage || 'ТО' : statusLabel[kind]
    if (start < data.at) rows.push({ start, end: data.at, kind, label, predicted: false })
  }
  return result
}
