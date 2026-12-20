import { useState, useEffect } from 'react'
import { api } from './services/PlannerApi'
import type { Lifecycle, Save } from './types'
import { CycleForm } from './components/CycleForm'
import { Workspace } from './components/Workspace'

export default function App() {
  const [cycles, setCycles] = useState<Lifecycle[]>([])
  const [selected, setSelected] = useState(Number(localStorage.getItem('cycle')))
  const [creating, setCreating] = useState(false)
  const [revision, setRevision] = useState(0)
  const [loading, setLoading] = useState(true)
  const [busy, setBusy] = useState(false)
  const [error, setError] = useState('')
  const [message, setMessage] = useState('')
  const current = cycles.find((c) => c.id === selected) ?? cycles[0]

  function refresh() {
    setRevision((n) => n + 1)
  }
  function choose(id: number) {
    localStorage.setItem('cycle', String(id))
    setSelected(id)
    setCreating(false)
    setMessage('')
  }
  useEffect(() => {
    const controller = new AbortController()
    api
      .lifecycles(controller.signal)
      .then((list) => {
        if (!controller.signal.aborted) {
          setCycles(list)
          setError('')
        }
      })
      .catch((reason) => {
        if (!controller.signal.aborted) setError(reason.message)
      })
      .finally(() => {
        if (!controller.signal.aborted) setLoading(false)
      })
    return () => controller.abort()
  }, [revision])

  const save: Save = async (action, success) => {
    setBusy(true)
    setMessage('')
    try {
      await action()
      setMessage(success)
      return true
    } catch (reason) {
      setMessage(reason instanceof Error ? reason.message : 'Помилка запису')
      return false
    } finally {
      setBusy(false)
      refresh()
    }
  }
  return (
    <main>
      <fieldset disabled={busy}>
        <header>
          <strong>
            <i />
            SPDO
          </strong>
          {current && (
            <select
              aria-label="Життєвий цикл"
              value={current.id}
              onChange={(e) => choose(Number(e.target.value))}
            >
              {cycles.map((c) => (
                <option key={c.id} value={c.id}>
                  {c.name}
                </option>
              ))}
            </select>
          )}
          {current && (
            <button onClick={() => setCreating(!creating)}>
              {creating ? 'Назад' : '+ Новий цикл'}
            </button>
          )}
        </header>
        {message && (
          <aside role="status">
            {message}
            <button onClick={() => setMessage('')}>Закрити</button>
          </aside>
        )}
        {error && (
          <aside role="alert">
            {error}
            <button
              onClick={() => {
                setError('')
                setLoading(true)
                refresh()
              }}
            >
              Повторити
            </button>
          </aside>
        )}
        {loading ? (
          <p>Завантаження…</p>
        ) : creating || (!current && !error) ? (
          <CycleForm save={save} choose={choose} />
        ) : (
          current && (
            <Workspace
              key={current.id}
              id={current.id}
              revision={revision}
              refresh={refresh}
              save={save}
              choose={choose}
            />
          )
        )}
      </fieldset>
    </main>
  )
}
