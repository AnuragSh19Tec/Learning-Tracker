import { useEffect, useState } from 'react'
import { useParams } from 'react-router-dom'
import { fetchProgressShare, type ProgressShare } from '../api'
import { copyText } from '../copyText'

export function useProgressShare() {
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

  return { share, copied, error, copyError, copyLine }
}
