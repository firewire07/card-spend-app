import Chip from '@mui/material/Chip'
import { useEffect, useState } from 'react'

import { getJson } from './http'
import type { Page } from './types'

type Status = { state: 'checking' } | { state: 'up'; merchants: number } | { state: 'down' }

// Shows that the browser reaches the API through the proxy (Vite in dev, nginx in Docker).
export function ApiStatus() {
  const [status, setStatus] = useState<Status>({ state: 'checking' })

  useEffect(() => {
    // StrictMode runs effects twice in dev; aborting in the cleanup cancels the first request.
    const controller = new AbortController()
    getJson<Page<unknown>>('/api/v1/merchants?size=1', controller.signal)
      .then((page) => setStatus({ state: 'up', merchants: page.totalElements }))
      .catch((error: unknown) => {
        if (!controller.signal.aborted) {
          console.warn('API not reachable', error)
          setStatus({ state: 'down' })
        }
      })
    return () => controller.abort()
  }, [])

  if (status.state === 'checking') {
    return <Chip size="small" label="Checking API…" />
  }
  if (status.state === 'down') {
    return <Chip size="small" color="error" label="API not reachable" />
  }
  return <Chip size="small" color="success" label={`API connected · ${status.merchants} saved merchants`} />
}
