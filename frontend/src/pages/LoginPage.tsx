import { useState } from 'react'
import { useNavigate } from 'react-router-dom'
import { useAuth } from '../auth/AuthContext'

export default function LoginPage() {
  const navigate = useNavigate()
  const { login, register } = useAuth()
  const [email, setEmail] = useState('demo@example.com')
  const [password, setPassword] = useState('password123')
  const [mode, setMode] = useState<'login' | 'register'>('login')
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)

  const submit = async (e: React.FormEvent) => {
    e.preventDefault()
    setError(''); setBusy(true)
    try {
      if (mode === 'login') await login(email, password)
      else await register(email, password)
      navigate('/', { replace: true }) // 登录成功 → 跳到任务页
    } catch (err: any) {
      setError(err.message || '操作失败')
    } finally { setBusy(false) }
  }

  return (
    <div className="login-page">
      <div className="login-card">
        <div className="brand">
          <div className="brand-icon">T</div>
          <h1>TaskFlow</h1>
          <p className="brand-sub">智能任务管理 · AI 自动预测优先级</p>
        </div>
        <h2>{mode === 'login' ? '欢迎回来' : '创建账号'}</h2>
        <p className="hint">{mode === 'login' ? '登录后管理你的任务' : '填写邮箱和密码开始使用'}</p>
        <form onSubmit={submit}>
          <label>邮箱</label>
          <input type="email" value={email} onChange={e => setEmail(e.target.value)}
                 placeholder="you@example.com" required />
          <label>密码</label>
          <input type="password" value={password} onChange={e => setPassword(e.target.value)}
                 placeholder="至少 6 位" required />
          {error && <div className="error">{error}</div>}
          <button className="primary" type="submit" disabled={busy}>
            {busy ? '请稍候…' : (mode === 'login' ? '登 录' : '注 册')}
          </button>
        </form>
        <div className="switch">
          {mode === 'login' ? '还没有账号？' : '已有账号？'}
          <button onClick={() => { setMode(mode === 'login' ? 'register' : 'login'); setError('') }}>
            {mode === 'login' ? '立即注册' : '去登录'}
          </button>
        </div>
        <div className="tech-row">
          <span>Spring Boot 4</span><span>React 19</span><span>PostgreSQL</span><span>Python ML</span>
        </div>
      </div>
    </div>
  )
}