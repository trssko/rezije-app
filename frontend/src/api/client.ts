const API_URL = import.meta.env.VITE_API_URL ?? 'http://localhost:8080'

export type AuthResponse = {
  token: string
  korisnikId: number
  ime: string
}

export type RegisterData = {
  email: string
  lozinka: string
  ime: string
  prezime: string
  sprat: string
}

export type LoginData = {
  email: string
  lozinka: string
}

function readToken(): string | null {
  const stored = localStorage.getItem('rezije_auth')
  if (!stored) return null
  return (JSON.parse(stored) as AuthResponse).token
}

async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const token = readToken()

  const response = await fetch(`${API_URL}${path}`, {
    ...options,
    headers: {
      'Content-Type': 'application/json',
      ...(token ? { Authorization: `Bearer ${token}` } : {}),
      ...options.headers,
    },
  })

  if (!response.ok) {
    const body = await response.json().catch(() => null)
    throw new Error(body?.message ?? `Greška (${response.status})`)
  }

  if (response.status === 204) {
    return undefined as T
  }

  return response.json() as Promise<T>
}

export function register(data: RegisterData): Promise<AuthResponse> {
  return request<AuthResponse>('/api/auth/register', {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export function login(data: LoginData): Promise<AuthResponse> {
  return request<AuthResponse>('/api/auth/login', {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export function get<T>(path: string): Promise<T> {
  return request<T>(path)
}

export type Korisnik = {
  id: number
  email: string
  ime: string
  prezime: string
  sprat: string
}

export type Kategorija = {
  id: number
  naziv: string
}

export function getKorisnici(): Promise<Korisnik[]> {
  return get<Korisnik[]>('/api/korisnici')
}

export function getKategorije(): Promise<Kategorija[]> {
  return get<Kategorija[]>('/api/kategorije')
}

export type Trosak = {
  id: number
  kategorijaId: number
  kategorijaNaziv: string
  kreiraoKorisnikId: number
  dugujeKorisnikId: number
  iznos: number
  mjesec: number
  godina: number
  placeno: boolean
}

export type NoviTrosakData = {
  kategorijaId: number
  iznos: number
  mjesec: number
  godina: number
  dugujeKorisnikId: number
  poruka?: string
}

export function createTrosak(data: NoviTrosakData): Promise<Trosak> {
  return request<Trosak>('/api/troskovi', {
    method: 'POST',
    body: JSON.stringify(data),
  })
}

export type TrosakLista = {
  dugujem: Trosak[]
  dugujuMi: Trosak[]
}

export function getTroskovi(): Promise<TrosakLista> {
  return get<TrosakLista>('/api/troskovi')
}

export function oznaciPlaceno(id: number): Promise<Trosak> {
  return request<Trosak>(`/api/troskovi/${id}`, { method: 'PATCH' })
}
