import { afterEach, beforeEach, describe, expect, it, vi } from 'vitest'
import { ApiError, request, TOKEN_KEY } from './client'

function jsonResponse(body: unknown, status = 200, contentType = 'application/json'): Response {
  return new Response(JSON.stringify(body), { status, headers: { 'Content-Type': contentType } })
}

describe('api client', () => {
  const fetchMock = vi.fn<typeof fetch>()

  beforeEach(() => {
    vi.stubGlobal('fetch', fetchMock)
  })
  afterEach(() => {
    fetchMock.mockReset()
    vi.unstubAllGlobals()
  })

  it('calls /api/v1 and sends the Bearer token when logged in', async () => {
    localStorage.setItem(TOKEN_KEY, 'abc.def.ghi')
    fetchMock.mockResolvedValue(jsonResponse([{ id: 1 }]))

    const result = await request<{ id: number }[]>('/books', { query: { q: 'joy', page: 0, sort: undefined } })

    expect(result).toEqual([{ id: 1 }])
    const [url, init] = fetchMock.mock.calls[0]
    expect(url).toBe('/api/v1/books?q=joy&page=0')
    expect((init?.headers as Record<string, string>).Authorization).toBe('Bearer abc.def.ghi')
  })

  it('sends no Authorization header without a token', async () => {
    fetchMock.mockResolvedValue(jsonResponse([]))
    await request('/categories')
    const headers = fetchMock.mock.calls[0][1]?.headers as Record<string, string>
    expect(headers.Authorization).toBeUndefined()
  })

  it('sends JSON bodies', async () => {
    fetchMock.mockResolvedValue(jsonResponse({ token: 't' }))
    await request('/auth/login', { method: 'POST', body: { email: 'a@b.c', password: 'secret123' } })
    const init = fetchMock.mock.calls[0][1]
    expect(init?.method).toBe('POST')
    expect(init?.body).toBe(JSON.stringify({ email: 'a@b.c', password: 'secret123' }))
    expect((init?.headers as Record<string, string>)['Content-Type']).toBe('application/json')
  })

  it('parses application/problem+json into an ApiError with status, detail and errors[]', async () => {
    fetchMock.mockResolvedValue(
      jsonResponse(
        {
          title: 'Bad Request',
          status: 400,
          detail: 'Validation failed',
          errors: [{ field: 'comment', message: 'size must be between 1 and 100' }],
        },
        400,
        'application/problem+json',
      ),
    )

    const error = await request('/books/1/reviews', { method: 'POST', body: {} }).catch((e: unknown) => e)

    expect(error).toBeInstanceOf(ApiError)
    const apiError = error as ApiError
    expect(apiError.status).toBe(400)
    expect(apiError.detail).toBe('Validation failed')
    expect(apiError.errors).toEqual([{ field: 'comment', message: 'size must be between 1 and 100' }])
  })

  it('falls back to the title and handles non-JSON error bodies', async () => {
    fetchMock.mockResolvedValueOnce(jsonResponse({ title: 'Not Found', status: 404 }, 404, 'application/problem+json'))
    const notFound = (await request('/books/9').catch((e: unknown) => e)) as ApiError
    expect(notFound.detail).toBe('Not Found')

    fetchMock.mockResolvedValueOnce(new Response('Bad gateway', { status: 502, statusText: 'Bad Gateway' }))
    const gateway = (await request('/books').catch((e: unknown) => e)) as ApiError
    expect(gateway.status).toBe(502)
    expect(gateway.errors).toEqual([])
  })

  it('returns undefined for 204 responses', async () => {
    fetchMock.mockResolvedValue(new Response(null, { status: 204 }))
    await expect(request('/wishlist/1', { method: 'DELETE' })).resolves.toBeUndefined()
  })

  it('signals unauthorized when a stored token is rejected', async () => {
    localStorage.setItem(TOKEN_KEY, 'expired')
    const listener = vi.fn()
    window.addEventListener('bookworm:unauthorized', listener)
    fetchMock.mockResolvedValue(jsonResponse({ title: 'Unauthorized', status: 401 }, 401, 'application/problem+json'))

    await request('/cart').catch(() => undefined)

    expect(listener).toHaveBeenCalledOnce()
    window.removeEventListener('bookworm:unauthorized', listener)
  })
})
