import { useId } from 'react'

// Märket: en väg som svänger upp mot horisonten, med streckad mittlinje.
// Vägen ritas i currentColor (temats textfärg) och kantremsan i --accent,
// så loggan följer alla teman utan egna färger. Mittlinjen är en mask,
// dvs. ett hål i vägen, och syns därför mot vilken bakgrund som helst.
export default function Logo({ className }) {
  // useId ger ett unikt id per instans, så att flera loggor på samma sida
  // inte delar mask
  const maskId = `logo-cut-${useId()}`

  return (
    <svg
      className={className}
      viewBox="0 0 64 64"
      aria-hidden="true"
      focusable="false"
    >
      <mask id={maskId}>
        <rect width="64" height="64" fill="#fff" />
        <path
          d="M16 58 C22 40 34 26 56 15"
          fill="none"
          stroke="#000"
          strokeWidth="2.6"
          strokeDasharray="7 5"
          strokeLinecap="round"
        />
      </mask>
      <path
        mask={`url(#${maskId})`}
        fill="currentColor"
        d="M2 60 C10 38 26 20 60 10 C44 22 34 38 30 60 Z"
      />
      <path
        fill="var(--accent)"
        d="M35 60 C38 42 46 28 62 15 C58 27 52 42 49 60 Z"
      />
    </svg>
  )
}
