// @vitest-environment jsdom
import { test, vi } from 'vitest'
import assert from 'node:assert/strict'
import { fixture } from './fixture'
test('Графік та перевірка форми створення етапу', async () => {
  document.body.innerHTML = '<div id="root"></div>'
  vi.stubGlobal('IS_REACT_ACT_ENVIRONMENT', true)
  const live = fixture()
  const calls: { path: string; method: string; body: unknown }[] = []
  globalThis.fetch = async (input, init) => {
    const path = String(input),
      method = init?.method || 'GET',
      body = init?.body ? JSON.parse(String(init.body)) : null
    calls.push({ path, method, body })
    let value: unknown
    if (path === '/api/v1/lifecycles') value = [live.lifecycle]
    else if (path === '/api/v1/lifecycles/1') value = live.lifecycle
    else if (path === '/api/v1/machines') value = live.machines
    else if (path === '/api/v1/planning/1/queue') value = live.queue
    else if (path === '/api/v1/resources/1') value = live.resources
    else if (/^\/api\/v1\/machines\/\d+\/history$/.test(path))
      value = live.history[Number(path.split('/')[4])]
    else if (path === '/api/v1/lifecycles/1/stages' && method === 'POST') {
      value = { ...(body as object), id: 6 }
      live.lifecycle.stages.push(value as (typeof live.lifecycle.stages)[number])
      live.lifecycle.version++
    } else throw Error('Unexpected API request: ' + method + ' ' + path)
    return new Response(JSON.stringify(value), {
      headers: { 'Content-Type': 'application/json' },
    })
  }
  const { createRoot } = await import('react-dom/client')
  const { act } = await import('react')
  const { default: App } = await import('../src/App')
  const root = createRoot(document.getElementById('root')!)
  const flush = async () => {
    await new Promise((r) => setTimeout(r, 30))
  }
  await act(async () => {
    root.render(<App />)
    await flush()
  })
  await act(async () => {
    await flush()
  })
  assert.equal(document.querySelectorAll('.timeline tbody tr').length, 8)
  assert.equal(document.querySelectorAll('.timeline tbody tr:first-child td').length, 6)
  assert.ok(document.body.textContent?.includes('Поточний стан'))
  assert.ok(calls.some((c) => c.path === '/api/v1/resources/1'))
  const click = async (text: string) => {
    const button = [...document.querySelectorAll('button')].find(
      (b) => b.textContent === text,
    )!
    assert.ok(button, text)
    await act(async () => {
      button.click()
      await flush()
    })
  }
  await click('Цикл і етапи')
  await click('+ Додати етап')
  const input = (label: string) => {
    const element = [...document.querySelectorAll('section:last-child label')]
      .find((l) => l.textContent === label)
      ?.querySelector('input')
    assert.ok(element, label)
    return element
  }
  const fill = async (el: HTMLInputElement, value: string) => {
    assert.ok(el)
    await act(async () => {
      Object.getOwnPropertyDescriptor(window.HTMLInputElement.prototype, 'value')!.set!.call(
        el,
        value,
      )
      el.dispatchEvent(new window.Event('input', { bubbles: true }))
      el.dispatchEvent(new window.Event('change', { bubbles: true }))
      await flush()
    })
  }
  await fill(input('Назва'), 'ТО5')
  await fill(input('Години (крок 4)'), '10')
  const add = [...document.querySelectorAll('button')].find(
    (b) => b.textContent === 'Зберегти етап',
  )!
  assert.equal(add.disabled, true, 'invalid multiple must block submission')
  await fill(input('Години (крок 4)'), '12')
  assert.equal(add.disabled, false)
  await click('Зберегти етап')
  await act(async () => {
    await flush()
  })
  assert.ok(
    calls.some(
      (c) =>
        c.path === '/api/v1/lifecycles/1/stages' &&
        c.method === 'POST' &&
        (c.body as { durationHours: number }).durationHours === 12,
    ),
  )
  await act(async () => root.unmount())
})
