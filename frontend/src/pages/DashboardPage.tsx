import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
  clearToken,
  fetchActiveAim,
  fetchDashboard,
  fetchMe,
  seedWorkedWeek,
  type ActiveAim,
  type Dashboard,
  type MeResponse,
} from '../api'
import { copyText } from '../copyText'

export function DashboardPage() {
  const navigate = useNavigate()
  const [me, setMe] = useState<MeResponse | null>(null)
  const [aim, setAim] = useState<ActiveAim | null>(null)
  const [dashboard, setDashboard] = useState<Dashboard | null>(null)
  const [loaded, setLoaded] = useState(false)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [copied, setCopied] = useState(false)

  useEffect(() => {
    Promise.all([fetchMe(), fetchActiveAim()])
      .then(async ([account, activeAim]) => {
        setMe(account)
        setAim(activeAim)
        if (activeAim?.planStatus === 'CONFIRMED') {
          setDashboard(await fetchDashboard(activeAim.aimId))
        }
        setLoaded(true)
      })
      .catch(() => {
        navigate('/login')
      })
  }, [navigate])

  function exit() {
    clearToken()
    navigate('/login')
  }

  async function loadWorkedWeek() {
    setBusy(true)
    setError('')
    try {
      const seeded = await seedWorkedWeek()
      setAim(seeded)
      setDashboard(await fetchDashboard(seeded.aimId))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not load the worked week')
    } finally {
      setBusy(false)
    }
  }

  const today = dashboard?.today ?? aim?.today ?? null

  return (
    <main className="page">
      <p className="eyebrow">Checkpoint 6 · Dashboard</p>
      <h1>Dashboard</h1>
      <p className="lead">
        {me ? `${me.name}, history stays above, and today’s task stays on its own card.` : 'Loading your account…'}
      </p>

      {dashboard && dashboard.history.length > 0 && (
        <section className="card">
          <h2>Study history</h2>
          <ul className="history-list">
            {dashboard.history.map((day) => (
              <li key={`${day.date}-${day.topic}-${day.outcome}`}>
                <span>{day.date}</span>
                <span>{day.topic}</span>
                <strong>{day.outcome.toLowerCase()}</strong>
              </li>
            ))}
          </ul>
        </section>
      )}

      <section className="card">
        <h2>Active aim</h2>
        {loaded && !aim && <p>No active aim yet.</p>}
        {aim && (
          <dl>
            <div>
              <dt>Title</dt>
              <dd>{aim.title}</dd>
            </div>
            <div>
              <dt>End date</dt>
              <dd>{aim.endDate}</dd>
            </div>
            <div>
              <dt>Daily minutes</dt>
              <dd>{aim.dailyMinutes}</dd>
            </div>
            <div>
              <dt>Plan</dt>
              <dd>{aim.planStatus ?? 'Not generated'}</dd>
            </div>
            {dashboard && (
              <>
                <div>
                  <dt>Days left</dt>
                  <dd>{dashboard.daysLeft}</dd>
                </div>
                <div>
                  <dt>Streak</dt>
                  <dd>{dashboard.streak}</dd>
                </div>
                <div>
                  <dt>Latest score</dt>
                  <dd>{dashboard.latestScore ?? 'None yet'}</dd>
                </div>
                <div>
                  <dt>Note result</dt>
                  <dd>{dashboard.noteResult ?? 'None yet'}</dd>
                </div>
              </>
            )}
          </dl>
        )}
      </section>

      {today && (
        <section className="card">
          <h2>Today’s task</h2>
          <dl>
            <div>
              <dt>Topic</dt>
              <dd>{today.topic}</dd>
            </div>
            <div>
              <dt>Task</dt>
              <dd>{today.task}</dd>
            </div>
            <div>
              <dt>Status</dt>
              <dd>{today.status}</dd>
            </div>
          </dl>
        </section>
      )}

      {dashboard?.progressLine && (
        <section className="card">
          <h2>Latest progress line</h2>
          <input className="progress-line-input" readOnly value={dashboard.progressLine} />
          <div className="actions">
            <button
              type="button"
              onClick={async () => {
                const ok = await copyText(dashboard.progressLine ?? '')
                setCopied(ok)
                if (!ok) {
                  setError('Could not copy the line')
                }
              }}
            >
              Copy the line
            </button>
            {dashboard.whatsappUrl && (
              <a className="button-link" href={dashboard.whatsappUrl} target="_blank" rel="noreferrer">
                Open WhatsApp
              </a>
            )}
            {aim && <Link className="button-link" to={`/aims/${aim.aimId}/share`}>Progress share</Link>}
          </div>
          {copied && <p className="status ok">Copied.</p>}
        </section>
      )}

      {error && <p className="status error">{error}</p>}

      <div className="actions">
        {!aim && <Link className="button-link" to="/aims/new">Create an aim</Link>}
        {aim && aim.planStatus !== 'CONFIRMED' && (
          <Link className="button-link" to={`/aims/${aim.aimId}/plan`}>Review plan</Link>
        )}
        {aim && aim.planStatus === 'CONFIRMED' && today?.status === 'PENDING' && (
          <Link className="button-link" to={`/aims/${aim.aimId}/today`}>Study today</Link>
        )}
        {aim && aim.planStatus === 'CONFIRMED' && (
          <>
            <Link className="button-link" to={`/aims/${aim.aimId}/calendar`}>Calendar</Link>
            <Link className="button-link" to={`/aims/${aim.aimId}/remaining`}>Topics still left</Link>
          </>
        )}
        <button type="button" className="secondary" onClick={loadWorkedWeek} disabled={busy}>
          {busy ? 'Loading week…' : 'Load worked week'}
        </button>
        <button type="button" className="secondary" onClick={exit}>Exit</button>
      </div>
    </main>
  )
}
