import { createBrowserRouter, redirect, type LoaderFunctionArgs } from 'react-router'
import { RouterProvider } from 'react-router/dom'

import { PageLoader } from '@/components/page-loader'
import { selectAccessToken } from '@/lib/auth-slice'
import { refreshSession } from '@/lib/session'
import { RouteError } from './routes/error'
import { RootLayout } from './routes/root'
import { store } from './store'

// The access token lives in memory only, so after a reload the refresh cookie is the only way back in.
async function requireSession({ request }: LoaderFunctionArgs) {
  if (selectAccessToken(store.getState()) || (await refreshSession(store.dispatch))) {
    return null
  }
  const { pathname, search } = new URL(request.url)
  throw redirect(`/login?redirectTo=${encodeURIComponent(pathname + search)}`)
}

function redirectIfSignedIn() {
  if (selectAccessToken(store.getState())) {
    throw redirect('/')
  }
  return null
}

// The layout loads up front; each page is lazy, so it becomes its own chunk that downloads on first visit.
const router = createBrowserRouter([
  {
    path: '/login',
    loader: redirectIfSignedIn,
    ErrorBoundary: RouteError,
    HydrateFallback: PageLoader,
    lazy: async () => ({ Component: (await import('./routes/login')).LoginRoute }),
  },
  {
    path: '/',
    loader: requireSession,
    Component: RootLayout,
    ErrorBoundary: RouteError, // errors in the layout itself
    HydrateFallback: PageLoader, // first page load, while the session check runs and the page chunk downloads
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
