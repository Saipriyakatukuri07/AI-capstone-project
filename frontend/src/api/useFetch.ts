import { useCallback, useEffect, useState } from 'react'

interface FetchState<T> {
  data: T | null
  error: unknown
  loading: boolean
}

/** Runs `load` on mount and whenever `deps` change. `setData` allows local updates after mutations. */
export function useFetch<T>(load: () => Promise<T>, deps: unknown[]) {
  const [state, setState] = useState<FetchState<T>>({ data: null, error: null, loading: true })
  const [tick, setTick] = useState(0)

  useEffect(() => {
    let cancelled = false
    setState((s) => ({ ...s, error: null, loading: true }))
    load()
      .then((data) => {
        if (!cancelled) setState({ data, error: null, loading: false })
      })
      .catch((error: unknown) => {
        if (!cancelled) setState({ data: null, error, loading: false })
      })
    return () => {
      cancelled = true
    }
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [...deps, tick])

  const reload = useCallback(() => setTick((t) => t + 1), [])
  const setData = useCallback(
    (data: T | null) => setState((s) => ({ ...s, data })),
    [],
  )
  return { ...state, reload, setData }
}
