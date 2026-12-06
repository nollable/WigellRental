// Pris med mellanslag som tusentalsavgränsare, t.ex. 11 997
export const formatPrice = value => Number(value).toLocaleString('sv-SE')

// "1 dag", "3 dagar"
export const pluralDays = n => `${n} ${n === 1 ? 'dag' : 'dagar'}`

// "1 aktiv av 1 bokning", "2 aktiva av 5 bokningar"
export const activeOfTotal = (active, total) =>
  `${active} ${active === 1 ? 'aktiv' : 'aktiva'} av ${total} ${
    total === 1 ? 'bokning' : 'bokningar'
  }.`
