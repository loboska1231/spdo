import { useEffect, useState } from 'react'
import type { Snapshot } from '../types'
import { SnapshotLoader } from '../services/SnapshotLoader'

const interval = Number(import.meta.env.VITE_POLL_MS) || 2000

export function useSnapshot(id: number, revision: number) {
  const [data, setData] = useState<Snapshot>()
  const [error, setError] = useState('')

  useEffect(() => {
    const loader = new SnapshotLoader()
    const controller = new AbortController()
    let timer: number

    async function refresh() {
      try {
        const next = await loader.load(id, controller.signal)
        if (controller.signal.aborted) return
        setData(next)
        setError('')
      } catch (reason) {
        if (controller.signal.aborted) return
        setError(reason instanceof Error ? reason.message : 'Не вдалося оновити графік.')
      }
      // Новий запит починається після завершення попереднього.
      timer = window.setTimeout(refresh, Math.max(500, interval))
    }
    void refresh()
    return () => {
      controller.abort()
      window.clearTimeout(timer)
    }
  }, [id, revision])
  return { data, error }
}
