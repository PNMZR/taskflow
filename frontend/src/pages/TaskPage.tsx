import { useEffect, useState } from 'react'
import { api, type PageResponse, type Task, type Priority } from '../api/client'
import { useAuth } from '../auth/AuthContext'

const PRIORITY_COLOR: Record<Priority, string> = {
  HIGH: '#c0392b', MEDIUM: '#d68910', LOW: '#27ae60',
}
const PRIORITY_LABEL: Record<Priority, string> = {
  HIGH: '高', MEDIUM: '中', LOW: '低',
}

export default function TaskPage() {
  const { logout } = useAuth()
  const [data, setData] = useState<PageResponse<Task>>({ content: [], number: 0, size: 10, totalElements: 0 })
  const [title, setTitle] = useState('')
  const [desc, setDesc] = useState('')
  const [error, setError] = useState('')

  const load = () => api.list(0).then(setData).catch(e => setError(e.message))
  useEffect(() => { load() }, [])

  const add = async (e: React.FormEvent) => {
    e.preventDefault()
    if (!title.trim()) return
    setError('')
    try {
      await api.create(title, desc)
      setTitle(''); setDesc(''); load()
    } catch (err: any) { setError(err.message) }
  }

  const remove = async (id: number) => { await api.remove(id); load() }

  return (
    <div className="app-shell">
      <header className="topbar">
        <div className="topbar-inner">
          <div className="logo"><span className="logo-mark">T</span> TaskFlow</div>
          <div className="user-area">
            <span className="user-badge">demo@example.com</span>
            <button className="ghost" onClick={() => { logout(); location.href = '/login' }}>退出登录</button>
          </div>
        </div>
      </header>
      <main className="main">
        <div className="welcome">
          <h1>我的任务</h1>
          <p>创建任务后，系统会自动调用机器学习模型预测优先级。</p>
        </div>
        <section className="card create-card">
          <h3>创建新任务</h3>
          <form onSubmit={add}>
            <div className="form-row">
              <input value={title} onChange={e => setTitle(e.target.value)}
                     placeholder="任务标题（试试输入「紧急：修复线上故障」）" />
              <input value={desc} onChange={e => setDesc(e.target.value)} placeholder="描述（选填）" />
              <button className="primary" type="submit">创建（自动预测优先级）</button>
            </div>
          </form>
          {error && <div className="error">{error}</div>}
        </section>
        <section className="card list-card">
          <div className="list-head">
            <h3>任务列表</h3><span className="count">共 {data.totalElements} 个任务</span>
          </div>
          <ul className="task-list">
            {data.content.map(t => (
              <li key={t.id} className="task-item">
                <div className="task-main">
                  <span className="priority-tag" style={{ background: PRIORITY_COLOR[t.priority ?? 'MEDIUM'] }}>
                    {PRIORITY_LABEL[t.priority ?? 'MEDIUM']} · {t.priority ?? 'MEDIUM'}
                  </span>
                  <div className="task-text">
                    <div className="task-title">{t.title}</div>
                    {t.description && <div className="task-desc">{t.description}</div>}
                  </div>
                </div>
                <button className="danger" onClick={() => remove(t.id)}>删除</button>
              </li>
            ))}
            {data.content.length === 0 && <li className="empty">暂无任务，创建一个试试吧。</li>}
          </ul>
        </section>
        <footer className="footer">Powered by Spring Boot 4 · PostgreSQL 16 · Python scikit-learn</footer>
      </main>
    </div>
  )
}