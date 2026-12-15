import { createContext, useContext, useEffect, useMemo, useState } from 'react'
import { getCurrentUser, login as loginRequest } from '../services/authService'

const AuthContext = createContext(null)

export function AuthProvider({ children }) {
  const [session, setSession] = useState(() => {
    const saved = localStorage.getItem('manufacturing_session')
    return saved ? JSON.parse(saved) : null
  })
  const [isSubmitting, setIsSubmitting] = useState(false)

  useEffect(() => {
    if (!session?.accessToken) return

    getCurrentUser(session.accessToken)
      .then((user) => {
        const nextSession = { accessToken: session.accessToken, user }
        localStorage.setItem('manufacturing_session', JSON.stringify(nextSession))
        setSession(nextSession)
      })
      .catch(() => {
        localStorage.removeItem('manufacturing_session')
        setSession(null)
      })
  }, [])

  async function login(username, password) {
    setIsSubmitting(true)
    try {
      const result = await loginRequest(username, password)
      const nextSession = {
        accessToken: result.accessToken,
        user: result.user,
      }
      localSessionSet(nextSession)
      return nextSession
    } finally {
      setIsSubmitting(false)
    }
  }

  function localSessionSet(nextSession) {
    localStorage.setItem('manufacturing_session', JSON.stringify(nextSession))
    setSession(nextSession)
  }

  function logout() {
    localStorage.removeItem('manufacturing_session')
    setSession(null)
  }

  const value = useMemo(() => ({
    session,
    isSubmitting,
    login,
    logout,
    hasRole: (...roles) => roles.includes(session?.user?.role),
  }), [session, isSubmitting])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) throw new Error('useAuth must be used within AuthProvider')
  return context
}
