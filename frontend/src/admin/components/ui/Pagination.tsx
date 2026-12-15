import { Button } from '../../../components/ui/Button'
import './Pagination.css'

interface PaginationProps {
  page: number
  totalPages: number
  totalItems: number
  onChange: (page: number) => void
}

/** Sayfa numarası 0'dan başlar (API ile aynı); ekranda 1'den gösterilir. */
export const Pagination = ({ page, totalPages, totalItems, onChange }: PaginationProps) => (
  <nav className="admin-pagination" aria-label="Sayfalama">
    <span>{totalItems} kayıt</span>
    {totalPages > 1 && (
      <div>
        <Button variant="outline" disabled={page === 0} onClick={() => onChange(page - 1)}>
          Önceki
        </Button>
        <span aria-current="page">
          {page + 1} / {totalPages}
        </span>
        <Button variant="outline" disabled={page + 1 >= totalPages} onClick={() => onChange(page + 1)}>
          Sonraki
        </Button>
      </div>
    )}
  </nav>
)
