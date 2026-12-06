// Alla teman som temaväljaren visar. Färgerna (CSS-variablerna) ligger i
// index.css (light, dark) och styles/themes.css (resten).
//   mode:   'light' | 'dark', styr data-mode (mörka scrollbars, datumväljare m.m.)
//   color:  webbläsarens theme-color (adressfältet på mobil), = --bg-chrome
//   swatch: tre färger som förhandsvisning i menyn
export const THEMES = [
  { id: 'light', label: 'Ljus', mode: 'light', color: '#ffffff', swatch: ['#f5f5f5', '#ffffff', '#3a7afe'] },
  { id: 'dark', label: 'Mörk', mode: 'dark', color: '#11151c', swatch: ['#11151c', '#1c222d', '#3a7afe'] },
  { id: 'claude', label: 'Claude', mode: 'dark', color: '#1f1e1d', swatch: ['#1f1e1d', '#30302e', '#c96442'] },
  { id: 'colorful', label: 'Färgglad', mode: 'light', color: '#ffffff', swatch: ['#f6f1ff', '#7c3aed', '#db2777'] },
  { id: 'synthwave', label: 'Synthwave', mode: 'dark', color: '#1a1029', swatch: ['#1a1029', '#ff2e97', '#2de2e6'] },
  { id: 'forest', label: 'Skog', mode: 'dark', color: '#0f1712', swatch: ['#0f1712', '#1a261e', '#2b8f52'] },
  { id: 'contrast', label: 'Hög kontrast', mode: 'dark', color: '#000000', swatch: ['#000000', '#ffffff', '#ffd400'] },
]

// Valet "Automatiskt" sparas inte, då följer appen systemets ljust/mörkt
export const AUTO = 'auto'

// localStorage: 'theme' = valt tema-id, 'themeMeta' = { mode, color } så att
// scriptet i index.html kan sätta rätt läge innan React (och denna fil) laddats
const STORAGE_KEY = 'theme'
const META_KEY = 'themeMeta'

export function findTheme(id) {
  return THEMES.find((t) => t.id === id)
}

export function systemThemeId() {
  return window.matchMedia('(prefers-color-scheme: dark)').matches ? 'dark' : 'light'
}

export function loadChoice() {
  const id = localStorage.getItem(STORAGE_KEY)
  return findTheme(id) ? id : AUTO
}

export function saveChoice(choice) {
  if (choice === AUTO) {
    localStorage.removeItem(STORAGE_KEY)
    localStorage.removeItem(META_KEY)
    return
  }
  const theme = findTheme(choice)
  localStorage.setItem(STORAGE_KEY, theme.id)
  localStorage.setItem(META_KEY, JSON.stringify({ mode: theme.mode, color: theme.color }))
}

export function resolveTheme(choice) {
  return findTheme(choice === AUTO ? systemThemeId() : choice)
}

export function applyTheme(theme) {
  const root = document.documentElement

  // Tillfällig klass som tonar över alla färger mjukt
  root.classList.add('theme-transition')
  root.dataset.theme = theme.id
  root.dataset.mode = theme.mode
  document.querySelector('meta[name="theme-color"]')?.setAttribute('content', theme.color)
  window.setTimeout(() => root.classList.remove('theme-transition'), 350)
}
