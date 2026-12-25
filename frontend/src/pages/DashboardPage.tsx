import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import {
  archiveAim,
  fetchAims,
  fetchDashboard,
  fetchMe,
  rememberAim,
  type ActiveAim,
  type Dashboard,
  type MeResponse,
} from '../api'
import { copyText } from '../copyText'
import { formatDate, formatStatus } from '../format'

type GoalCard = {
  aim: ActiveAim
  dashboard: Dashboard | null
}

export function DashboardPage() {
  const navigate = useNavigate()
  const [me, setMe] = useState<MeResponse | null>(null)
  const [goals, setGoals] = useState<GoalCard[]>([])
  const [loaded, setLoaded] = useState(false)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [copiedId, setCopiedId] = useState('')

  async function loadGoals() {
    const [account, aims] = await Promise.all([fetchMe(), fetchAims()])
    const cards = await Promise.all(
      aims.map(async (aim) => ({
        aim,
        dashboard: aim.planStatus === 'CONFIRMED' ? await fetchDashboard(aim.aimId) : null,
      })),
    )
    setMe(account)
    setGoals(cards)
    setLoaded(true)
  }

  useEffect(() => {
    loadGoals().catch(() => {
      navigate('/login')
    })
  }, [navigate])

  async function onArchive(aimId: string) {
    setBusy(true)
    setError('')
    try {
      await archiveAim(aimId)
      await loadGoals()
      window.dispatchEvent(new Event('learning-tracker:refresh-nav'))
    } catch (err) {
      setError(err instanceof Error ? err.message : 'Could not archive the goal')
    } finally {
      setBusy(false)
    }
  }

  const active = goals.filter(({ aim }) => aim.status !== 'ARCHIVED')
  const past = goals.filter(({ aim }) => aim.status === 'ARCHIVED')

  return (
    <main className="page page-wide">
      <div className="page-heading">
        <div>
          <h1>Dashboard</h1>
          <p className="lead">
            {me ? `${me.name}, continue an active goal or open a past goal.` : 'Loading your account…'}
          </p>
        </div>
        <Link className="button-link" to="/aims/new">Create a goal</Link>
      </div>

      {loaded && goals.length === 0 && (
        <section className="goal-card">
          <p>No goals yet. Create a goal with the topic you want to learn.</p>
        </section>
      )}

      <section className="goal-section">
        <h2>Active goals</h2>
        {loaded && active.length === 0 && <p className="lead">No active goals.</p>}
        <div className="goal-grid">
          {active.map(({ aim, dashboard }) => (
            <GoalPanel
              key={aim.aimId}
              aim={aim}
              dashboard={dashboard}
              busy={busy}
              copied={copiedId === aim.aimId}
              onArchive={() => onArchive(aim.aimId)}
              onCopyFailed={() => setError('Could not copy the line')}
              onCopied={() => setCopiedId(aim.aimId)}
            />
          ))}
        </div>
      </section>

      <section className="goal-section">
        <h2>Past goals</h2>
        {loaded && past.length === 0 && <p className="lead">No past goals yet.</p>}
        <div className="goal-grid">
          {past.map(({ aim, dashboard }) => (
            <GoalPanel
              key={aim.aimId}
              aim={aim}
              dashboard={dashboard}
              busy={busy}
              copied={copiedId === aim.aimId}
              onCopyFailed={() => setError('Could not copy the line')}
              onCopied={() => setCopiedId(aim.aimId)}
            />
          ))}
        </div>
      </section>

      {error && <p className="status error">{error}</p>}
    </main>
  )
}

function GoalPanel({
  aim,
  dashboard,
  busy,
  copied,
  onArchive,
  onCopyFailed,
  onCopied,
}: {
  aim: ActiveAim
  dashboard: Dashboard | null
  busy: boolean
  copied: boolean
  onArchive?: () => void
  onCopyFailed: () => void
  onCopied: () => void
}) {
  const today = dashboard?.today ?? aim.today ?? null
  const past = aim.status === 'ARCHIVED'
  const nextTopic = today?.topic ?? null

  return (
    <article className="goal-card">
      <div className="goal-card-head">
        <h3>{aim.title}</h3>
        <span className="pill">{formatStatus(aim.status)}</span>
      </div>
      <p className="goal-next">
        {nextTopic ? `Next topic: ${nextTopic}` : aim.planStatus === 'CONFIRMED' ? 'No topic waiting' : 'Plan not started'}
      </p>
      <dl>
        <div>
          <dt>End date</dt>
          <dd>{formatDate(aim.endDate)}</dd>
        </div>
        <div>
          <dt>Daily minutes</dt>
          <dd>{aim.dailyMinutes}</dd>
        </div>
        <div>
          <dt>Plan</dt>
          <dd>{aim.planStatus ? formatStatus(aim.planStatus) : 'Not generated'}</dd>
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
          </>
        )}
      </dl>

      {dashboard && dashboard.history.length > 0 && (
        <ul className="history-list">
          {dashboard.history.map((day) => (
            <li key={`${aim.aimId}-${day.date}-${day.topic}-${day.outcome}`}>
              <span>{formatDate(day.date)}</span>
              <span>{day.topic}</span>
              <strong className={`outcome ${day.outcome.toLowerCase()}`}>{formatStatus(day.outcome)}</strong>
            </li>
          ))}
        </ul>
      )}

      {dashboard?.progressLine && (
        <div className="goal-progress">
          <input className="progress-line-input" readOnly value={dashboard.progressLine} />
          <div className="actions">
            <button
              type="button"
              onClick={async () => {
                const ok = await copyText(dashboard.progressLine ?? '')
                if (ok) {
                  onCopied()
                } else {
                  onCopyFailed()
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
            <Link className="button-link" to={`/aims/${aim.aimId}/share`} onClick={() => rememberAim(aim.aimId)}>
              Notes history
            </Link>
          </div>
          {copied && <p className="status ok">Copied.</p>}
        </div>
      )}

      <div className="actions">
        {!past && aim.planStatus !== 'CONFIRMED' && (
          <Link className="button-link" to={`/aims/${aim.aimId}/plan`} onClick={() => rememberAim(aim.aimId)}>
            Review plan
          </Link>
        )}
        {!past && aim.planStatus === 'CONFIRMED' && today?.status === 'PENDING' && (
          <Link className="button-link" to={`/aims/${aim.aimId}/today`} onClick={() => rememberAim(aim.aimId)}>
            Continue
          </Link>
        )}
        {(past || aim.planStatus === 'CONFIRMED') && (
          <>
            <Link className="button-link secondary-link" to={`/aims/${aim.aimId}/plan`} onClick={() => rememberAim(aim.aimId)}>
              Plan
            </Link>
            {aim.planStatus === 'CONFIRMED' && (
              <Link className="button-link secondary-link" to={`/aims/${aim.aimId}/calendar`} onClick={() => rememberAim(aim.aimId)}>
                Calendar
              </Link>
            )}
          </>
        )}
        {!past && aim.planStatus === 'CONFIRMED' && (
          <Link className="button-link secondary-link" to={`/aims/${aim.aimId}/remaining`} onClick={() => rememberAim(aim.aimId)}>
            Topics still left
          </Link>
        )}
        {!past && onArchive && (
          <button type="button" className="secondary" onClick={onArchive} disabled={busy}>
            Archive
          </button>
        )}
      </div>
    </article>
  )
}
