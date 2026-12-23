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
  const [hours, setHours] = useState(String(stage?.baseHours ?? stage?.durationHours ?? 4))
  const [extra, setExtra] = useState(stage?.extraEmployees ?? 0)
  const [crew, setCrew] = useState(
    (stage?.requiredEmployees ?? 0) - (stage?.extraEmployees ?? 0),
  )
  const maxExtra = Math.max(0, Number(hours) / 2 - 2)
  const duration = Number(hours) - Math.floor(extra / 2) * 4
  const [error, setError] = useState('')
  async function submit(event: SubmitEvent<HTMLFormElement>) {
    event.preventDefault()
    const fields = new FormData(event.currentTarget)
    const input: StageRequest = {
      name: String(fields.get('name')).trim(),
      type,
      durationHours: Number(hours),
      baseHours: Number(hours),
      extraEmployees: type === 'WORK' ? 0 : extra,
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
            Базова бригада
            <input
              name="employees"
              required
              type="number"
              min="0"
              value={crew}
              onChange={(e) => setCrew(Number(e.target.value))}
            />
          </label>
        )}
        {type === 'MAINTENANCE' && (
          <>
            <label>
              Додатково (+2 = −4 год)
              <input
                type="number"
                min="0"
                step="2"
                max={maxExtra}
                required
                value={extra}
                onChange={(e) => setExtra(Number(e.target.value))}
              />
            </label>
            <p>
              {extra > maxExtra || extra % 2 !== 0
                ? 'Вкажіть парне число від 0 до ' + maxExtra
                : 'Наступне ТО — ' + duration + ' год, людей — ' + (crew + extra)}
              {crew + extra > data.resources.availableEmployees
                ? ' · Бракує працівників у циклі'
                : ''}
            </p>
          </>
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
