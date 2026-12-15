import { apiRequest } from '../../api/httpClient'
import type { AdminUser, AuditLogEntry, Role } from '../types/adminUser'
import type { PageResponse } from '../types/page'
import { toQueryString } from './query'

export interface UserFilters {
  q: string
  role: string
  enabled: string
  page: number
}

export interface AuditFilters {
  action: string
  entityType: string
  page: number
}

export const searchUsers = ({ q, role, enabled, page }: UserFilters) =>
  apiRequest<PageResponse<AdminUser>>(
    `/api/v1/admin/users?${toQueryString({ q: q.trim(), role, enabled, page, size: 20 })}`,
  )

export const updateUser = (id: string, change: { enabled?: boolean; role?: Role }) =>
  apiRequest<AdminUser>(`/api/v1/admin/users/${id}`, { method: 'PATCH', body: change })

export const searchAuditLogs = ({ action, entityType, page }: AuditFilters) =>
  apiRequest<PageResponse<AuditLogEntry>>(
    `/api/v1/admin/audit-logs?${toQueryString({ action, entityType, page, size: 30 })}`,
  )
