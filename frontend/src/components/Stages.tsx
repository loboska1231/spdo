import { useState } from 'react'
import { StageForm } from './StageForm'
import type { Stage, EditorProps } from '../types'
import { api } from '../services/PlannerApi'
import { cycleError } from '../rules'

export function Stages({ data, save }: EditorProps) {
  const { id, stages } = data.lifecycle
  const [editing, setEditing] = useState<Stage | 'new' | null>(null)
  function remove(stage: Stage) {
    if (confirm('Видалити етап «' + stage.name + '»?'))
      save(() => api.deleteStage(id, stage.id), 'Етап видалено')
  }
  return (
    <section>
      <div className="row">
        <h2>Етапи циклу</h2>
        <button onClick={() => setEditing('new')}>+ Додати етап</button>
      </div>
      {stages.map((stage) => (
        <div className="item" key={stage.id}>
          <b>
            {stage.orderNumber}. {stage.name}
          </b>
          <span>
            {stage.type === 'WORK' ? 'Робота' : 'ТО'} · {stage.durationHours} год · Працівників
            — {stage.requiredEmployees}
          </span>
          <button onClick={() => setEditing(stage)}>Редагувати</button>
          <button className="danger" disabled={editing !== null} onClick={() => remove(stage)}>
            Видалити
          </button>
        </div>
      ))}
      <p>{cycleError(stages) || 'Після зміни етапів перебудуйте план на вкладці «Машини».'}</p>
      {editing && (
        <StageForm
          key={editing === 'new' ? 'new' : editing.id}
          data={data}
          stage={editing === 'new' ? undefined : editing}
          save={save}
          close={() => setEditing(null)}
        />
      )}
    </section>
  )
}
