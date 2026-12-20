import { statusLabel, type Machine, type Snapshot, type Save } from '../types'
import { dateTime } from '../schedule/time'
import { api } from '../services/PlannerApi'

interface Props {
  data: Snapshot
  save?: Save
}
export function MachineTable({ data, save }: Props) {
  return (
    <section>
      <h2>Поточний стан</h2>
      <div className="scroll">
        <table>
          <thead>
            <tr>
              <th>Машина</th>
              <th>Стан</th>
              <th>Етап / черга</th>
              <th>Початок</th>
              <th>Очікуване завершення</th>
              {save && <th>Дії</th>}
            </tr>
          </thead>
          <tbody>
            {data.machines.map((m) => {
              const entry = data.queue.find((q) => q.machineId === m.id)
              return (
                <tr key={m.id}>
                  <th>{m.name}</th>
                  <td>
                    <span className={'badge ' + m.status}>{statusLabel[m.status]}</span>
                  </td>
                  <td>{entry ? '№ ' + entry.position : m.currentStage || '—'}</td>
                  <td>{dateTime(entry?.createdAt ?? m.stageStartedAt)}</td>
                  <td>{dateTime(m.expectedFinishAt)}</td>
                  {save && (
                    <td>
                      <Actions machine={m} save={save} />
                    </td>
                  )}
                </tr>
              )
            })}
          </tbody>
        </table>
      </div>
      {!data.machines.length && <p>Налаштуйте цикл і додайте машини на вкладці «Машини».</p>}
    </section>
  )
}

function Actions({ machine, save }: { machine: Machine; save: Save }) {
  const { id, lifecycleId, status } = machine
  const inactive = status === 'INACTIVE'
  function rename() {
    const name = prompt('Назва машини', machine.name)?.trim()
    if (name)
      save(async () => {
        await api.saveMachine({ name, lifecycleId }, id)
      }, 'Назву змінено')
  }
  function toggle() {
    save(async () => {
      await api.machineAction(id, inactive ? 'activate' : 'deactivate')
    }, 'Стан оновлено')
  }
  function remove() {
    if (confirm('Видалити «' + machine.name + '»?'))
      save(() => api.deleteMachine(id), 'Машину видалено')
  }
  return (
    <div className="actions">
      <button onClick={rename}>Назва</button>
      <button onClick={toggle}>{inactive ? 'Активувати' : 'Вимкнути'}</button>
      <button className="danger" onClick={remove}>
        Видалити
      </button>
    </div>
  )
}
