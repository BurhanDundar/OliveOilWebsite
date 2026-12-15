export type Role = 'USER' | 'ADMIN'

export interface AdminUser {
  id: string
  email: string
  fullName: string
  role: Role
  enabled: boolean
  locked: boolean
  createdAt: string
}

export interface AuditLogEntry {
  id: string
  actorEmail: string
  action: string
  entityType: string
  entityId: string
  details: string | null
  createdAt: string
}
