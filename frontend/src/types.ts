export type StageType = 'WORK' | 'MAINTENANCE'
export type MachineStatus =
  'WORKING' | 'MAINTENANCE' | 'RESERVE' | 'WAITING_RESOURCE' | 'INACTIVE'
export interface StageRequest {
  baseHours?: number
  extraEmployees?: number
  name: string
  type: StageType
  durationHours: number
  orderNumber: number
  requiredEmployees: number
}
export interface Stage extends StageRequest {
  id: number
}
export interface Lifecycle {
  id: number
  name: string
  minWorkingCount: number
  version: number
  availableEmployees: number
  stages: Stage[]
}
export interface Machine {
  archived?: boolean
  registeredAt?: string | null
  id: number
  name: string
  status: MachineStatus
  currentStage: string | null
  stageStartedAt: string | null
  expectedFinishAt: string | null
  lifecycleId: number
}
export interface StageHistory {
  reserve?: boolean
  stageId?: number | null
  id: number
  stageName: string
  startedAt: string
  finishedAt: string | null
  durationHoursSnapshot: number
  requiredEmployeesSnapshot: number
}
export interface QueueEntry {
  machineId: number
  machineName: string
  lifecycleId: number
  position: number
  createdAt: string
}
export interface Resources {
  lifecycleId: number
  availableEmployees: number
  busyEmployees: number
  freeEmployees: number
  valid: boolean
}
export interface Calculation {
  workingHours: number
  maintenanceHours: number
  minWorkingCount: number
  recommendedMachineCount: number
  availableEmployees: number
  minimumEmployeesPerMaintenanceStage: number
  resourcesSufficient: boolean
  message: string
}
export interface Plan {
  lifecycleId: number
  lifecycleVersion: number
  recommendedMachineCount: number | null
  machineShortage: number
  warning: string
  workingCount: number
  maintenanceCount: number
  reserveCount: number
  waitingResourceCount: number
  inactiveCount: number
  machines: Machine[]
}
export interface Snapshot {
  lifecycle: Lifecycle
  machines: Machine[]
  queue: QueueEntry[]
  resources: Resources
  history: Record<number, StageHistory[]>
  historyErrors: number[]
  at: number
}
export const statusLabel: Record<MachineStatus, string> = {
  WORKING: 'Працює',
  MAINTENANCE: 'ТО',
  RESERVE: 'Резерв',
  WAITING_RESOURCE: 'Очікує працівників',
  INACTIVE: 'Неактивна',
}
export interface LifecycleRequest {
  name: string
  minWorkingCount: number
}
export interface MachineRequest {
  name: string
  lifecycleId: number
}

// Після успішного запису оновлюємо дані з сервера.
export type Save = (action: () => Promise<void>, message: string) => Promise<boolean>
export interface EditorProps {
  data: Snapshot
  save: Save
}
