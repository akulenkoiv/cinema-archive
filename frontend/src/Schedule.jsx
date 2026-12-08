import { useState } from 'react'
import { api, search } from './api'
import { ErrorMessage, ListStatus, Search, useAction, useList } from './shared'

const dateFormat = new Intl.DateTimeFormat('ru-RU', { dateStyle: 'medium', timeStyle: 'short' })
const priceFormat = new Intl.NumberFormat('ru-RU', { style: 'currency', currency: 'BYN' })
const blank = { filmId: '', hall: '1', startsAt: '', price: '' }

export default function Schedule({ user }) {
  const [query, setQuery] = useState('')
  const [includePast, setIncludePast] = useState(false)
  const [editing, setEditing] = useState(null)
  const [message, setMessage] = useState('')
  const list = useList('/screenings' + search(query) + '&includePast=' + includePast)
  const films = useList('/films')
  const action = useAction()
  const admin = user?.role === 'ADMIN'

  function change(event) {
    const { name, value } = event.target
    setEditing({ ...editing, [name]: value })
  }

  function save(event) {
    event.preventDefault()
    const { id, filmId, hall, startsAt, price } = editing
    setMessage('')
    action.run(async () => {
      await api(id ? '/screenings/' + id : '/screenings', id ? 'PUT' : 'POST', {
        filmId: Number(filmId), hall: Number(hall), startsAt, price: Number(price),
      })
      setEditing(null)
      setMessage(id ? 'Сеанс изменён' : 'Сеанс добавлен')
      list.reload()
    })
  }

  function remove(row) {
    if (!window.confirm('Удалить сеанс фильма «' + row.film.title + '»?')) return
    setMessage('')
    action.run(async () => {
      await api('/screenings/' + row.id, 'DELETE')
      if (editing?.id === row.id) setEditing(null)
      setMessage('Сеанс удалён')
      list.reload()
    })
  }

  return <section>
    <div className="heading"><div><h1>Расписание сеансов</h1><p>Фильмы, время начала и цены билетов.</p></div>
      {admin && <button onClick={() => { setMessage(''); setEditing(blank) }}>Новый сеанс</button>}</div>
    {message && <p role="status" className="notice">{message}</p>}
    <ErrorMessage message={action.error || films.error} />
    {admin && editing && <form className="panel editor" onSubmit={save}>
      <h2>{editing.id ? 'Редактировать сеанс' : 'Новый сеанс'}</h2>
      <div className="fields">
        <label>Фильм<select name="filmId" value={editing.filmId} onChange={change} required>
          <option value="">Выберите фильм</option>
          {films.items.map(film => <option value={film.id} key={film.id}>{film.title}</option>)}
        </select></label>
        <label>Зал<input type="number" name="hall" min="1" max="8" value={editing.hall} onChange={change} required /></label>
        <label>Начало сеанса<input type="datetime-local" name="startsAt" value={editing.startsAt} onChange={change} required /></label>
        <label>Цена (BYN)<input type="number" name="price" min="0.01" max="999999.99" step="0.01"
          value={editing.price} onChange={change} required /></label>
      </div>
      <div className="actions"><button disabled={action.busy}>Сохранить сеанс</button>
        <button type="button" className="secondary" onClick={() => setEditing(null)}>Отмена</button></div>
    </form>}
    <div className="filters">
      <Search label="Поиск по фильму" value={query} onChange={setQuery} />
      <label className="check"><input type="checkbox" checked={includePast}
        onChange={event => setIncludePast(event.target.checked)} /> Показывать прошедшие</label>
    </div>
    <ListStatus list={list} empty="Сеансы не найдены." />
    {!!list.items.length && <div className="table-scroll"><table>
      <thead><tr><th>Фильм</th><th>Зал</th><th>Начало</th><th>Цена</th>{admin && <th>Действия</th>}</tr></thead>
      <tbody>{list.items.map(row => <tr key={row.id}><td><strong>{row.film.title}</strong></td>
        <td>{row.hall}</td><td>{dateFormat.format(new Date(row.startsAt))}</td><td>{priceFormat.format(row.price)}</td>
        {admin && <td><div className="actions">
          <button type="button" className="secondary" onClick={() => {
            setMessage('')
            setEditing({ ...row, filmId: row.film.id, startsAt: row.startsAt.slice(0, 16) })
          }}>Изменить</button>
          <button type="button" className="danger" disabled={action.busy} onClick={() => remove(row)}>Удалить</button>
        </div></td>}</tr>)}</tbody>
    </table></div>}
  </section>
}
