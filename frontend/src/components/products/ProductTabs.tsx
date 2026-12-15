import { useState } from 'react'
import type { Product } from '../../types/product'
import './ProductTabs.css'

type TabId = 'description' | 'nutrition' | 'delivery'

const tabs: { id: TabId; label: string }[] = [
  { id: 'description', label: 'Ürün Açıklaması' },
  { id: 'nutrition', label: 'Besin Değerleri' },
  { id: 'delivery', label: 'Teslimat' },
]

const PLACEHOLDER_NOTICE = 'Yer tutucu içerik: doğrulanmış ürün bilgisi eklenene kadar gösterilmektedir.'

const tabContent = (product: Product): Record<TabId, string> => ({
  description: product.shortDescription,
  nutrition: `Besin değerleri henüz eklenmedi. ${PLACEHOLDER_NOTICE}`,
  delivery: `Siparişler 1–3 iş günü içinde teslim edilmek üzere hazırlanır. ${PLACEHOLDER_NOTICE}`,
})

export const ProductTabs = ({ product }: { product: Product }) => {
  const [activeTab, setActiveTab] = useState<TabId>('description')

  return (
    <div className="product-tabs">
      <div className="product-tabs__list" role="tablist" aria-label="Ürün bilgileri">
        {tabs.map((tab) => (
          <button
            key={tab.id}
            id={`tab-${tab.id}`}
            type="button"
            role="tab"
            aria-selected={activeTab === tab.id}
            aria-controls={`panel-${tab.id}`}
            className="product-tabs__tab"
            onClick={() => setActiveTab(tab.id)}
          >
            {tab.label}
          </button>
        ))}
      </div>
      <div id={`panel-${activeTab}`} role="tabpanel" aria-labelledby={`tab-${activeTab}`} className="product-tabs__panel">
        <p>{tabContent(product)[activeTab]}</p>
      </div>
    </div>
  )
}
