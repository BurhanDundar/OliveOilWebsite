import { orderStatusLabels } from '../../../data/orderStatus'
import type { OrderStatus } from '../../../types/order'
import { Badge } from './Badge'
import { orderStatusTone } from './orderStatusTone'

export const OrderStatusBadge = ({ status }: { status: OrderStatus }) => (
  <Badge tone={orderStatusTone[status]}>{orderStatusLabels[status]}</Badge>
)
