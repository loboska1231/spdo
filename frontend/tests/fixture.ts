import type { Snapshot } from '../src/types'
export function fixture(at = Date.now(), availableEmployees = 8): Snapshot {
  const start = new Date(at).toISOString()
  const finish = new Date(at + 48_000).toISOString()
  const stages = [
    {
      id: 1,
      name: 'Робота',
      type: 'WORK' as const,
      durationHours: 48,
      orderNumber: 1,
      requiredEmployees: 0,
    },
    {
      id: 2,
      name: 'ТО1 – огляд',
      type: 'MAINTENANCE' as const,
      durationHours: 8,
      orderNumber: 2,
      requiredEmployees: 0,
    },
    {
      id: 3,
      name: 'ТО2 – калібрування',
      type: 'MAINTENANCE' as const,
      durationHours: 12,
      orderNumber: 3,
      requiredEmployees: 0,
    },
    {
      id: 4,
      name: 'ТО3 – ремонт',
      type: 'MAINTENANCE' as const,
      durationHours: 8,
      orderNumber: 4,
      requiredEmployees: 2,
    },
    {
      id: 5,
      name: 'ТО4 – перевірка',
      type: 'MAINTENANCE' as const,
      durationHours: 12,
      orderNumber: 5,
      requiredEmployees: 0,
    },
  ]
  return {
    lifecycle: {
      id: 1,
      name: 'Цикл А',
      minWorkingCount: 4,
      version: 1,
      availableEmployees,
      stages,
    },
    machines: Array.from({ length: 8 }, (_, i) => ({
      id: i + 1,
      name: 'Машина ' + (i + 1),
      status: i < 4 ? 'WORKING' : 'RESERVE',
      currentStage: i < 4 ? 'Робота' : null,
      stageStartedAt: i < 4 ? start : null,
      expectedFinishAt: i < 4 ? finish : null,
      lifecycleId: 1,
    })),
    queue: Array.from({ length: 4 }, (_, i) => ({
      machineId: i + 5,
      machineName: 'Машина ' + (i + 5),
      lifecycleId: 1,
      position: i + 1,
      createdAt: start,
    })),
    resources: {
      lifecycleId: 1,
      availableEmployees,
      busyEmployees: 0,
      freeEmployees: availableEmployees,
      valid: true,
    },
    history: Object.fromEntries(
      Array.from({ length: 8 }, (_, i) => [
        i + 1,
        i < 4
          ? [
              {
                id: i + 1,
                stageName: 'Робота',
                startedAt: start,
                finishedAt: null,
                durationHoursSnapshot: 48,
                requiredEmployeesSnapshot: 0,
              },
            ]
          : [],
      ]),
    ),
    historyErrors: [],
    at,
  }
}
