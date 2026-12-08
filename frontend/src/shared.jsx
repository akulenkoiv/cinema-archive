import { useEffect, useState } from 'react'
import { api } from './api'

export function useList(path) {
  const [version, setVersion] = useState(0)
  const [result, setResult] = useState({ items: [], loading: true, error: '' })

  useEffect(() => {
    let current = true
    setResult(previous => ({ ...previous, loading: true, error: '' }))
    api(path).then(
      items => current && setResult({ items, loading: false, error: '' }),
      error => current && setResult({ items: [], loading: false, error: error.message }),
    )
    return () => { current = false }
  }, [path, version])

  return { ...result, reload: () => setVersion(previous => previous + 1) }
}

export function ErrorMessage({ message }) {
  return message ? <p role="alert" className="error">{message}</p> : null
}

export function Search({ label, value, onChange }) {
  return <label className="search">{label}<input type="search" value={value}
    onChange={event => onChange(event.target.value)} placeholder={label} /></label>
}

export function ListStatus({ list, empty }) {
  if (list.error) return <ErrorMessage message={list.error} />
  if (list.loading && !list.items.length) return <p role="status">Загрузка…</p>
  if (!list.items.length) return <p className="empty">{empty}</p>
  return null
}

export function FilmDetails({ film }) {
  return <><h3>{film.title}</h3><p className="meta">{film.year} · {film.genre} · {film.director}</p>
    <p>{film.description}</p></>
}

export function useAction() {
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  async function run(action) {
    setBusy(true)
    setError('')
    try {
      await action()
    } catch (failure) {
      setError(failure.message)
    } finally {
      setBusy(false)
    }
  }

  return { error, busy, run }
}
