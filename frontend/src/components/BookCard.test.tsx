import { describe, expect, it } from 'vitest'
import { fireEvent, render, screen } from '@testing-library/react'
import { MemoryRouter } from 'react-router-dom'
import type { Book } from '../api/types'
import BookCard from './BookCard'

const book: Book = {
  id: 1,
  title: 'Joy of Minimalism',
  description: 'Declutter your life to uncover peace, clarity, and joy.',
  authorId: 7,
  authorName: 'Daniel Reed',
  format: 'PAPERBACK',
  language: 'English',
  price: 149,
  coverImageUrl: '/covers/joy-of-minimalism.png',
  categories: ['Non-fiction', 'Self Help'],
  rating: 4.5,
  deliveryDate: '2026-07-21',
}

describe('BookCard', () => {
  it('renders title, author link, description, format, tags, price and delivery date', () => {
    render(
      <MemoryRouter>
        <BookCard book={book} />
      </MemoryRouter>,
    )

    expect(screen.getByRole('link', { name: 'Joy of Minimalism' })).toHaveAttribute('href', '/books/1')
    expect(screen.getByRole('link', { name: 'Daniel Reed' })).toHaveAttribute('href', '/?authorId=7')
    expect(screen.getByText(book.description as string)).toBeInTheDocument()
    expect(screen.getByText('Paperback')).toBeInTheDocument()
    expect(screen.getByRole('link', { name: 'Self Help' })).toHaveAttribute('href', '/?category=Self%20Help')
    expect(screen.getByText('₹149')).toBeInTheDocument()
    expect(screen.getByText(/Delivery by/)).toHaveTextContent('Delivery by Tue, 21 Jul')
  })

  it('falls back to a generated placeholder when the cover image fails to load', () => {
    render(
      <MemoryRouter>
        <BookCard book={book} />
      </MemoryRouter>,
    )
    fireEvent.error(screen.getByAltText('Cover of Joy of Minimalism'))
    const placeholder = screen.getByRole('img', { name: 'Cover of Joy of Minimalism' })
    expect(placeholder.tagName).toBe('DIV')
    expect(placeholder).toHaveTextContent('Daniel Reed')
  })
})
