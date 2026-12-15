import { useAuth } from '../../state/useAuth'
import { searchUsers } from '../api/adminUserApi'
import { UserTable } from '../components/users/UserTable'
import { DebouncedSearch } from '../components/ui/DebouncedSearch'
import { SelectField } from '../components/ui/Fields'
import { PageHeader } from '../components/ui/PageHeader'
import { Pagination } from '../components/ui/Pagination'
import { useAdminResource } from '../hooks/useAdminResource'
import { useUrlFilters } from '../hooks/useUrlFilters'
import './UsersAdminPage.css'

const defaults = { q: '', role: '', enabled: '' }

export const UsersAdminPage = () => {
  const { user: me } = useAuth()
  const { filters, update, queryKey } = useUrlFilters(defaults)
  const { status, data, error, reload, setData } = useAdminResource(() => searchUsers(filters), queryKey)

  return (
    <>
      <PageHeader title="Kullanıcılar" description="Hesapları arayın, devre dışı bırakın ya da yetkilendirin." />
      <form className="users-filters" role="search" onSubmit={(event) => event.preventDefault()}>
        <DebouncedSearch id="user-search" label="Ara" placeholder="Ad veya e-posta…" value={filters.q} onCommit={(q) => update({ q })} />
        <SelectField id="user-role" label="Rol" value={filters.role} onChange={(event) => update({ role: event.target.value })}>
          <option value="">Tümü</option>
          <option value="USER">Müşteri</option>
          <option value="ADMIN">Yönetici</option>
        </SelectField>
        <SelectField id="user-enabled" label="Durum" value={filters.enabled} onChange={(event) => update({ enabled: event.target.value })}>
          <option value="">Tümü</option>
          <option value="true">Aktif</option>
          <option value="false">Devre dışı</option>
        </SelectField>
      </form>
      {status === 'error' && (
        <p role="alert">
          {error} <button onClick={reload}>Tekrar dene</button>
        </p>
      )}
      {status === 'loading' && !data && <p role="status">Yükleniyor…</p>}
      {data && data.items.length === 0 && <p className="admin-empty">Kullanıcı bulunamadı.</p>}
      {data && data.items.length > 0 && (
        <>
          <UserTable
            users={data.items}
            currentUserId={me?.id ?? ''}
            onUpdated={(updated) => setData({ ...data, items: data.items.map((item) => (item.id === updated.id ? updated : item)) })}
          />
          <Pagination page={data.page} totalPages={data.totalPages} totalItems={data.totalItems} onChange={(page) => update({ page })} />
        </>
      )}
    </>
  )
}
