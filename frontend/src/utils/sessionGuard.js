// Fångar utgångna inloggningar på ett ställe i stället för i varje fetch-anrop.
//
// Inloggningen sparas som Basic-uppgifter i localStorage. Om de inte längre
// stämmer (lösenordet bytt, användaren borttagen, databasen seedad om) svarar
// backenden 401 på varje anrop, och sidorna blev hängande på "Laddar...".
// Här rensas då den sparade inloggningen och användaren skickas till
// inloggningssidan med ett meddelande.

const LOGIN_URL = '/api/v1/auth/login'
export const SESSION_EXPIRED_PARAM = 'utgangen'

function hasAuthHeader(input, init) {
  const headers = new Headers(
    init?.headers ?? (input instanceof Request ? input.headers : undefined),
  )
  return headers.has('Authorization')
}

function requestUrl(input) {
  if (input instanceof Request) return input.url
  return String(input)
}

export function installSessionGuard() {
  const originalFetch = window.fetch.bind(window)
  let redirecting = false

  window.fetch = async (input, init) => {
    const response = await originalFetch(input, init)

    const isLoginCall = new URL(requestUrl(input), window.location.origin)
      .pathname.startsWith(LOGIN_URL)

    // Bara anrop som skickade inloggningsuppgifter räknas. Fel lösenord vid
    // själva inloggningen hanteras av inloggningsformulären som vanligt.
    if (response.status === 401 && !isLoginCall && hasAuthHeader(input, init)) {
      localStorage.removeItem('auth')
      localStorage.removeItem('user')

      // Flera anrop kan få 401 samtidigt; omdirigera bara en gång
      if (!redirecting) {
        redirecting = true
        window.location.replace(`/login?${SESSION_EXPIRED_PARAM}=1`)
      }
    }

    return response
  }
}
