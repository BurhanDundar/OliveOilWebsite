import { apiRequest } from '../../api/httpClient'
import type { Dashboard } from '../types/dashboard'

export const fetchDashboard = (days: number) => apiRequest<Dashboard>(`/api/v1/admin/dashboard?days=${days}`)
