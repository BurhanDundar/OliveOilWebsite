import { orderStatusLabels } from '../../../data/orderStatus'
import { formatDate } from '../../../utils/formatDate'
import type { StatusHistoryEntry } from '../../types/adminOrder'
import { Panel } from '../ui/Panel'
import './OrderHistory.css'

export const OrderHistory = ({ history }: { history: StatusHistoryEntry[] }) => (
  <Panel title="Geçmiş">
    <ol className="order-history">
      {[...history].reverse().map((entry, index) => (
        <li key={`${entry.createdAt}-${index}`}>
          <strong>{orderStatusLabels[entry.to]}</strong>
          <span>
            {formatDate(entry.createdAt)} · {entry.actorEmail}
          </span>
          {entry.note && <em>{entry.note}</em>}
        </li>
      ))}
    </ol>
  </Panel>
)
