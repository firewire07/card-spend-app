import { useCallback, useEffect, useRef } from 'react'

import { fetchSuggestions } from '@/features/places/stores/places-thunks'
import { useAppDispatch } from '@/hooks/redux'

const DEBOUNCE_MS = 300

// Waits until the user stops typing
export function usePlaceSuggestions() {
  const dispatch = useAppDispatch()
  const timer = useRef<ReturnType<typeof setTimeout> | undefined>(undefined)

  useEffect(() => () => clearTimeout(timer.current), [])

  return useCallback(
    (input: string) => {
      clearTimeout(timer.current)
      timer.current = setTimeout(() => dispatch(fetchSuggestions(input)), DEBOUNCE_MS)
    },
    [dispatch],
  )
}
