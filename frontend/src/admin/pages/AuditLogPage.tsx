import { Link } from 'react-router-dom'
import { formatDate } from '../../utils/formatDate'
import { searchAuditLogs } from '../api/adminUserApi'
import { SelectField } from '../components/ui/Fields'
import { PageHeader } from '../components/ui/PageHeader'
import { Pagination } from '../components/ui/Pagination'
import { useAdminResource } from '../hooks/useAdminResource'
import { useUrlFilters } from '../hooks/useUrlFilters'
import { auditActionLabels, auditEntityLabels, auditEntityPath } from '../utils/auditLabels'
import './UsersAdminPage.css'

const defaults = { action: '', entityType: '' }

export const AuditLogPage = () => {
  const { filters, update, queryKey } = useUrlFilters(defaults)
  const { status, data, error, reload } = useAdminResource(() => searchAuditLogs(filters), queryKey)

  return (
    <>
      <PageHeader title="Denetim Kaydı" description="Yöneticilerin yaptığı değişiklikler: kim, ne zaman, ne yaptı." />
      <form className="users-filters" role="search" onSubmit={(event) => event.preventDefault()}>
        <SelectField id="audit-action" label="İşlem" value={filters.action} onChange={(event) => update({ action: event.target.value })}>
          <option value="">Tümü</option>
          {Object.entries(auditActionLabels).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </SelectField>
        <SelectField id="audit-entity" label="Kayıt türü" value={filters.entityType} onChange={(event) => update({ entityType: event.target.value })}>
          <option value="">Tümü</option>
          {Object.entries(auditEntityLabels).map(([value, label]) => (
            <option key={value} value={value}>
              {label}
            </option>
          ))}
        </SelectField>
      </form>
      {status === 'error' && (
        <p role="alert">
          {error} <button onClick={reload}>Tekrar dene</button>
        </p>
      )}
      {status === 'loading' && !data && <p role="status">Yükleniyor…</p>}
      {data && data.items.length === 0 && <p className="admin-empty">Kayıt bulunamadı.</p>}
      {data && data.items.length > 0 && (
        <>
          <div className="admin-table-wrap">
            <table className="admin-table">
              <thead>
                <tr>
                  <th>Tarih</th>
                  <th>Yönetici</th>
                  <th>İşlem</th>
                  <th>Ayrıntı</th>
                </tr>
              </thead>
              <tbody>
                {data.items.map((entry) => {
                  const path = auditEntityPath(entry.entityType, entry.entityId)
                  return (
                    <tr key={entry.id}>
                      <td>{formatDate(entry.createdAt)}</td>
                      <td>{entry.actorEmail}</td>
                      <td>{auditActionLabels[entry.action] ?? entry.action}</td>
                      <td>
                        {entry.details}
                        {path && (
                          <small className="admin-table__sub">
                            <Link to={path}>{auditEntityLabels[entry.entityType]} kaydına git</Link>
                          </small>
                        )}
                      </td>
                    </tr>
                  )
                })}
              </tbody>
            </table>
          </div>
          <Pagination page={data.page} totalPages={data.totalPages} totalItems={data.totalItems} onChange={(page) => update({ page })} />
        </>
      )}
    </>
  )
}
