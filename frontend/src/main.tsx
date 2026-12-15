import '@fontsource-variable/cormorant-garamond'
import '@fontsource-variable/dm-sans'
import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import { BrowserRouter } from 'react-router-dom'
import { App } from './App'
import { AuthProvider } from './state/AuthProvider'
import { CartProvider } from './state/CartProvider'
import { ProductsProvider } from './state/ProductsProvider'
import { ToastProvider } from './state/ToastProvider'
import './styles/tokens.css'
import './styles/globals.css'

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <BrowserRouter>
      <ToastProvider>
        <ProductsProvider>
          <AuthProvider>
            <CartProvider>
              <App />
            </CartProvider>
          </AuthProvider>
        </ProductsProvider>
      </ToastProvider>
    </BrowserRouter>
  </StrictMode>,
)
