import { useEffect, useState, type FormEvent } from 'react'
import { useNavigate } from 'react-router-dom'
import { createTrosak, getKategorije, getKorisnici } from '../api/client'
import type { Kategorija, Korisnik } from '../api/client'
import { useAuth } from '../auth/AuthContext'

const sada = new Date()

export default function NoviTrosakPage() {
  const { auth } = useAuth()
  const navigate = useNavigate()

  const [kategorije, setKategorije] = useState<Kategorija[]>([])
  const [korisnici, setKorisnici] = useState<Korisnik[]>([])
  const [loading, setLoading] = useState(true)
  const [loadError, setLoadError] = useState<string | null>(null)

  const [kategorijaId, setKategorijaId] = useState('')
  const [iznos, setIznos] = useState('')
  const [mjesec, setMjesec] = useState(String(sada.getMonth() + 1))
  const [godina, setGodina] = useState(String(sada.getFullYear()))
  const [dugujeKorisnikId, setDugujeKorisnikId] = useState('')
  const [poruka, setPoruka] = useState('')
  const [error, setError] = useState<string | null>(null)
  const [submitting, setSubmitting] = useState(false)

  useEffect(() => {
    async function loadData() {
      try {
        const [kategorijeData, korisniciData] = await Promise.all([getKategorije(), getKorisnici()])
        setKategorije(kategorijeData)
        setKorisnici(korisniciData.filter((k) => k.id !== auth?.korisnikId))
      } catch (err) {
        setLoadError(err instanceof Error ? err.message : 'Greška pri učitavanju podataka.')
      } finally {
        setLoading(false)
      }
    }

    void loadData()
  }, [auth?.korisnikId])

  async function handleSubmit(e: FormEvent) {
    e.preventDefault()
    setError(null)
    setSubmitting(true)
    try {
      await createTrosak({
        kategorijaId: Number(kategorijaId),
        iznos: Number(iznos),
        mjesec: Number(mjesec),
        godina: Number(godina),
        dugujeKorisnikId: Number(dugujeKorisnikId),
        poruka: poruka.trim() === '' ? undefined : poruka.trim(),
      })
      navigate('/')
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Greška pri kreiranju zaduženja.')
    } finally {
      setSubmitting(false)
    }
  }

  if (loading) {
    return (
      <main className="flex min-h-dvh items-center justify-center bg-slate-50">
        <p className="text-slate-500">Učitavanje...</p>
      </main>
    )
  }

  if (loadError) {
    return (
      <main className="flex min-h-dvh items-center justify-center bg-slate-50">
        <p className="text-red-600">{loadError}</p>
      </main>
    )
  }

  return (
    <main className="flex min-h-dvh items-center justify-center bg-slate-50 px-6">
      <form onSubmit={handleSubmit} className="w-full max-w-sm space-y-4 rounded-lg bg-white p-6 shadow">
        <h1 className="text-2xl font-semibold text-teal-700">Novo zaduženje</h1>

        {error && <p className="text-sm text-red-600">{error}</p>}

        <div>
          <label className="block text-sm font-medium text-slate-700">Kategorija</label>
          <select
            required
            value={kategorijaId}
            onChange={(e) => setKategorijaId(e.target.value)}
            className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
          >
            <option value="" disabled>
              Odaberi kategoriju
            </option>
            {kategorije.map((k) => (
              <option key={k.id} value={k.id}>
                {k.naziv}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700">Iznos (KM)</label>
          <input
            type="number"
            required
            min="0.01"
            step="0.01"
            value={iznos}
            onChange={(e) => setIznos(e.target.value)}
            className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
          />
        </div>

        <div className="flex gap-3">
          <div className="flex-1">
            <label className="block text-sm font-medium text-slate-700">Mjesec</label>
            <input
              type="number"
              required
              min="1"
              max="12"
              value={mjesec}
              onChange={(e) => setMjesec(e.target.value)}
              className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
            />
          </div>
          <div className="flex-1">
            <label className="block text-sm font-medium text-slate-700">Godina</label>
            <input
              type="number"
              required
              value={godina}
              onChange={(e) => setGodina(e.target.value)}
              className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
            />
          </div>
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700">Kome šalješ</label>
          <select
            required
            value={dugujeKorisnikId}
            onChange={(e) => setDugujeKorisnikId(e.target.value)}
            className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
          >
            <option value="" disabled>
              Odaberi osobu
            </option>
            {korisnici.map((k) => (
              <option key={k.id} value={k.id}>
                {k.ime} {k.prezime}
              </option>
            ))}
          </select>
        </div>

        <div>
          <label className="block text-sm font-medium text-slate-700">Poruka (opciono)</label>
          <textarea
            value={poruka}
            onChange={(e) => setPoruka(e.target.value)}
            className="mt-1 w-full rounded border border-slate-300 px-3 py-2"
            rows={2}
          />
        </div>

        <button
          type="submit"
          disabled={submitting}
          className="w-full rounded bg-teal-700 px-4 py-2 text-white disabled:opacity-50"
        >
          {submitting ? 'Slanje...' : 'Pošalji zaduženje'}
        </button>
      </form>
    </main>
  )
}
