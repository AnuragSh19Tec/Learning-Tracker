import { Link } from 'react-router-dom'
import { useProgressShare } from '../hooks/useProgressShare'

export function ProgressSharePage() {
  const { share, copied, error, copyError, copyLine } = useProgressShare()

  return (
    <main className="page">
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
