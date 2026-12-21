import { useEffect, useState } from 'react'
import { Link, useParams } from 'react-router-dom'
import { fetchProgressShare, type ProgressShare } from '../api'
import { copyText } from '../copyText'

export function ProgressSharePage() {
  const { aimId } = useParams()
  const [share, setShare] = useState<ProgressShare | null>(null)
  const [copied, setCopied] = useState(false)
  const [error, setError] = useState('')
  const [copyError, setCopyError] = useState('')

  useEffect(() => {
    if (!aimId) {
      return
    }
    fetchProgressShare(aimId)
      .then(setShare)
      .catch((err: unknown) => {
        setError(err instanceof Error ? err.message : 'Could not load the progress line')
      })
  }, [aimId])

  async function copyLine() {
    if (!share) {
      return
    }
    setCopyError('')
    const ok = await copyText(share.progressLine)
    if (ok) {
      setCopied(true)
      return
    }
    setCopyError('Select the line and copy it.')
    const input = document.querySelector<HTMLInputElement>('.progress-line-input')
    input?.focus()
    input?.select()
  }

  return (
    <main className="page">
      <p className="eyebrow">Checkpoint 6 · Progress share</p>
      <h1>Daily progress line</h1>
      <p className="lead">The line uses the topic, the quiz score, and one sentence from the note.</p>
      <section className="card">
        {share && (
          <>
            <input className="progress-line-input" readOnly value={share.progressLine} />
            <dl>
              <div>
                <dt>Topic</dt>
                <dd>{share.topic}</dd>
              </div>
              <div>
                <dt>Quiz score</dt>
                <dd>{share.scorePercent}%</dd>
              </div>
              <div>
                <dt>Note sentence</dt>
                <dd>{share.noteSentence}</dd>
              </div>
            </dl>
            <div className="actions">
              <button type="button" onClick={copyLine}>Copy the line</button>
              <a className="button-link" href={share.whatsappUrl} target="_blank" rel="noreferrer">
                Open WhatsApp
              </a>
            </div>
            {copied && <p className="status ok">Copied.</p>}
            {copyError && <p className="status error">{copyError}</p>}
          </>
        )}
        {!share && !error && <p>Finish a study day to create the progress line.</p>}
        {error && <p className="status error">{error}</p>}
      </section>
      <p className="switch"><Link to="/dashboard">Back to dashboard</Link></p>
    </main>
  )
}
