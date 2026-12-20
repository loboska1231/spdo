import { useState } from 'react'
import { useSnapshot } from '../hooks/useSnapshot'
import type { Save } from '../types'
import { CycleForm } from './CycleForm'
import { Stages } from './Stages'
import { Machines } from './Machines'
import { Schedule } from './Schedule'
import { MachineTable } from './MachineTable'

interface Props {
  id: number
  revision: number
  refresh: () => void
  save: Save
  choose: (id: number) => void
}
type Tab = 'Графік' | 'Машини' | 'Цикл і етапи'
const tabs: Tab[] = ['Графік', 'Машини', 'Цикл і етапи']

export function Workspace({ id, revision, refresh, save, choose }: Props) {
  const { data, error } = useSnapshot(id, revision)
  const [active, setTab] = useState<Tab>('Графік')
  if (!data) return <p>{error || 'Завантаження…'}</p>

  return (
    <>
      <nav>
        {tabs.map((name) => (
          <button key={name} aria-pressed={active === name} onClick={() => setTab(name)}>
            {name}
          </button>
        ))}
        <button onClick={refresh}>↻ Оновити</button>
      </nav>
      {error && <aside role="alert">Показано попередні дані. {error}</aside>}
      {active === 'Графік' && (
        <>
          <Schedule data={data} />
          <MachineTable data={data} />
        </>
      )}
      {active === 'Машини' && (
        <>
          <Machines data={data} save={save} />
          <MachineTable data={data} save={save} />
        </>
      )}
      {active === 'Цикл і етапи' && (
        <>
          <CycleForm cycle={data.lifecycle} choose={choose} save={save} />
          <Stages data={data} save={save} />
        </>
      )}
    </>
  )
}
