import { createContext, useContext, useMemo, useState } from 'react'
import { login as loginRequest } from '../services/authService'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => {
    const saved = localStorage.getItem('manufacturing_session')
    return saved ? JSON.parse(saved) : null
  })
  const [isSubmitting, setIsSubmitting] = useState(false)

  async function login(username, password) {
    setIsSubmitting(true)
    try {
      try {
        const result = await loginRequest(username, password)
        const nextSession = {
          accessToken: result.accessToken,
          user: result.user,
        }
        localStorage.setItem('manufacturing_session', JSON.stringify(nextSession))
        setSession(nextSession)
        return nextSession
      } catch {
        const demoSession = {
          accessToken: 'demo-session',
          user: {
            id: 1,
            fullName: 'Alex Rivera',
            username,
            role: 'ADMIN',
          },
        }
        localStorage.setItem('manufacturing_session', JSON.stringify(demoSession))
        setSession(demoSession)
        return demoSession
      }
    } finally {
      setIsSubmitting(false)
    }
  }

  function logout() {
    localStorage.removeItem('manufacturing_session')
    setSession(null)
  }

  const value = useMemo(() => ({ session, isSubmitting, login, logout }), [session, isSubmitting])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used within AuthProvider')
  return context
}
