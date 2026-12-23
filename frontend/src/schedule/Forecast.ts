import {
  statusLabel,
  type Machine,
  type MachineStatus,
  type Snapshot,
  type Stage,
} from '../types'
import { cycleError } from '../rules'
import { readHistory, type Segment } from './history'

interface State {
  id: number
  status: MachineStatus
  stage?: Stage
  finish: number
  employees: number
}

// Копіюємо лише поля, потрібні для прогнозу. Стан на сервері не змінюємо.
export class Forecast {
  private stages: Stage[]
  private states: State[]
  private reserve: State[]
  private data: Snapshot
  private hour: number

  constructor(data: Snapshot, secondsPerHour: number) {
    this.data = data
    this.hour = secondsPerHour * 1000
    this.stages = data.lifecycle.stages
    this.states = data.machines.map((machine) => this.copyMachine(machine))
    const positions = new Map(data.queue.map((q) => [q.machineId, q.position]))
    this.reserve = this.states.filter((s) => s.status === 'RESERVE')
    this.reserve.sort(
      (a, b) => (positions.get(a.id) ?? Infinity) - (positions.get(b.id) ?? Infinity),
    )
  }

  private copyMachine(machine: Machine): State {
    const { id, status } = machine
    const stage = this.stages.find((s) => s.name === machine.currentStage)
    const active = status === 'WORKING' || status === 'MAINTENANCE'
    const history = this.data.history[id]?.find((h) => !h.finishedAt)
    const employees = history?.requiredEmployeesSnapshot ?? stage?.requiredEmployees ?? 0
    return {
      id,
      status,
      stage,
      finish: active ? Date.parse(machine.expectedFinishAt ?? '') : Infinity,
      employees: status === 'MAINTENANCE' ? employees : 0,
    }
  }

  private start(state: State, stage: Stage, time: number) {
    state.stage = stage
    state.status = stage.type === 'WORK' ? 'WORKING' : 'MAINTENANCE'
    state.finish = time + stage.durationHours * this.hour
    state.employees = stage.type === 'WORK' ? 0 : stage.requiredEmployees
  }

  private finishStage(state: State, time: number) {
    const index = this.stages.findIndex((stage) => stage.id === state.stage?.id)
    const next = this.stages[index + 1]
    state.employees = 0
    state.finish = Infinity
    state.stage = next
    if (!next) {
      state.status = 'RESERVE'
      this.reserve.push(state)
    } else if (next.type === 'WORK') {
      this.start(state, next, time)
    } else {
      state.status = 'WAITING_RESOURCE'
    }
  }

  // Спершу всі одночасні завершення звільняють людей. Потім розподіляємо їх знову.
  private assign(time: number) {
    let available = this.data.resources.availableEmployees
    for (const state of this.states) available -= state.employees
    for (const state of this.states) {
      if (state.status !== 'WAITING_RESOURCE' || !state.stage) continue
      if (state.stage.requiredEmployees <= available) {
        this.start(state, state.stage, time)
        available -= state.employees
      }
    }
    let working = this.states.filter((s) => s.status === 'WORKING').length
    while (working < this.data.lifecycle.minWorkingCount) {
      const machine = this.reserve.shift()
      if (!machine) break
      this.start(machine, this.stages[0], time)
      working++
    }
  }

  private record(rows: Segment[], state: State, start: number, end: number) {
    const kind = state.status
    const label = kind === 'MAINTENANCE' && state.stage ? state.stage.name : statusLabel[kind]
    const last = rows.at(-1)
    if (last?.predicted && last.kind === kind && last.label === label) last.end = end
    else rows.push({ start, end, kind, label, predicted: true })
  }

  run(end: number) {
    const segments = readHistory(this.data)
    let time = this.data.at
    if (end <= time) return { segments, warning: null }
    const started =
      this.states.some((s) => s.status !== 'RESERVE' && s.status !== 'INACTIVE') ||
      Object.values(this.data.history).some((rows) => rows.some((row) => !row.reserve))
    const problem = cycleError(this.stages)
    if (!started || problem) {
      for (const state of this.states) {
        if (state.status === 'RESERVE' || state.status === 'INACTIVE')
          this.record(segments.get(state.id)!, state, time, end)
      }
      return { segments, warning: problem || 'Запустіть план на вкладці «Машини».' }
    }
    for (const s of this.states) {
      if (s.status === 'RESERVE' || s.status === 'INACTIVE') continue
      if (!s.stage || Number.isNaN(s.finish))
        return { segments, warning: 'Для прогнозу бракує даних про поточний етап.' }
    }
    // Перестрибуємо від однієї зміни стану до наступної.
    while (time < end) {
      for (const state of this.states) {
        if (state.finish <= time) this.finishStage(state, time)
      }
      this.assign(time)
      let next = end
      for (const state of this.states) next = Math.min(next, state.finish)
      if (!(next > time)) return { segments, warning: 'Перевірте масштаб часу.' }
      for (const state of this.states) this.record(segments.get(state.id)!, state, time, next)
      time = next
    }
    return { segments, warning: null }
  }
}
