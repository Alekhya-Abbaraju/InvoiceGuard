import { render, screen } from '@testing-library/react'
import { StatusBadge } from './StatusBadge'

describe('StatusBadge', () => {
  it('shows a default label for each status', () => {
    const { rerender } = render(<StatusBadge status="GREEN" />)
    expect(screen.getByText('Looks consistent')).toBeInTheDocument()

    rerender(<StatusBadge status="AMBER" />)
    expect(screen.getByText('Needs review')).toBeInTheDocument()

    rerender(<StatusBadge status="RED" />)
    expect(screen.getByText('Do not approve')).toBeInTheDocument()
  })

  it('allows the label to be overridden', () => {
    render(<StatusBadge status="RED" label="Exact duplicate" />)
    expect(screen.getByText('Exact duplicate')).toBeInTheDocument()
  })
})
