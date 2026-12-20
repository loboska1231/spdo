import { useState, type SubmitEvent } from 'react'
import type { EditorProps, Stage, StageType, StageRequest } from '../types'
import { stageError, validDuration } from '../rules'
import { api } from '../services/PlannerApi'

interface Props extends EditorProps {
  stage?: Stage
  close: () => void
}
export function StageForm({ data, save, stage, close }: Props) {
  const { id, stages } = data.lifecycle
  const [type, setType] = useState<StageType>(
    stage?.type ?? (stages.length ? 'MAINTENANCE' : 'WORK'),
  )
  const [hours, setHours] = useState(String(stage?.durationHours ?? 4))
  const [error, setError] = useState('')
  async function submit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    const input: StageRequest = {
      name: String(fields.get('name')).trim(),
      type,
      durationHours: Number(hours),
      orderNumber: Number(fields.get('order')),
      requiredEmployees: Number(fields.get('employees')),
    }
    const problem = stageError(input, stages, stage?.id)
    setError(problem)
    if (problem) return
    const ok = await save(async () => {
      await api.saveStage(id, input, stage?.id)
    }, 'Етап збережено')
    if (ok) close()
  }
  return (
    <>
      <h3>{stage ? 'Редагувати етап' : 'Новий етап'}</h3>
      <form onSubmit={submit}>
        <label>
          Порядок
          <input
            name="order"
            required
            type="number"
            min="1"
            defaultValue={stage?.orderNumber ?? (stages.at(-1)?.orderNumber ?? 0) + 1}
          />
        </label>
        <label>
          Тип
          <select value={type} onChange={(e) => setType(e.target.value as StageType)}>
            <option value="WORK">Робота</option>
            <option value="MAINTENANCE">ТО</option>
          </select>
        </label>
        <label>
          Назва
          <input name="name" required defaultValue={stage?.name} />
        </label>
        <label>
          Години (крок 4)
          <input
            type="number"
            required
            min="4"
            step="4"
            value={hours}
            onChange={(e) => setHours(e.target.value)}
          />
        </label>
        {type === 'MAINTENANCE' && (
          <label>
            Працівники
            <input
              name="employees"
              required
              type="number"
              min="0"
              defaultValue={stage?.requiredEmployees ?? 0}
            />
          </label>
        )}
        <button className="primary" disabled={!validDuration(Number(hours))}>
          Зберегти етап
        </button>
        <button type="button" onClick={close}>
          Скасувати
        </button>
      </form>
      {!validDuration(Number(hours)) ? (
        <p role="alert">Вкажіть кратну 4 тривалість від 4 годин.</p>
      ) : (
        error && <p role="alert">{error}</p>
      )}
    </>
  )
}
