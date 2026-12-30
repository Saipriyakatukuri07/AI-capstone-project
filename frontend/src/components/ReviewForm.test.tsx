import { describe, expect, it, vi } from 'vitest'
import { fireEvent, render, screen, waitFor } from '@testing-library/react'
import ReviewForm, { MAX_COMMENT_LENGTH } from './ReviewForm'

describe('ReviewForm', () => {
  it('shows a live character counter', () => {
    render(<ReviewForm onSubmit={vi.fn()} />)
    expect(screen.getByText('0/100')).toBeInTheDocument()
    fireEvent.change(screen.getByLabelText('Leave Your Review'), { target: { value: 'Lovely book' } })
    expect(screen.getByText('11/100')).toBeInTheDocument()
  })

  it('limits the comment to 100 characters', () => {
    render(<ReviewForm onSubmit={vi.fn()} />)
    const textarea = screen.getByLabelText('Leave Your Review')
    expect(textarea).toHaveAttribute('maxLength', String(MAX_COMMENT_LENGTH))
    fireEvent.change(textarea, { target: { value: 'x'.repeat(130) } })
    expect(textarea).toHaveValue('x'.repeat(100))
    expect(screen.getByText('100/100')).toBeInTheDocument()
  })

  it('needs a comment and a star rating before Submit is enabled', () => {
    render(<ReviewForm onSubmit={vi.fn()} />)
    const submit = screen.getByRole('button', { name: /Submit/ })
    expect(submit).toBeDisabled()
    fireEvent.change(screen.getByLabelText('Leave Your Review'), { target: { value: 'Great' } })
    expect(submit).toBeDisabled()
    fireEvent.click(screen.getByRole('button', { name: '4 stars' }))
    expect(submit).toBeEnabled()
  })

  it('submits rating and comment, then resets the form', async () => {
    const onSubmit = vi.fn().mockResolvedValue(undefined)
    render(<ReviewForm onSubmit={onSubmit} />)
    fireEvent.change(screen.getByLabelText('Leave Your Review'), { target: { value: 'Great read' } })
    fireEvent.click(screen.getByRole('button', { name: '5 stars' }))
    fireEvent.click(screen.getByRole('button', { name: /Submit/ }))

    await waitFor(() => expect(onSubmit).toHaveBeenCalledWith({ rating: 5, comment: 'Great read' }))
    await waitFor(() => expect(screen.getByText('0/100')).toBeInTheDocument())
  })
})
