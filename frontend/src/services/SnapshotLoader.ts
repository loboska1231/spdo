import type { Machine, Snapshot, StageHistory } from '../types'
import { api } from './PlannerApi'

// Один екземпляр зберігає історію машин вибраного циклу між оновленнями.
export class SnapshotLoader {
  private cache = new Map<number, { key: string; rows: StageHistory[] }>()

  async load(id: number, signal: AbortSignal): Promise<Snapshot> {
    const [lifecycle, all, queue, resources] = await Promise.all([
      api.lifecycle(id, signal),
      api.machines(signal),
      api.queue(id, signal),
      api.resources(id, signal),
    ])
    lifecycle.stages = (lifecycle.stages ?? []).sort((a, b) => a.orderNumber - b.orderNumber)
    const machines = all
      .filter((machine) => machine.lifecycleId === id)
      .sort((a, b) => Number(!!a.archived) - Number(!!b.archived) || a.id - b.id)
    queue.sort((a, b) => a.position - b.position)
    const history: Snapshot['history'] = {}
    const historyErrors: number[] = []
    const at = Date.now()
    await Promise.all(
      machines.map(async (machine) => {
        if (machine.archived) {
          history[machine.id] = []
          return
        }
        try {
          history[machine.id] = await this.loadHistory(machine, signal)
        } catch (error) {
          if (signal.aborted) throw error
          historyErrors.push(machine.id)
          history[machine.id] = []
        }
      }),
    )
    return { lifecycle, machines, queue, resources, history, historyErrors, at }
  }

  private async loadHistory(machine: Machine, signal: AbortSignal) {
    const key = JSON.stringify([
      machine.status,
      machine.currentStage,
      machine.stageStartedAt,
      machine.expectedFinishAt,
    ])
    const previous = this.cache.get(machine.id)
    if (previous?.key === key) return previous.rows
    const rows = await api.history(machine.id, signal)
    this.cache.set(machine.id, { key, rows })
    return rows
  }
}
