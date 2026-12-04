import { useState } from 'react'
import { loginUser, getApiErrorMessage } from '../services/api'

function Login({ onLogin, onShowRegister }) {
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')
  const [error, setError] = useState('')
  const [loading, setLoading] = useState(false)

  async function handleSubmit(event) {
    event.preventDefault()
    setError('')
    setLoading(true)

    try {
      const response = await loginUser(email.trim(), password)
      onLogin(response.data)
    } catch (err) {
      setError(
        getApiErrorMessage(err, 'Login failed. Check your credentials.')
      )
    } finally {
      setLoading(false)
    }
  }

  return (
    <div className="login-container">
      <h1>HireFlow<span>.</span></h1>
      <p>Welcome back. Sign in to continue.</p>

      <form onSubmit={handleSubmit}>
        <input
          type="email"
          placeholder="Email address"
          value={email}
          onChange={event => setEmail(event.target.value)}
          autoComplete="email"
          required
        />

        <input
          type="password"
          placeholder="Password"
          value={password}
          onChange={event => setPassword(event.target.value)}
          autoComplete="current-password"
          required
        />

        {error && <p className="error-message">{error}</p>}

        <button type="submit" disabled={loading}>
          {loading ? 'Signing in...' : 'Login'}
        </button>
      </form>

      <p>
        Don't have an account?{' '}
        <button type="button" onClick={onShowRegister}>
          Register
        </button>
      </p>
    </div>
  )
}

export default Login


/*useState stores the email, password, error and loading state.
handleSubmit() sends the credentials to Spring Boot.
onLogin(response.data) passes the returned JWT token and user details to the parent component. */

