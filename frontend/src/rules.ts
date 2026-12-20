import type { Stage, StageRequest } from './types'

export function validDuration(hours: number) {
  return Number.isInteger(hours) && hours >= 4 && hours % 4 === 0
}

export function stageError(input: StageRequest, stages: Stage[], editId?: number) {
  if (!validDuration(input.durationHours))
    return 'Тривалість має бути кратною 4. Наприклад, 4, 8 або 12 годин.'
  if (!input.name.trim()) return 'Вкажіть назву етапу.'
  if (!Number.isInteger(input.orderNumber) || input.orderNumber < 1)
    return 'Порядковий номер має бути додатним цілим числом.'
  if (!Number.isInteger(input.requiredEmployees) || input.requiredEmployees < 0)
    return 'Кількість працівників має бути цілим числом від нуля.'
  const others = stages.filter((stage) => stage.id !== editId)
  if (others.some((stage) => stage.orderNumber === input.orderNumber))
    return 'Цей порядковий номер уже зайнятий.'
  if (
    others.some((stage) => stage.name.trim().toLowerCase() === input.name.trim().toLowerCase())
  )
    return 'Виберіть іншу назву етапу.'
  return ''
}

export function cycleError(stages: Stage[]) {
  if (stages[0]?.type !== 'WORK') return 'Першим додайте робочий етап.'
  const firstMaintenance = stages.findIndex((stage) => stage.type === 'MAINTENANCE')
  if (firstMaintenance < 0) return 'Додайте хоча б один етап ТО.'
  if (stages.slice(firstMaintenance).some((stage) => stage.type === 'WORK'))
    return 'Усі робочі етапи мають передувати ТО.'
  for (const stage of stages) {
    const error = stageError(stage, stages, stage.id)
    if (error) return stage.name + ' — ' + error
  }
  return ''
}
