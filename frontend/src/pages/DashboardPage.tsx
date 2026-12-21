import { useEffect, useState } from 'react'
import { Link, useNavigate } from 'react-router-dom'
import { clearToken, fetchActiveAim, fetchMe, type ActiveAim, type MeResponse } from '../api'

export function DashboardPage() {
  const navigate = useNavigate()
  const [me, setMe] = useState<MeResponse | null>(null)
  const [aim, setAim] = useState<ActiveAim | null>(null)
  const [loaded, setLoaded] = useState(false)

  useEffect(() => {
    Promise.all([fetchMe(), fetchActiveAim()])
      .then(([account, activeAim]) => {
        setMe(account)
        setAim(activeAim)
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

  return (
    <main className="page">
      <p className="eyebrow">Checkpoint 4 · Dashboard</p>
      <h1>Dashboard</h1>
      <p className="lead">
        {me ? `${me.name}, study today’s topic, then take the quiz and write a note.` : 'Loading your account…'}
      </p>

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
          </dl>
        )}
      </section>

      {aim?.today && (
        <section className="card">
          <h2>Today’s task</h2>
          <dl>
            <div>
              <dt>Topic</dt>
              <dd>{aim.today.topic}</dd>
            </div>
            <div>
              <dt>Task</dt>
              <dd>{aim.today.task}</dd>
            </div>
            <div>
              <dt>Status</dt>
              <dd>{aim.today.status}</dd>
            </div>
          </dl>
        </section>
      )}

      <div className="actions">
        {!aim && <Link className="button-link" to="/aims/new">Create an aim</Link>}
        {aim && aim.planStatus !== 'CONFIRMED' && (
          <Link className="button-link" to={`/aims/${aim.aimId}/plan`}>Review plan</Link>
        )}
        {aim && aim.planStatus === 'CONFIRMED' && aim.today?.status === 'PENDING' && (
          <Link className="button-link" to={`/aims/${aim.aimId}/today`}>Study today</Link>
        )}
        <button type="button" className="secondary" onClick={exit}>Exit</button>
      </div>
    </main>
  )
}
