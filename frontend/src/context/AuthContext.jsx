import { createContext, useContext, useMemo, useState } from 'react'

const AuthContext = createContext(null)
const TOKEN_KEY = 'iel_token'
const USER_KEY = 'iel_user'

export function AuthProvider({ children }) {
  const [token, setToken] = useState(() => window.localStorage.getItem(TOKEN_KEY))
  const [user, setUser] = useState(() => {
    const raw = window.localStorage.getItem(USER_KEY)
    return raw ? JSON.parse(raw) : null
  })

  const login = async ({ email, password }) => {
    const nextUser = {
      email,
      name: email?.split('@')?.[0] || 'Officer',
      role: 'Java Developer 2',
    }
    const fakeToken = btoa(`${email}:${password}:${Date.now()}`)
    window.localStorage.setItem(TOKEN_KEY, fakeToken)
    window.localStorage.setItem(USER_KEY, JSON.stringify(nextUser))
    setToken(fakeToken)
    setUser(nextUser)
    return nextUser
  }

  const logout = () => {
    window.localStorage.removeItem(TOKEN_KEY)
    window.localStorage.removeItem(USER_KEY)
    setToken(null)
    setUser(null)
  }

  const value = useMemo(() => ({
    token,
    user,
    isAuthenticated: Boolean(token),
    login,
    logout,
  }), [token, user])

  return <AuthContext.Provider value={value}>{children}</AuthContext.Provider>
}

export function useAuth() {
  const context = useContext(AuthContext)
  if (!context) {
    throw new Error('useAuth must be used inside AuthProvider')
  }
  return context
}
