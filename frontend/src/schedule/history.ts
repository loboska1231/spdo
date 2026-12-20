import type { MachineStatus, Snapshot } from '../types'
import { statusLabel } from '../types'

export interface Segment {
  start: number
  end: number
  kind: MachineStatus | 'UNKNOWN'
  label: string
  predicted: boolean
}

// Порожні проміжки залишаємо порожніми. Черга містить лише поточний резерв.
export function readHistory(data: Snapshot) {
  const result = new Map<number, Segment[]>()
  for (const machine of data.machines) {
    const rows: Segment[] = []
    result.set(machine.id, rows)
    const entries = [...(data.history[machine.id] ?? [])]
    entries.sort((a, b) => Date.parse(a.startedAt) - Date.parse(b.startedAt))
    for (const entry of entries) {
      const stage = data.lifecycle.stages.find((s) => s.name === entry.stageName)
      const kind = stage ? (stage.type === 'WORK' ? 'WORKING' : 'MAINTENANCE') : 'UNKNOWN'
      const start = Date.parse(entry.startedAt)
      const end = entry.finishedAt ? Math.min(data.at, Date.parse(entry.finishedAt)) : data.at
      if (end > start)
        rows.push({
          start,
          end,
          kind,
          label: kind === 'WORKING' ? 'Працює' : entry.stageName,
          predicted: false,
        })
    }
    const kind = machine.status
    const queue = data.queue.find((q) => q.machineId === machine.id)
    const since = kind === 'RESERVE' ? queue?.createdAt : machine.stageStartedAt
    if (!since || kind === 'INACTIVE' || kind === 'WAITING_RESOURCE') continue
    const start = Math.max(Date.parse(since), rows.at(-1)?.end ?? 0)
    const label = kind === 'MAINTENANCE' ? machine.currentStage || 'ТО' : statusLabel[kind]
    if (start < data.at) rows.push({ start, end: data.at, kind, label, predicted: false })
  }
  return result
}
