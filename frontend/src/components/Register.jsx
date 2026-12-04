import { useState } from 'react'
import { registerUser, getApiErrorMessage } from '../services/api'

function Register({ onBackToLogin }) {
  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [success, setSuccess] = useState(false)
  const [loading, setLoading] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')

    if (password.length < 8) {
      setError('Password must be at least 8 characters long.')
      return
    }

    setLoading(true)

    try {
      await registerUser(name.trim(), email.trim(), password)
      setSuccess(true)
    } catch (err) {
      setError(
        getApiErrorMessage(err, 'Registration failed. Please try again.')
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-container">
      <h1>HireFlow<span>.</span></h1>
      <p>Create your account to start tracking applications.</p>

      {success ? (
        <>
          <p>Account created successfully! You can now log in.</p>
          <button type="button" onClick={onBackToLogin}>
            Go to Login
          </button>
        </>
      ) : (
        <form onSubmit={handleSubmit}>
          <input
            type="text"
            placeholder="Full Name"
            value={name}
            onChange={event => setName(event.target.value)}
            autoComplete="name"
            maxLength={100}
            required
          />

          <input
            type="email"
            placeholder="Email Address"
            value={email}
            onChange={event => setEmail(event.target.value)}
            autoComplete="email"
            required
          />

          <input
            type="password"
            placeholder="Password (minimum 8 characters)"
            value={password}
            onChange={event => setPassword(event.target.value)}
            autoComplete="new-password"
            minLength={8}
            required
          />

          {error && <p className="error-message">{error}</p>}

          <button type="submit" disabled={loading}>
            {loading ? 'Creating Account...' : 'Register'}
          </button>

          <p>
            Already have an account?{' '}
            <button type="button" onClick={onBackToLogin}>
              Login
            </button>
          </p>
        </form>
      )}
    </div>
  )
}

export default Register
