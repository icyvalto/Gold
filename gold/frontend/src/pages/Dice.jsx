import { useEffect, useState } from 'react'
import { api, fmt } from '../api'
import SourceNote from '../components/SourceNote'

const POINTS_PER_RANGE_NUMBER = 20 // must match GameRules.DICE_POINTS_PER_RANGE_NUMBER

// Turns a cooldown end time into "mm:ss" and ticks every second.
function useCountdown(until) {
  const [now, setNow] = useState(Date.now())
  useEffect(() => {
    if (!until) return
    const id = setInterval(() => setNow(Date.now()), 1000)
    return () => clearInterval(id)
  }, [until])
  if (!until) return null
  const ms = new Date(until).getTime() - now
  if (ms <= 0) return '00:00'
  const s = Math.ceil(ms / 1000)
  return `${String(Math.floor(s / 60)).padStart(2, '0')}:${String(s % 60).padStart(2, '0')}`
}

export default function Dice({ me, refresh }) {
  const [range, setRange] = useState(6)
  // Kept as text so the box can be empty while the player is typing.
  const [guess, setGuess] = useState('')
  const hasGuess = guess !== ''
  const [result, setResult] = useState(null)
  const [error, setError] = useState('')
  const [rolling, setRolling] = useState(false)

  const { rollsLeft, cooldownUntil } = me.dice
  const countdown = useCountdown(cooldownUntil)
  const cooldownOver = countdown === '00:00'

  // When the countdown hits zero, ask the backend for fresh status.
  useEffect(() => {
    if (cooldownOver) refresh()
  }, [cooldownOver, refresh])

  const onCooldown = cooldownUntil && !cooldownOver

  const roll = async () => {
    setError('')
    setRolling(true)
    try {
      const r = await api.rollDice(range, Number(guess))
      await new Promise((res) => setTimeout(res, 700)) // short suspense
      setResult(r)
      await refresh()
    } catch (e) {
      setError(e.message)
    } finally {
      setRolling(false)
    }
  }

  const useReset = async () => {
    setError('')
    try {
      await api.useDiceReset()
      await refresh()
    } catch (e) {
      setError(e.message)
    }
  }

  const changeRange = (value) => {
    const n = Math.min(100, Math.max(5, Number(value) || 5))
    setRange(n)
    if (hasGuess && Number(guess) > n) setGuess(String(n))
  }

  // Empty is allowed (so Backspace works). Anything typed is kept between 1 and the range.
  const changeGuess = (value) => {
    if (value === '') return setGuess('')
    const n = Math.floor(Number(value))
    if (n >= 1) setGuess(String(Math.min(range, n)))
  }

  return (
    <section className="card narrow">
      <h2>🎲 Dice Roll</h2>
      <p className="muted">
        Pick a range, guess the number. Bigger range = harder to hit = bigger reward.
      </p>

      <label>
        <span>Range: 1 to <strong>{range}</strong></span>
        <input type="range" min="5" max="100" value={range} onChange={(e) => changeRange(e.target.value)} />
      </label>
      <label>
        <span>Your guess</span>
        <input type="number" min="1" max={range} value={guess} placeholder={`1 to ${range}`}
          onChange={(e) => changeGuess(e.target.value)} />
      </label>

      <p>
        Chance: 1 in {range} &nbsp;·&nbsp; Reward if you hit: <strong className="gold">{fmt(range * POINTS_PER_RANGE_NUMBER)} pts</strong>
      </p>

      <div className={`die ${rolling ? 'rolling' : ''}`}>{rolling ? '?' : result ? result.rolled : '🎲'}</div>

      {onCooldown ? (
        <div className="cooldown">
          <p>Out of rolls. Cooldown: <strong>{countdown}</strong></p>
          <button className="btn" onClick={useReset} disabled={me.inventory.DICE_RESET === 0}>
            Use Dice Reset ({me.inventory.DICE_RESET} owned)
          </button>
        </div>
      ) : (
        <button className="btn primary" onClick={roll} disabled={rolling || !hasGuess}>
          {rolling ? 'Rolling…' : hasGuess ? `Roll (${rollsLeft} left)` : 'Type your guess first'}
        </button>
      )}

      {error && <p className="error">{error}</p>}
      {result && !rolling && (
        <div className={`result ${result.won ? 'win' : 'lose'}`}>
          {result.won
            ? `🎉 It landed on ${result.rolled}! You won ${fmt(result.pointsWon)} points!`
            : `It landed on ${result.rolled}. You guessed ${result.guess}. No luck this time.`}
          <SourceNote source={result.randomSource} />
        </div>
      )}
    </section>
  )
}
