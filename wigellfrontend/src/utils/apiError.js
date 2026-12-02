// Läser felmeddelandet ur ett ProblemDetail-svar (RFC 7807) från backenden.
// Valideringsfel har en lista "errors" med { field, message }; då visas fältens meddelanden.
// Går svaret inte att läsa (t.ex. inte JSON) används fallback-texten.
export async function getErrorMessage(response, fallback) {
  try {
    const problem = await response.json()

    if (Array.isArray(problem?.errors) && problem.errors.length > 0) {
      return problem.errors.map(error => error.message).join('\n')
    }
    if (problem?.detail) {
      return problem.detail
    }
  } catch {
    // Inget JSON-innehåll i svaret
  }
  return fallback
}
