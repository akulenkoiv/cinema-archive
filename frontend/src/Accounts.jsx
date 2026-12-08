import { useState } from 'react'
import { Link, useNavigate, useParams } from 'react-router-dom'
import { api, search } from './api'
import { ErrorMessage, FilmDetails, ListStatus, Search, useAction, useList } from './shared'

export function Login({ register, onLogin }) {
  const navigate = useNavigate()
  const action = useAction()

  function submit(event) {
    event.preventDefault()
    const credentials = Object.fromEntries(new FormData(event.currentTarget))
    action.run(async () => {
      if (register) await api('/register', 'POST', credentials)
      await api('/login', 'POST', new URLSearchParams(credentials))
      onLogin(await api('/me'))
      navigate('/')
    })
  }

  return <form className="panel compact" onSubmit={submit}>
    <h1>{register ? 'Регистрация' : 'Вход'}</h1>
    <ErrorMessage message={action.error} />
    <label>Логин<input name="username" required pattern={register ? '[A-Za-z0-9_]{3,32}' : undefined}
      title="От 3 до 32 латинских букв, цифр или знаков подчёркивания" autoComplete="username" /></label>
    <label>Пароль<input name="password" type="password" required minLength={register ? 8 : undefined}
      autoComplete={register ? 'new-password' : 'current-password'} /></label>
    <div className="actions"><button disabled={action.busy}>{register ? 'Зарегистрироваться' : 'Войти'}</button>
      <Link to={register ? '/login' : '/register'}>{register ? 'Вход' : 'Регистрация'}</Link></div>
  </form>
}

export function Profile({ user, onChange }) {
  const [message, setMessage] = useState('')
  const action = useAction()

  function changePassword(event) {
    event.preventDefault()
    const form = event.currentTarget
    const values = Object.fromEntries(new FormData(form))
    setMessage('')
    action.run(async () => {
      await api('/me/password', 'PUT', values)
      form.reset()
      setMessage('Пароль изменён')
    })
  }

  return <section><h1>Профиль</h1><p>{user.username}</p>
    <ErrorMessage message={action.error} />
    {message && <p role="status" className="notice">{message}</p>}
    <label className="check"><input type="checkbox" checked={user.publicCollection} disabled={action.busy}
      onChange={event => {
        const publicCollection = event.target.checked
        action.run(async () => {
          onChange(await api('/me/privacy', 'PUT', { publicCollection }))
          setMessage('Настройки сохранены')
        })
      }} /> Показывать мою коллекцию друзьям</label>
    <form className="panel compact profile-form" onSubmit={changePassword}>
      <h2>Смена пароля</h2>
      <label>Текущий пароль<input name="currentPassword" type="password" required autoComplete="current-password" /></label>
      <label>Новый пароль<input name="newPassword" type="password" minLength="8" required autoComplete="new-password" /></label>
      <button disabled={action.busy}>Изменить пароль</button>
    </form>
  </section>
}

export function Collection() {
  const { friendId } = useParams()
  const [query, setQuery] = useState('')
  const list = useList((friendId ? '/friends/' + friendId + '/collection' : '/collection') + search(query))
  const action = useAction()

  function save(event, row) {
    event.preventDefault()
    const { status, rating } = Object.fromEntries(new FormData(event.currentTarget))
    action.run(async () => {
      await api('/collection/' + row.id, 'PUT', { status, rating: rating ? Number(rating) : null })
      list.reload()
    })
  }

  function remove(row) {
    action.run(async () => {
      await api('/collection/' + row.id, 'DELETE')
      list.reload()
    })
  }

  return <section><h1>{friendId ? 'Коллекция друга' : 'Моя коллекция'}</h1>
    <Search label="Поиск по коллекции" value={query} onChange={setQuery} />
    <ListStatus list={list} empty="Фильмы не найдены." />
    <ErrorMessage message={action.error} />
    <div className="cards">{list.items.map(row => <article className="panel" key={row.id}>
      <FilmDetails film={row.film} />
      {friendId ? <p className="meta">{row.status === 'WATCHED' ? 'Просмотрен' : 'В планах'} · {row.rating ?? 'Без оценки'}</p>
        : <form onSubmit={event => save(event, row)}>
          <div className="fields">
            <label>Статус<select name="status" defaultValue={row.status}>
              <option value="PLANNED">В планах</option><option value="WATCHED">Просмотрен</option></select></label>
            <label>Оценка<input name="rating" type="number" min="1" max="10" defaultValue={row.rating ?? ''}
              placeholder="Без оценки" /></label>
          </div>
          <div className="actions"><button disabled={action.busy}>Сохранить</button>
            <button type="button" className="danger" disabled={action.busy} onClick={() => remove(row)}>Удалить</button></div>
        </form>}
    </article>)}</div>
  </section>
}

export function Friends() {
  const [query, setQuery] = useState('')
  const [all, setAll] = useState(false)
  const list = useList((all ? '/people' : '/friends') + search(query))
  const action = useAction()

  function toggle(person) {
    action.run(async () => {
      await api('/friends/' + person.id, person.friend ? 'DELETE' : 'PUT')
      list.reload()
    })
  }

  return <section><div className="heading"><h1>{all ? 'Поиск друзей' : 'Мои друзья'}</h1>
    <button className="secondary" onClick={() => setAll(!all)}>{all ? 'Мои друзья' : 'Найти друзей'}</button></div>
    <Search label="Поиск по логину" value={query} onChange={setQuery} />
    <ListStatus list={list} empty="Пользователи не найдены." />
    <ErrorMessage message={action.error} />
    <div className="cards">{list.items.map(person => <article className="panel" key={person.id}>
      <h3>{person.username}</h3><p className="meta">{person.publicCollection ? 'Открытая коллекция' : 'Закрытая коллекция'}</p>
      <div className="actions"><button className={person.friend ? 'danger' : 'secondary'} disabled={action.busy}
        onClick={() => toggle(person)}>{person.friend ? 'Удалить из друзей' : 'Добавить в друзья'}</button>
        {person.friend && person.publicCollection && <Link to={'/friends/' + person.id}>Коллекция</Link>}</div>
    </article>)}</div>
  </section>
}
