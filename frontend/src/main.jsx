import { StrictMode } from 'react'
import { createRoot } from 'react-dom/client'
//Esta libreria me permite navegar con URLs reales
import { BrowserRouter } from "react-router";
import './styles/Global.css'
import App from './App.jsx'

createRoot(document.getElementById('root')).render(
  <StrictMode>
    <BrowserRouter>
        <App />
    </BrowserRouter>
  </StrictMode>,
)
