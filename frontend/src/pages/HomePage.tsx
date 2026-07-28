import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getKategorije, getKorisnici } from '../api/client'
import type { Kategorija, Korisnik } from '../api/client'
import { useAuth } from '../auth/AuthContext'

export default function HomePage() {
  const { auth, logout } = useAuth()
  const [korisnici, setKorisnici] = useState<Korisnik[]>([])
  const [kategorije, setKategorije] = useState<Kategorija[]>([])
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    async function loadData() {
      try {
        const [korisniciData, kategorijeData] = await Promise.all([getKorisnici(), getKategorije()])
        setKorisnici(korisniciData)
        setKategorije(kategorijeData)
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Greška pri učitavanju podataka.')
      } finally {
        setLoading(false)
      }
    }

    void loadData()
  }, [])

  return (
    <main className="min-h-dvh bg-slate-50 px-6 py-8">
      <div className="mx-auto max-w-2xl space-y-6">
        <div className="flex items-center justify-between">
          <h1 className="text-2xl font-semibold text-teal-700">RezijeApp</h1>
          <button onClick={logout} className="rounded bg-slate-700 px-3 py-1.5 text-sm text-white">
            Odjava
          </button>
        </div>

        <p className="text-slate-600">Ulogovan si kao {auth?.ime}.</p>

        <Link
          to="/novi-trosak"
          className="inline-block rounded bg-teal-700 px-4 py-2 text-sm text-white"
        >
          + Novo zaduženje
        </Link>

        {loading && <p className="text-slate-500">Učitavanje...</p>}
        {error && <p className="text-red-600">{error}</p>}

        {!loading && !error && (
          <>
            <section>
              <h2 className="mb-2 text-lg font-medium text-slate-800">Ukućani</h2>
              <ul className="space-y-1">
                {korisnici.map((k) => (
                  <li key={k.id} className="rounded bg-white p-3 shadow-sm">
                    {k.ime} {k.prezime} — {k.sprat} ({k.email})
                  </li>
                ))}
              </ul>
            </section>

            <section>
              <h2 className="mb-2 text-lg font-medium text-slate-800">Kategorije troška</h2>
              <ul className="space-y-1">
                {kategorije.map((k) => (
                  <li key={k.id} className="rounded bg-white p-3 shadow-sm">
                    {k.naziv}
                  </li>
                ))}
              </ul>
            </section>
          </>
        )}
      </div>
    </main>
  )
}
