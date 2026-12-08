import { useState } from 'react'
import { api, search } from './api'
import { ErrorMessage, FilmDetails, ListStatus, Search, useAction, useList } from './shared'

const blank = { title: '', director: '', genre: '', year: '', description: '' }

export default function Films({ user }) {
  const [query, setQuery] = useState('')
  const [form, setForm] = useState(null)
  const [message, setMessage] = useState('')
  const list = useList('/films' + search(query))
  const action = useAction()

  function submit(event) {
    event.preventDefault()
    action.run(async () => {
      const { id, ...fields } = form
      await api(id ? '/films/' + id : '/films', id ? 'PUT' : 'POST', { ...fields, year: Number(fields.year) })
      setMessage(id ? 'Фильм изменён' : 'Фильм добавлен в каталог')
      setForm(null)
      list.reload()
    })
  }

  function addToCollection(film) {
    action.run(async () => {
      await api('/collection/film/' + film.id, 'PUT')
      setMessage('В коллекции: ' + film.title)
    })
  }

  return <section>
    <div className="heading"><div><h1>Каталог фильмов</h1><p>Поиск фильмов и личная коллекция.</p></div>
      {user && <button onClick={() => setForm(blank)}>Добавить фильм</button>}</div>
    <ErrorMessage message={action.error} />
    {message && <p role="status" className="notice">{message}</p>}
    {form && <form className="panel editor" onSubmit={submit}>
      <h2>{form.id ? 'Редактировать фильм' : 'Новый фильм'}</h2>
      <div className="fields">
        {[['title', 'Название', 120], ['director', 'Режиссёр', 100], ['genre', 'Жанр', 50]].map(([key, label, max]) =>
          <label key={key}>{label}<input required maxLength={max} value={form[key]}
            onChange={event => setForm({ ...form, [key]: event.target.value })} /></label>)}
        <label>Год<input required type="number" min="1888" max="2100" value={form.year}
          onChange={event => setForm({ ...form, year: event.target.value })} /></label>
      </div>
      <label>Описание<textarea required maxLength="1200" value={form.description}
        onChange={event => setForm({ ...form, description: event.target.value })} /></label>
      <div className="actions"><button disabled={action.busy}>Сохранить фильм</button>
        <button type="button" className="secondary" onClick={() => setForm(null)}>Отмена</button></div>
    </form>}
    <Search label="Поиск фильма" value={query} onChange={setQuery} />
    <ListStatus list={list} empty="Фильмы не найдены." />
    <div className="cards">{list.items.map(film => <article key={film.id} className="panel">
      <FilmDetails film={film} />
      {user && <div className="actions">
        <button className="secondary" disabled={action.busy} onClick={() => addToCollection(film)}>В мою коллекцию</button>
        {user.role === 'ADMIN' && <button className="secondary" onClick={() => setForm(film)}>Редактировать фильм</button>}
      </div>}
    </article>)}</div>
  </section>
}
