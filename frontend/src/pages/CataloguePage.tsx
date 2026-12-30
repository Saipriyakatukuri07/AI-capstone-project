import { useEffect, useState } from 'react'
import type { FormEvent } from 'react'
import { useSearchParams } from 'react-router-dom'
import { api } from '../api/endpoints'
import type { Book, BookFormat } from '../api/types'
import { useFetch } from '../api/useFetch'
import { useAuth } from '../auth/AuthContext'
import BookCard from '../components/BookCard'
import ErrorMessage from '../components/ErrorMessage'
import Pagination from '../components/Pagination'

const LANGUAGES = ['English', 'Hindi']
const FORMATS: { value: BookFormat; label: string }[] = [
  { value: 'PAPERBACK', label: 'Paperback' },
  { value: 'HARDCOVER', label: 'Hard Cover' },
  { value: 'EBOOK', label: 'eBook' },
]
const PRICE_RANGES = [
  { value: '0-200', label: 'Under ₹200' },
  { value: '200-400', label: '₹200 - ₹400' },
  { value: '400-600', label: '₹400 - ₹600' },
  { value: '600-', label: 'Above ₹600' },
]
const SORTS = [
  { value: 'price,asc', label: 'Price: Low to High' },
  { value: 'price,desc', label: 'Price: High to Low' },
  { value: 'title,asc', label: 'Title: A to Z' },
  { value: 'copiesSold,desc', label: 'Best selling' },
  { value: 'publishedOn,desc', label: 'Newest' },
]
const FILTER_KEYS = ['q', 'category', 'authorId', 'language', 'format', 'minPrice', 'maxPrice', 'sort']

function Section({ title, books, error }: { title: string; books: Book[] | null; error: unknown }) {
  return (
    <section className="book-section">
      <h2>{title}</h2>
      <ErrorMessage error={error} />
      <div className="book-grid">
        {books?.map((book) => <BookCard key={book.id} book={book} />)}
      </div>
    </section>
  )
}

