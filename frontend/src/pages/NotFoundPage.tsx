import { PlaceholderPage } from './PlaceholderPage'

export const NotFoundPage = ({ message = 'Aradığınız sayfa bulunamadı.' }: { message?: string }) => (
  <PlaceholderPage title="Sayfa Bulunamadı" description={message} />
)
