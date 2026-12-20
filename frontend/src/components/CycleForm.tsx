import { api } from '../services/PlannerApi'
import type { Lifecycle, Save } from '../types'
import type { SubmitEvent } from 'react'

interface Props {
  cycle?: Lifecycle
  save: Save
  choose: (id: number) => void
}
export function CycleForm({ cycle, save, choose }: Props) {
  function submit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    const name = String(fields.get('name')).trim()
    const minWorkingCount = Number(fields.get('minimum'))
    save(async () => {
      if (!name) throw new Error('Вкажіть назву циклу')
      const saved = await api.saveLifecycle({ name, minWorkingCount }, cycle?.id)
      choose(saved.id)
    }, 'Цикл збережено')
  }
  function remove() {
    if (!cycle || !confirm('Видалити цикл «' + cycle.name + '»?')) return
    save(async () => {
      await api.deleteLifecycle(cycle.id)
      choose(0)
    }, 'Цикл видалено')
  }
  return (
    <section>
      <h2>{cycle ? 'Життєвий цикл' : 'Створіть життєвий цикл'}</h2>
      <form onSubmit={submit}>
        <label>
          Назва
          <input name="name" required defaultValue={cycle?.name} />
        </label>
        <label>
          Мінімум у роботі
          <input
            name="minimum"
            type="number"
            min="1"
            required
            defaultValue={cycle?.minWorkingCount ?? 4}
          />
        </label>
        <button className="primary">{cycle ? 'Зберегти' : 'Створити'}</button>
        {cycle && (
          <button type="button" className="danger" onClick={remove}>
            Видалити цикл
          </button>
        )}
      </form>
    </section>
  )
}