export default function CataloguePage() {
  const { token } = useAuth()
  const [params, setParams] = useSearchParams()
  const [searchText, setSearchText] = useState(params.get('q') ?? '')

  const q = params.get('q') ?? ''
  const category = params.get('category') ?? ''
  const authorId = params.get('authorId') ?? ''
  const language = params.get('language') ?? ''
  const format = params.get('format') ?? ''
  const minPrice = params.get('minPrice') ?? ''
  const maxPrice = params.get('maxPrice') ?? ''
  const sort = params.get('sort') ?? ''
  const page = Number(params.get('page') ?? 0)
  const priceRange = minPrice || maxPrice ? `${minPrice}-${maxPrice}` : ''
  const filtersActive = FILTER_KEYS.some((key) => params.has(key))

  useEffect(() => setSearchText(q), [q])

  function update(patch: Record<string, string | undefined>) {
    const next = new URLSearchParams(params)
    Object.entries(patch).forEach(([key, value]) => (value ? next.set(key, value) : next.delete(key)))
    if (!('page' in patch)) next.delete('page')
    setParams(next)
  }

  const categories = useFetch(() => api.listCategories(), [])
  const recommended = useFetch(
    () => (token ? api.listRecommended() : Promise.resolve(null)),
    [token],
  )
  const bestsellers = useFetch(() => api.listBestsellers(), [])
  const newLaunches = useFetch(() => api.listNewLaunches(), [])

  const results = useFetch(() => {
    if (!filtersActive || (category && !categories.data)) return Promise.resolve(null)
    const [min, max] = priceRange.split('-')
    return api.searchBooks({
      q: q || undefined,
      categoryId: category
        ? (categories.data?.find((c) => c.name.toLowerCase() === category.toLowerCase())?.id ?? 0)
        : undefined,
      authorId: authorId ? Number(authorId) : undefined,
      language: language || undefined,
      format: (format || undefined) as BookFormat | undefined,
      minPrice: min ? Number(min) : undefined,
      maxPrice: max ? Number(max) : undefined,
      sort: sort || undefined,
      page,
      size: 9,
    })
  }, [params.toString(), categories.data])

  function handleSearch(e: FormEvent) {
    e.preventDefault()
    update({ q: searchText.trim() })
  }

  function handlePrice(value: string) {
    const [min, max] = value.split('-')
    update({ minPrice: min || undefined, maxPrice: max || undefined })
  }

  return (
    <div className="catalogue">
      <aside className="category-sidebar" aria-label="Categories">
        <ul>
          <li>
            <button
              type="button"
              className={!category ? 'active' : ''}
              aria-current={!category ? 'true' : undefined}
              onClick={() => update({ category: undefined })}
            >
              All
            </button>
          </li>
          {categories.data?.map((c) => (
            <li key={c.id}>
              <button
                type="button"
                className={category.toLowerCase() === c.name.toLowerCase() ? 'active' : ''}
                aria-current={category.toLowerCase() === c.name.toLowerCase() ? 'true' : undefined}
                onClick={() => update({ category: c.name })}
              >
                {c.name}
              </button>
            </li>
          ))}
        </ul>
      </aside>

      <div className="catalogue-main">
        <div className="filter-row">
          <form className="filter-field" role="search" onSubmit={handleSearch}>
            <label htmlFor="search">Search you want to read here</label>
            <input
              id="search"
              type="search"
              placeholder="Search"
              value={searchText}
              onChange={(e) => setSearchText(e.target.value)}
            />
          </form>
          <div className="filter-field">
            <label htmlFor="language">Language</label>
            <select id="language" value={language} onChange={(e) => update({ language: e.target.value })}>
              <option value="">All</option>
              {LANGUAGES.map((l) => <option key={l} value={l}>{l}</option>)}
            </select>
          </div>
          <div className="filter-field">
            <label htmlFor="format">Format (Paperback, ebook etc)</label>
            <select id="format" value={format} onChange={(e) => update({ format: e.target.value })}>
              <option value="">All</option>
              {FORMATS.map((f) => <option key={f.value} value={f.value}>{f.label}</option>)}
            </select>
          </div>
          <div className="filter-field">
            <label htmlFor="price">Price Range</label>
            <select id="price" value={priceRange} onChange={(e) => handlePrice(e.target.value)}>
              <option value="">All</option>
              {PRICE_RANGES.map((r) => <option key={r.value} value={r.value}>{r.label}</option>)}
            </select>
          </div>
          <div className="filter-field">
            <label htmlFor="sort">Sort by</label>
            <select id="sort" value={sort} onChange={(e) => update({ sort: e.target.value })}>
              <option value="">Relevance</option>
              {SORTS.map((s) => <option key={s.value} value={s.value}>{s.label}</option>)}
            </select>
          </div>
        </div>

        {filtersActive ? (
          <section className="book-section">
            <h2>
              Results{results.data ? ` (${results.data.totalElements})` : ''}
              <button type="button" className="link-button" onClick={() => setParams({})}>
                Clear filters
              </button>
            </h2>
            <ErrorMessage error={results.error} />
            {results.loading && !results.data && <p>Loading…</p>}
            {results.data?.content.length === 0 && <p>No books match your search.</p>}
            <div className="book-grid">
              {results.data?.content.map((book) => <BookCard key={book.id} book={book} />)}
            </div>
            <Pagination
              page={page}
              totalPages={results.data?.totalPages ?? 0}
              onChange={(p) => update({ page: p > 0 ? String(p) : undefined })}
            />
          </section>
        ) : (
          <>
            {token && <Section title="Recommended for You" books={recommended.data} error={recommended.error} />}
            <Section title="Bestsellers this Month" books={bestsellers.data} error={bestsellers.error} />
            <Section title="New Launches" books={newLaunches.data} error={newLaunches.error} />
          </>
        )}
      </div>
    </div>
  )
}
