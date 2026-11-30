import { createTheme } from '@mui/material/styles'

export const theme = createTheme({
  palette: {
    primary: { main: '#1f4e79' },
    secondary: { main: '#f2b705' },
  },
  shape: { borderRadius: 8 },
  typography: {
    fontFamily: '"Lato", "Helvetica", "Arial", sans-serif',
    // Lato has no 500 weight, which MUI uses for buttons, tabs and table headers.
    fontWeightMedium: 700,
  },
})
