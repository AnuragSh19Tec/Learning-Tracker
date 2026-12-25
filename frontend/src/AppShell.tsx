import { useEffect, useState, type ReactNode } from 'react'
import { Link, NavLink, useLocation, useNavigate } from 'react-router-dom'
import { clearToken, fetchAims, getToken, lastAimId, rememberAim, type ActiveAim } from './api'

function urlAimId(pathname: string) {
  const match = pathname.match(/^\/aims\/([^/]+)/)
  if (!match || match[1] === 'new') {
    return null
  }
  return match[1]
}

function navGoal(aims: ActiveAim[], pathname: string) {
  const fromUrl = urlAimId(pathname)
  if (fromUrl) {
    return aims.find((aim) => aim.aimId === fromUrl) ?? null
  }
  const confirmed = aims.filter((aim) => aim.status !== 'ARCHIVED' && aim.planStatus === 'CONFIRMED')
  const remembered = lastAimId()
  return confirmed.find((aim) => aim.aimId === remembered) ?? (confirmed.length === 1 ? confirmed[0] : null)
}

export function AppShell({ children }: { children: ReactNode }) {
  const location = useLocation()
  const navigate = useNavigate()
  const signedIn = Boolean(getToken())
  const [aims, setAims] = useState<ActiveAim[]>([])

  useEffect(() => {
    const match = urlAimId(location.pathname)
    if (match) {
      rememberAim(match)
    }
  }, [location.pathname])

  useEffect(() => {
    if (!signedIn) {
      return
    }
    function refreshAims() {
      fetchAims()
        .then(setAims)
        .catch(() => setAims([]))
    }
    refreshAims()
    window.addEventListener('learning-tracker:refresh-nav', refreshAims)
    return () => window.removeEventListener('learning-tracker:refresh-nav', refreshAims)
  }, [signedIn, location.pathname])

  function exit() {
    clearToken()
    setAims([])
    navigate('/login')
  }

  const aim = navGoal(aims, location.pathname)
  const studying = aim?.status !== 'ARCHIVED' && aim?.planStatus === 'CONFIRMED'

  return (
    <div className="app-shell">
      <header className="app-header">
        <Link className="wordmark" to={signedIn ? '/dashboard' : '/login'}>
          Learning Tracker
        </Link>
        {signedIn ? (
          <nav className="app-nav" aria-label="Study">
            <NavLink to="/dashboard">Dashboard</NavLink>
            {studying && aim?.today?.status === 'PENDING' && (
              <NavLink to={`/aims/${aim.aimId}/today`}>Today</NavLink>
            )}
            {aim?.planStatus === 'CONFIRMED' && (
              <NavLink to={`/aims/${aim.aimId}/calendar`}>Calendar</NavLink>
            )}
            {studying && (
              <NavLink to={`/aims/${aim.aimId}/remaining`}>Topics left</NavLink>
            )}
            {aim && (
              <NavLink to={`/aims/${aim.aimId}/plan`}>Plan</NavLink>
            )}
            <button type="button" className="ghost" onClick={exit}>
              Exit
            </button>
          </nav>
        ) : (
          <nav className="app-nav" aria-label="Account">
            <NavLink to="/login">Log in</NavLink>
            <NavLink to="/signup">Sign up</NavLink>
          </nav>
        )}
      </header>
      {children}
    </div>
  )
}
