import { createBrowserRouter } from 'react-router'
import { RouterProvider } from 'react-router/dom'

import { PageLoader } from '@/components/page-loader'
import { RouteError } from './routes/error'
import { RootLayout } from './routes/root'

// The layout loads up front; each page is lazy, so it becomes its own chunk that downloads on first visit.
const router = createBrowserRouter([
  {
    path: '/',
    Component: RootLayout,
    ErrorBoundary: RouteError, // errors in the layout itself
    HydrateFallback: PageLoader, // first page load, while the page chunk downloads
    children: [
      {
        // Pathless route: a page error renders inside the layout, so the navigation stays usable.
        ErrorBoundary: RouteError,
        children: [
          {
            index: true,
            lazy: async () => ({ Component: (await import('./routes/home')).HomeRoute }),
          },
          {
            path: 'merchants/:merchantId?',
            lazy: async () => ({ Component: (await import('./routes/merchants')).MerchantsRoute }),
          },
          {
            path: 'transactions',
            lazy: async () => ({ Component: (await import('./routes/transactions')).TransactionsRoute }),
          },
          {
            path: '*',
            lazy: async () => ({ Component: (await import('./routes/not-found')).NotFoundRoute }),
          },
        ],
      },
    ],
  },
])

export function AppRouter() {
  return <RouterProvider router={router} />
}
