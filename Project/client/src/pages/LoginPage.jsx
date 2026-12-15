import { useEffect, useState } from 'react'
import { Navigate, useNavigate } from 'react-router-dom'
import { Eye, EyeOff, LockKeyhole, UserRound } from 'lucide-react'
import { useAuth } from '../contexts/AuthContext'

export default function LoginPage() {
  const navigate = useNavigate()
  const { session, login, isSubmitting } = useAuth()
  const [username, setUsername] = useState('')
  const [password, setPassword] = useState('')
  const [showPassword, setShowPassword] = useState(false)
  const [error, setError] = useState('')

  useEffect(() => {
    document.title = 'Sign in | Manuflow'
  }, [])

  if (session) return <Navigate to="/" replace />

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')

    if (!username.trim() || !password) {
      setError('Enter both your username and password.')
      return
    }

    try {
      await login(username.trim(), password)
      navigate('/', { replace: true })
    } catch (requestError) {
      setError(requestError.message || 'Unable to sign in')
    }
  }

  return (
    <main className="login-page">
      <section className="login-brand" aria-label="Manuflow manufacturing platform">
        <div className="login-brand-header">
          <div className="login-brand-mark">M</div>
          <div>
            <p>Manufacturing operations</p>
            <h1>Manuflow</h1>
          </div>
        </div>

        <div className="login-brand-content">
          <p className="login-kicker">Connected factory control</p>
          <h2>Plan. Produce. Inspect. Deliver.</h2>
          <p>One secure workspace for every step of the manufacturing lifecycle.</p>
          <div className="role-strip" aria-label="Supported roles">
            <span>Admin</span><span>Planner</span><span>Supervisor</span><span>Inspector</span>
          </div>
        </div>
      </section>

      <section className="login-panel">
        <div className="login-card">
          <p className="login-eyebrow">Production workspace</p>
          <h2>Sign in</h2>
          <p className="login-copy">Access orders, production activity, quality, and dispatch.</p>

          <form onSubmit={handleSubmit} noValidate>
            <label htmlFor="username">Username</label>
            <div className="input-shell">
              <UserRound size={18} aria-hidden="true" />
              <input
                id="username"
                name="username"
                value={username}
                onChange={(event) => setUsername(event.target.value)}
                autoComplete="username"
                placeholder="Enter username"
              />
            </div>

            <label htmlFor="password">Password</label>
            <div className="input-shell">
              <LockKeyhole size={18} aria-hidden="true" />
              <input
                id="password"
                name="password"
                type={showPassword ? 'text' : 'password'}
                value={password}
                onChange={(event) => setPassword(event.target.value)}
                autoComplete="current-password"
                placeholder="Enter password"
              />
              <button
                type="button"
                className="password-toggle"
                onClick={() => setShowPassword((visible) => !visible)}
                aria-label={showPassword ? 'Hide password' : 'Show password'}
              >
                {showPassword ? <EyeOff size={18} /> : <Eye size={18} />}
              </button>
            </div>

            {error && <div className="login-error" role="alert">{error}</div>}

            <button className="login-submit" type="submit" disabled={isSubmitting}>
              {isSubmitting ? 'Signing in...' : 'Sign in'}
            </button>
          </form>
        </div>
        <p className="login-footer">Restricted manufacturing system</p>
      </section>
    </main>
  )
}
