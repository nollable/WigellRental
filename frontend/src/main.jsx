import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
import '@fontsource-variable/archivo/wdth.css'
import '@fontsource-variable/familjen-grotesk'
import './index.css'
import './styles/themes.css'
import './styles/ui.css'
import App from './App.jsx'
import { installSessionGuard } from './utils/sessionGuard'

installSessionGuard()

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <App />
  </StrictMode>,
)
