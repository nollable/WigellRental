export default function Home() {
  return (
    <div className="page-fade">
      <div
        style={{
          maxWidth: '800px',
          margin: '0 auto',
          padding: '40px 20px',
          lineHeight: '1.7',
          textAlign: 'center',
        }}
      >
        <h1>Välkommen till Wigell Biluthyrning!</h1>

        <div
          style={{
            maxWidth: '420px',
            margin: '24px auto 32px',
            padding: '18px 20px',
            background: 'var(--info-bg)',
            border: '1px solid var(--info-border)',
            borderRadius: '12px',
            boxShadow: '0 4px 14px rgba(0, 0, 0, 0.06)',
            lineHeight: 1.6,
          }}
        >
          <strong>🔑 Vill du testa sajten?</strong>
          <p style={{ margin: '8px 0' }}>
            Logga in med vårt demokonto i menyn:
          </p>
          <p style={{ margin: 0 }}>
            Användarnamn: <code>demo123</code>
            <br />
            Lösenord: <code>demo123</code>
          </p>
          <p style={{ margin: '10px 0 0', fontSize: '13px', opacity: 0.7 }}>
            Var snäll mot bilarna. Och mot andra som testar.
          </p>
        </div>

        <p>
          För fem år sedan hände något historiskt. Inte lika stort som när
          hjulet uppfanns – men ändå tillräckligt viktigt för att
          Wigellkoncernen skulle uppstå i ett moln av koffein och orealistisk
          optimism.
        </p>

        <h2>Hur allt började</h2>
        <p>
          En kväll satt vår grundare och stirrade på sin kaffekopp som om den
          hade svaren på livet. Plötsligt slog det till:
        </p>
        <blockquote
          style={{
            fontStyle: 'italic',
            opacity: 0.8,
            margin: '20px auto',
            maxWidth: '600px',
          }}
        >
          "Tänk om man… köper en bil… och hyr ut den?"
        </blockquote>
        <p>
          Vanligt folk hade skrattat, sovit, eller gått vidare med sina liv. Men
          inte här. Istället föddes Wigellkoncernen – utan pengar, utan plan och
          utan logga. Bara ren vilja och en bil som knappt startade i
          minusgrader.
        </p>

        <h2>Ett imperium i vardande</h2>
        <p>
          En bil blev två. Två blev fyra. Fyra blev… ett kaos av bokningar,
          papper, kunder som undrade om de fick ta med sina hundar, barn,
          släktingar och en gång till och med en bagge.
        </p>
        <p>
          Excel-dokument brann metaforiskt upp. Parkeringen blev full. Visionen
          blev större.
        </p>

        <h2>Idag</h2>
        <p>
          Idag driver Wigellkoncernen sin biluthyrning med modern teknik,
          digitala bokningar och ett system som faktiskt fungerar – för det
          mesta.
        </p>
        <p>
          Bilarna är fler, kunderna är fler och antalet frågor av typen
          <em> "kan bilen köra själv?"</em> är fortfarande märkligt högt.
        </p>

        <h2>Framtiden</h2>
        <p>
          Detta är bara början. På den här sidan kommer det snart dyka upp mer
          smart, dynamiskt och fantastiskt (eller åtminstone okej) innehåll.
        </p>

        <p style={{ marginTop: '25px', fontWeight: 600 }}>
          Wigellkoncernen började med en bil. Nu är det ett imperium... Typ.
        </p>
      </div>
    </div>
  )
}
