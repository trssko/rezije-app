import { createContext, useContext, useState, type ReactNode } from 'react'
import * as api from '../api/client'
import type { AuthResponse, LoginData, RegisterData } from '../api/client'

type AuthContextValue = {
  auth: AuthResponse | null
  login: (data: LoginData) => Promise<void>
  register: (data: RegisterData) => Promise<void>
  logout: () => void
}

const AuthContext = createContext<AuthContextValue | null>(null)

function readStoredAuth(): AuthResponse | null {
  const stored = localStorage.getItem('rezije_auth')
  return stored ? (JSON.parse(stored) as AuthResponse) : null
}

export function AuthProvider({ children }: { children: ReactNode }) {
  const [auth, setAuth] = useState<AuthResponse | null>(readStoredAuth)

  function persist(value: AuthResponse) {
    localStorage.setItem('rezije_auth', JSON.stringify(value))
    setAuth(value)
  }

  async function login(data: LoginData) {
    const result = await api.login(data)
    persist(result)
  }

  async function register(data: RegisterData) {
    const result = await api.register(data)
    persist(result)
  }

  function logout() {
    localStorage.removeItem('rezije_auth')
    setAuth(null)
  }

  return <AuthContext.Provider value={{ auth, login, register, logout }}>{children}</AuthContext.Provider>
}

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext)
  if (!ctx) throw new Error('useAuth mora biti pozvan unutar AuthProvider')
  return ctx
}
