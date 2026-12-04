// Pris med mellanslag som tusentalsavgränsare, t.ex. 11 997
export const formatPrice = value => Number(value).toLocaleString('sv-SE')

// "1 dag", "3 dagar"
export const pluralDays = n => `${n} ${n === 1 ? 'dag' : 'dagar'}`
