import type {
  Calculation,
  StageHistory,
  Lifecycle,
  Machine,
  Plan,
  QueueEntry,
  Resources,
  Stage,
  StageRequest,
  LifecycleRequest,
  MachineRequest,
} from '../types'
import { request } from './http'

// Кожен метод відповідає одному запиту до контролера Spring.
export class PlannerApi {
  lifecycles(signal?: AbortSignal) {
    return request<Lifecycle[]>('/lifecycles', 'GET', undefined, signal)
  }

  lifecycle(id: number, signal?: AbortSignal) {
    return request<Lifecycle>(`/lifecycles/${id}`, 'GET', undefined, signal)
  }

  saveLifecycle(data: LifecycleRequest, id?: number) {
    return request<Lifecycle>(
      id ? `/lifecycles/${id}` : '/lifecycles',
      id ? 'PUT' : 'POST',
      data,
    )
  }

  deleteLifecycle(id: number) {
    return request<void>(`/lifecycles/${id}`, 'DELETE')
  }

  saveStage(id: number, data: StageRequest, stageId?: number) {
    return request<Stage>(
      `/lifecycles/${id}/stages${stageId ? '/' + stageId : ''}`,
      stageId ? 'PUT' : 'POST',
      data,
    )
  }

  deleteStage(id: number, stageId: number) {
    return request<void>(`/lifecycles/${id}/stages/${stageId}`, 'DELETE')
  }

  machines(signal?: AbortSignal) {
    return request<Machine[]>('/machines', 'GET', undefined, signal)
  }

  saveMachine(data: MachineRequest, id?: number) {
    return request<Machine>(id ? `/machines/${id}` : '/machines', id ? 'PUT' : 'POST', data)
  }

  machineAction(id: number, action: 'activate' | 'deactivate') {
    return request<Machine>(`/machines/${id}/${action}`, 'PATCH')
  }

  deleteMachine(id: number) {
    return request<void>(`/machines/${id}`, 'DELETE')
  }

  history(id: number, signal?: AbortSignal) {
    return request<StageHistory[]>(`/machines/${id}/history`, 'GET', undefined, signal)
  }

  queue(id: number, signal?: AbortSignal) {
    return request<QueueEntry[]>(`/planning/${id}/queue`, 'GET', undefined, signal)
  }

  resources(id: number, signal?: AbortSignal) {
    return request<Resources>(`/resources/${id}`, 'GET', undefined, signal)
  }

  saveResources(id: number, availableEmployees: number) {
    return request<Resources>(`/resources/${id}/employees`, 'PUT', { availableEmployees })
  }

  calculate(lifecycleId: number, availableEmployees: number) {
    return request<Calculation>('/planning/calculate', 'POST', {
      lifecycleId,
      availableEmployees,
    })
  }

  plan(id: number, action: 'generate' | 'rebuild') {
    return request<Plan>(`/planning/${id}/${action}`, 'POST')
  }
}
export const api = new PlannerApi()
