import { useEffect, useState } from 'react'
import { Link } from 'react-router-dom'
import { getKategorije, getKorisnici, getTroskovi, oznaciPlaceno } from '../api/client'
import type { Kategorija, Korisnik, Trosak, TrosakLista } from '../api/client'
import { useAuth } from '../auth/AuthContext'

function korisnikIme(korisnici: Korisnik[], id: number): string {
  const korisnik = korisnici.find((k) => k.id === id)
  return korisnik ? `${korisnik.ime} ${korisnik.prezime}` : `#${id}`
}

export default function HomePage() {
  const { auth, logout } = useAuth()
  const [korisnici, setKorisnici] = useState<Korisnik[]>([])
  const [kategorije, setKategorije] = useState<Kategorija[]>([])
  const [troskovi, setTroskovi] = useState<TrosakLista | null>(null)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)

  useEffect(() => {
    async function loadData() {
      try {
        const [korisniciData, kategorijeData, troskoviData] = await Promise.all([
          getKorisnici(),
          getKategorije(),
          getTroskovi(),
        ])
        setKorisnici(korisniciData)
        setKategorije(kategorijeData)
        setTroskovi(troskoviData)
      } catch (err) {
        setError(err instanceof Error ? err.message : 'Greška pri učitavanju podataka.')
      } finally {
        setLoading(false)
      }
    }

    void loadData()
  }, [])

  async function handleOznaciPlaceno(id: number) {
    try {
      const updated = await oznaciPlaceno(id)
      setTroskovi((prev) =>
        prev
          ? {
              ...prev,
              dugujem: prev.dugujem.map((t) => (t.id === updated.id ? updated : t)),
            }
          : prev,
      )
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Greška pri označavanju plaćeno.')
    }
  }

  function trosakRed(trosak: Trosak, drugaStrana: string, dugmePlacanja: boolean) {
    return (
      <li key={trosak.id} className="flex items-center justify-between rounded bg-white p-3 shadow-sm">
        <span>
          {trosak.kategorijaNaziv} — {trosak.iznos} KM ({trosak.mjesec}/{trosak.godina}) — {drugaStrana}
          {trosak.placeno && <span className="ml-2 text-green-600">✓ plaćeno</span>}
        </span>
        {dugmePlacanja && !trosak.placeno && (
          <button
            onClick={() => handleOznaciPlaceno(trosak.id)}
            className="rounded bg-teal-700 px-3 py-1 text-sm text-white"
          >
            Označi plaćeno
          </button>
        )}
      </li>
    )
  }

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

        {!loading && !error && troskovi && (
          <>
            <section>
              <h2 className="mb-2 text-lg font-medium text-slate-800">Dugujem</h2>
              <ul className="space-y-1">
                {troskovi.dugujem.length === 0 && <li className="text-slate-500">Nemaš dugovanja.</li>}
                {troskovi.dugujem.map((t) => trosakRed(t, korisnikIme(korisnici, t.kreiraoKorisnikId), true))}
              </ul>
            </section>

            <section>
              <h2 className="mb-2 text-lg font-medium text-slate-800">Duguju mi</h2>
              <ul className="space-y-1">
                {troskovi.dugujuMi.length === 0 && <li className="text-slate-500">Niko ti ne duguje.</li>}
                {troskovi.dugujuMi.map((t) => trosakRed(t, korisnikIme(korisnici, t.dugujeKorisnikId), false))}
              </ul>
            </section>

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
