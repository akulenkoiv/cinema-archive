export async function api(path, method = 'GET', body) {
  const headers = {}
  if (method !== 'GET') {
    const response = await fetch('/api/csrf')
    if (!response.ok) throw new Error('Не удалось получить токен формы')
    const csrf = await response.json()
    headers[csrf.headerName] = csrf.token
  }

  if (body && !(body instanceof URLSearchParams)) {
    headers['Content-Type'] = 'application/json'
    body = JSON.stringify(body)
  }

  const response = await fetch('/api' + path, { method, headers, body })
  const raw = await response.text()
  const data = raw && response.headers.get('content-type')?.includes('json') ? JSON.parse(raw) : null

  if (!response.ok) {
    const messages = {
      400: 'Проверьте заполнение полей',
      401: path === '/login' ? 'Неверный логин или пароль' : 'Войдите в систему',
      403: 'Действие недоступно',
      404: 'Запись не найдена',
      409: 'Такая запись уже существует',
    }
    throw new Error(data?.message || messages[response.status] || 'Ошибка сервера')
  }

  return data
}

export function search(query) {
  return '?q=' + encodeURIComponent(query)
}
