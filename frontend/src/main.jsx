import React, { useEffect, useState } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter, Navigate, NavLink, Route, Routes, useNavigate } from 'react-router-dom'
import { api } from './api'
import { ErrorMessage, useAction } from './shared'
import Films from './Films'
import Schedule from './Schedule'
import { Collection, Friends, Login, Profile } from './Accounts'
import './style.css'

function App() {
  const navigate = useNavigate()
  const [user, setUser] = useState(null)
  const [ready, setReady] = useState(false)
  const [error, setError] = useState('')
  const action = useAction()

  useEffect(() => {
    api('/me').then(setUser, failure => setError(failure.message)).finally(() => setReady(true))
  }, [])

  function signOut() {
    action.run(async () => {
      await api('/logout', 'POST')
      setUser(null)
      navigate('/')
    })
  }

  function privatePage(component) {
    return user ? component : <Navigate to="/login" replace />
  }

  return <>
    <header><div className="bar">
      <NavLink to="/" className="brand">Киноархив</NavLink>
      <nav aria-label="Разделы">
        <NavLink to="/" end>Фильмы</NavLink><NavLink to="/schedule">Сеансы</NavLink>
        {user && <><NavLink to="/collection">Моя коллекция</NavLink><NavLink to="/friends">Друзья</NavLink></>}
      </nav>
      <div className="account">{user ? <><NavLink to="/profile">{user.username}</NavLink>
        <button className="secondary" disabled={action.busy} onClick={signOut}>Выйти</button></>
        : <NavLink to="/login">Войти</NavLink>}</div>
    </div></header>
    <main>
      <ErrorMessage message={error || action.error} />
      {!ready ? <p role="status">Загрузка…</p> : <Routes>
        <Route path="/" element={<Films user={user} />} />
        <Route path="/schedule" element={<Schedule user={user} />} />
        <Route path="/login" element={user ? <Navigate to="/" /> : <Login key="login" onLogin={setUser} />} />
        <Route path="/register" element={user ? <Navigate to="/" /> : <Login key="register" register onLogin={setUser} />} />
        <Route path="/profile" element={privatePage(<Profile user={user} onChange={setUser} />)} />
        <Route path="/collection" element={privatePage(<Collection key="own" />)} />
        <Route path="/friends" element={privatePage(<Friends />)} />
        <Route path="/friends/:friendId" element={privatePage(<Collection key="friend" />)} />
        <Route path="*" element={<Navigate to="/" replace />} />
      </Routes>}
    </main>
  </>
}

createRoot(document.getElementById('root')).render(<BrowserRouter><App /></BrowserRouter>)
