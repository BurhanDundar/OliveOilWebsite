import { useState } from 'react'
import { getErrorMessage } from '../../../api/ApiError'
import { Button } from '../../../components/ui/Button'
import { formatDate } from '../../../utils/formatDate'
import { useToast } from '../../../state/useToast'
import { updateUser } from '../../api/adminUserApi'
import type { AdminUser } from '../../types/adminUser'
import { Badge } from '../ui/Badge'
import './UserTable.css'

interface UserTableProps {
  users: AdminUser[]
  currentUserId: string
  onUpdated: (user: AdminUser) => void
}

export const UserTable = ({ users, currentUserId, onUpdated }: UserTableProps) => {
  const { showToast } = useToast()
  const [busyId, setBusyId] = useState<string | null>(null)

  const apply = async (user: AdminUser, change: { enabled?: boolean; role?: AdminUser['role'] }, confirmText: string) => {
    if (!window.confirm(confirmText)) return
    setBusyId(user.id)
    try {
      onUpdated(await updateUser(user.id, change))
      showToast('Kullanıcı güncellendi.')
    } catch (error) {
      showToast(getErrorMessage(error), 'error')
    } finally {
      setBusyId(null)
    }
  }

  return (
    <div className="admin-table-wrap">
      <table className="admin-table">
        <thead>
          <tr>
            <th>Kullanıcı</th>
            <th>Rol</th>
            <th>Durum</th>
            <th>Kayıt</th>
            <th>İşlemler</th>
          </tr>
        </thead>
        <tbody>
          {users.map((user) => {
            const isSelf = user.id === currentUserId
            const busy = busyId === user.id
            return (
              <tr key={user.id}>
                <td>
                  {user.fullName}
                  {isSelf && ' (siz)'}
                  <small className="admin-table__sub">{user.email}</small>
                </td>
                <td>
                  <Badge tone={user.role === 'ADMIN' ? 'info' : 'neutral'}>{user.role === 'ADMIN' ? 'Yönetici' : 'Müşteri'}</Badge>
                </td>
                <td>
                  {user.enabled ? <Badge tone="success">Aktif</Badge> : <Badge tone="danger">Devre dışı</Badge>}
                  {user.locked && <Badge tone="warning">Kilitli</Badge>}
                </td>
                <td>{formatDate(user.createdAt)}</td>
                <td>
                  <div className="user-table__actions">
                    <Button
                      variant="outline"
                      disabled={isSelf || busy}
                      onClick={() =>
                        apply(
                          user,
                          { enabled: !user.enabled },
                          user.enabled
                            ? `${user.email} hesabı devre dışı bırakılsın mı? Açık oturumları sonlandırılır.`
                            : `${user.email} hesabı yeniden etkinleştirilsin mi?`,
                        )
                      }
                    >
                      {user.enabled ? 'Devre dışı bırak' : 'Etkinleştir'}
                    </Button>
                    <Button
                      variant="outline"
                      disabled={isSelf || busy}
                      onClick={() =>
                        apply(
                          user,
                          { role: user.role === 'ADMIN' ? 'USER' : 'ADMIN' },
                          user.role === 'ADMIN'
                            ? `${user.email} kullanıcısının yönetici yetkisi kaldırılsın mı?`
                            : `${user.email} kullanıcısına tam yönetici yetkisi verilsin mi?`,
                        )
                      }
                    >
                      {user.role === 'ADMIN' ? 'Yetkiyi kaldır' : 'Yönetici yap'}
                    </Button>
                  </div>
                </td>
              </tr>
            )
          })}
        </tbody>
      </table>
    </div>
  )
}
