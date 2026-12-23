import { useState, type SubmitEvent } from 'react'
import { api } from '../services/PlannerApi'
import type { EditorProps } from '../types'

interface Props extends EditorProps {
  recommended?: number
}
export function AddMachines({ data, save, recommended }: Props) {
  const [count, setCount] = useState('1')
  const shortage = Math.max(
    0,
    (recommended ?? 0) -
      data.machines.filter((m) => !m.archived && m.status !== 'INACTIVE').length,
  )
  function submit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const prefix = String(new FormData(event.currentTarget).get('name')).trim()
    const total = Number(count)
    save(async () => {
      if (!prefix) throw new Error('Вкажіть назву машини')
      const names = new Set(data.machines.map((m) => m.name))
      let number = 1
      for (let i = 0; i < total; i++) {
        let name = prefix
        if (total > 1 || names.has(name)) {
          while (names.has(prefix + ' ' + number)) number++
          name = prefix + ' ' + number
        }
        try {
          await api.saveMachine({ name, lifecycleId: data.lifecycle.id })
          names.add(name)
        } catch (reason) {
          throw new Error('Створено ' + i + ' з ' + total + '. ' + String(reason))
        }
      }
      setCount('1')
    }, 'Додано машин — ' + total)
  }
  return (
    <form onSubmit={submit}>
      <label>
        Назва або префікс
        <input name="name" defaultValue="Машина" required />
      </label>
      <label>
        Кількість (до 200)
        <input
          type="number"
          min="1"
          max="200"
          required
          value={count}
          onChange={(e) => setCount(e.target.value)}
        />
      </label>
      {shortage > 0 && (
        <button type="button" onClick={() => setCount(String(Math.min(shortage, 200)))}>
          Підставити {Math.min(shortage, 200)}
        </button>
      )}
      <button>Додати машини</button>
    </form>
  )
}
