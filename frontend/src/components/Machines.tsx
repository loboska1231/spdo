import { useState, type SubmitEvent } from 'react'
import { api } from '../services/PlannerApi'
import { cycleError } from '../rules'
import type { EditorProps, Calculation } from '../types'
import { AddMachines } from './AddMachines'

export function Machines({ data, save }: EditorProps) {
  const { id, stages } = data.lifecycle
  const { availableEmployees, busyEmployees, freeEmployees } = data.resources
  const [result, setResult] = useState<Calculation>()
  const [notice, setNotice] = useState('')
  const problem = cycleError(stages)
  const active = data.machines.filter((m) => m.status !== 'INACTIVE').length

  const running = data.machines.some((machine) =>
    ['WORKING', 'MAINTENANCE', 'WAITING_RESOURCE'].includes(machine.status),
  )
  const missing = Math.max(0, data.lifecycle.minWorkingCount - active)

  function changeEmployees(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const count = Number(new FormData(event.currentTarget).get('employees'))
    save(async () => {
      await api.saveResources(id, count)
      setResult(undefined)
    }, 'Кількість працівників оновлено')
  }
  function calculate() {
    save(
      async () => setResult(await api.calculate(id, availableEmployees)),
      'Розрахунок виконано',
    )
  }
  function plan(action: 'generate' | 'rebuild') {
    if (
      action === 'generate' &&
      !confirm(
        'Розрахувати план від 00:00 сьогодні за Києвом? Попередні години будуть змодельовані.',
      )
    )
      return
    save(async () => {
      const response = await api.plan(id, action)
      setNotice(
        response.warning ||
          (response.machineShortage > 0 ? 'Бракує машин — ' + response.machineShortage : ''),
      )
    }, 'План оновлено')
  }
  return (
    <>
      <section>
        <h2>Працівники</h2>
        <form onSubmit={changeEmployees}>
          <label>
            Усього
            <input
              key={availableEmployees}
              name="employees"
              type="number"
              min="0"
              required
              defaultValue={availableEmployees}
            />
          </label>
          <button>Зберегти</button>
          <p>
            Зайнято — {busyEmployees} · Вільно — {freeEmployees}
          </p>
        </form>
      </section>
      <section>
        <h2>Планування</h2>
        {problem ? (
          <p>{problem} Перейдіть до «Цикл і етапи».</p>
        ) : (
          <>
            <div className="row">
              <button className="primary" onClick={calculate}>
                Розрахувати потребу
              </button>
              <button disabled={running || missing > 0} onClick={() => plan('generate')}>
                Запустити план
              </button>
              <button disabled={!active} onClick={() => plan('rebuild')}>
                Перебудувати план
              </button>
            </div>
            {running ? (
              <p>План уже запущено. Після зміни етапів скористайтеся перебудовою.</p>
            ) : (
              missing > 0 && <p>Для запуску додайте або активуйте ще {missing} машин.</p>
            )}
            {notice && <p>{notice}</p>}
            {result && (
              <p>
                Робота — {result.workingHours} год · ТО — {result.maintenanceHours} год ·
                Рекомендовано машин — <b>{result.recommendedMachineCount}</b> · Активних —{' '}
                {active}. {result.message}
              </p>
            )}
            <AddMachines
              data={data}
              save={save}
              recommended={result?.recommendedMachineCount}
            />
          </>
        )}
      </section>
    </>
  )
}
