
import { useState, useEffect } from 'react'
import './App.css'
import Login from './components/Login'
import Register from './components/Register'

import { getApplications, getAllApplications, createApplication, updateApplication, deleteApplication } from './services/api'

import {
  ResponsiveContainer,
  PieChart,
  Pie,
  Cell,
  Tooltip,
  Legend,
  BarChart,
  Bar,
  XAxis,
  YAxis,
  CartesianGrid
} from 'recharts'

const emptyForm = {
  company: '',
  position: '',
  location: '',
  salary: '',
  date: '',
  status: 'APPLIED',
  interviewDate: '',
  followUpDate: '',
  jobDescription: '',
  notes: ''
}

function App() {
  // Restore login session after refreshing
  const [authData, setAuthData] = useState(() => {
  try {
    const savedAuth = localStorage.getItem('authData')

    if (!savedAuth) return null

    const parsedAuth = JSON.parse(savedAuth)

    if (!parsedAuth?.token) {
      localStorage.removeItem('authData')
      return null
    }

    return parsedAuth
  } catch {
    localStorage.removeItem('authData')
    return null
  }
})

  const [authPage, setAuthPage] = useState('login')

  // Application records and form controls
  const [applications, setApplications] = useState([])
  const [showForm, setShowForm] = useState(false)
  const [editingId, setEditingId] = useState(null)
  const [formData, setFormData] = useState(emptyForm)

  const [loading, setLoading] = useState(false)
  const [saving, setSaving] = useState(false)
  const [error, setError] = useState('')

  // Search, filter and sorting controls
const [searchTerm, setSearchTerm] = useState('')
const [statusFilter, setStatusFilter] = useState('ALL')
const [sortOrder, setSortOrder] = useState('NEWEST')

// Pagination
const [pageApplications, setPageApplications] = useState([])
const [currentPage, setCurrentPage] = useState(0)
const [totalPages, setTotalPages] = useState(0)
const [totalElements, setTotalElements] = useState(0)
const [pageSize, setPageSize] = useState(5)
const [refreshKey, setRefreshKey] = useState(0)
{/*pageApplications: records displayed on the current page.
currentPage: current page number (starting at 0).
totalPages: total number of pages.
totalElements: total matching records.
pageSize: records per page. */}

  // Save login session
  function handleLogin(data) {
    localStorage.setItem('authData', JSON.stringify(data))
    setAuthData(data)
  }

  // Logout
  function handleLogout() {
    localStorage.removeItem('authData')
    setAuthData(null)
    setApplications([])
    setPageApplications([])
    setCurrentPage(0)
    setTotalPages(0)
    setTotalElements(0)
    setShowForm(false)
    setEditingId(null)
    setAuthPage('login')
  }

  // Fetch applications after login

// Fetch all applications for dashboard analytics
  useEffect(() => {
    if (!authData?.token) return

    let cancelled = false
    setLoading(true)
    setError('')

    getAllApplications(authData.token)
      .then(response => {
        if (!cancelled) {
          setApplications(response.data)
        }
      })
      .catch(err => {
        if (!cancelled) {
          console.error('Failed to fetch applications:', err)

          if (err.response?.status === 401) {
            localStorage.removeItem('authData')
            setAuthData(null)
            setAuthPage('login')
            setApplications([])
            setPageApplications([])
            return
          }

          setError('Could not load applications. Please try again.')
        }
      })
      .finally(() => {
        if (!cancelled) setLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [authData, refreshKey])

  // Fetch the current page for the applications table
  useEffect(() => {
    if (!authData?.token) return

    let cancelled = false
    const direction = sortOrder === 'NEWEST' ? 'desc' : 'asc'
    const status = statusFilter === 'ALL' ? '' : statusFilter

    getApplications(
      authData.token,
      currentPage,
      pageSize,
      'applicationDate',
      direction,
      searchTerm,
      status
    )
      .then(response => {
        if (!cancelled) {
          const content = response.data.content || []

          // If the last item on a page was deleted, move back one page.
          if (content.length === 0 && currentPage > 0) {
            setCurrentPage(previous => Math.max(0, previous - 1))
            return
          }

          setPageApplications(content)
          setTotalPages(response.data.totalPages || 0)
          setTotalElements(response.data.totalElements || 0)
        }
      })
      .catch(err => {
        if (!cancelled) {
          console.error('Failed to fetch paginated applications:', err)

          if (err.response?.status === 401) {
            localStorage.removeItem('authData')
            setAuthData(null)
            setAuthPage('login')
            setApplications([])
            setPageApplications([])
            return
          }

          setError('Could not load applications. Please try again.')
        }
      })

    return () => {
      cancelled = true
    }
  }, [
    authData,
    currentPage,
    pageSize,
    searchTerm,
    statusFilter,
    sortOrder,
    refreshKey
  ])

  // Update individual form fields
  function handleFormChange(event) {
    const { name, value } = event.target

    setFormData(previous => ({
      ...previous,
      [name]: value
    }))
  }

  // Open blank form
  function handleOpenForm() {
    setFormData({ ...emptyForm })
    setEditingId(null)
    setError('')
    setShowForm(true)
  }

  // Close and reset form
  function handleCloseForm() {
    setShowForm(false)
    setEditingId(null)
    setFormData({ ...emptyForm })
  }

  // Prepare application data for the backend
  function prepareApplicationData() {
    return {
      company: formData.company.trim(),
      position: formData.position.trim(),
      location: formData.location.trim(),
      salary: formData.salary === '' ? null : Number(formData.salary),
      applicationDate: formData.date || null,
      status: formData.status,
      interviewDate: formData.interviewDate || null,
      followUpDate: formData.followUpDate || null,
      jobDescription: formData.jobDescription.trim(),
      notes: formData.notes.trim()
    }
  }

  // Add or update an application
  async function handleAddApplication(event) {
    event.preventDefault()
    setSaving(true)
    setError('')

    try {
      const applicationData = prepareApplicationData()
      let response

      if (editingId !== null) {
        response = await updateApplication(
          editingId,
          applicationData,
          authData.token
        )

        setRefreshKey(previous => previous + 1)
      } else {
        response = await createApplication(
          applicationData,
          authData.token
        )

        setCurrentPage(0)
        setRefreshKey(previous => previous + 1)
      }

      handleCloseForm()

    } catch (err) {
      console.error('Failed to save application:', err)
      setError(
        err.response?.data?.message ||
        'Could not save the application. Please try again.'
      )
    } finally {
      setSaving(false)
    }
  }

  // Open form with existing application details
  function handleEditApplication(application) {
    setFormData({
      company: application.company || '',
      position: application.position || '',
      location: application.location || '',
      salary: application.salary ?? '',
      date: application.applicationDate || '',
      status: application.status || 'APPLIED',
      interviewDate: application.interviewDate || '',
      followUpDate: application.followUpDate || '',
      jobDescription: application.jobDescription || '',
      notes: application.notes || ''
    })

    setEditingId(application.id)
    setError('')
    setShowForm(true)
  }

  // Delete an application
  async function handleDeleteApplication(id) {
    const confirmed = window.confirm(
      'Are you sure you want to delete this application?'
    )

    if (!confirmed) return

    try {
      await deleteApplication(id, authData.token)

      setRefreshKey(previous => previous + 1)
    } catch (err) {
      console.error('Failed to delete application:', err)
      setError('Could not delete the application. Please try again.')
    }
  }

  // Format salary for display
  function formatSalary(salary) {
    if (salary === null || salary === undefined || salary === '') {
      return 'Not specified'
    }

    return `₹${Number(salary).toLocaleString('en-IN')}`
  }

  // Format dates for display
  function formatDate(date) {
    if (!date) return '—'

    return new Date(`${date}T12:00:00`).toLocaleDateString('en-IN', {
      day: 'numeric',
      month: 'short',
      year: 'numeric'
    })
  }

  // Search, filter and sorting are handled by the backend.
  const filteredApplications = pageApplications

  // Dashboard statistics
  const stats = [
    {
      title: 'Total Applications',
      value: applications.length,
      change: 'Tracked applications'
    },
    {
      title: 'Interviews',
      value: applications.filter(
        app => app.status === 'INTERVIEW'
      ).length,
      change: 'Interview stage'
    },
    {
      title: 'Offers',
      value: applications.filter(
        app => app.status === 'OFFER'
      ).length,
      change: 'Congratulations!'
    },
    {
      title: 'Rejections',
      value: applications.filter(
        app => app.status === 'REJECTED'
      ).length,
      change: 'Keep going'
    }
  ]

  // Calculate application analytics
const totalApplications = applications.length

const interviewCount = applications.filter(
  app => app.status === 'INTERVIEW'
).length

const offerCount = applications.filter(
  app => app.status === 'OFFER'
).length

const interviewRate = totalApplications
  ? ((interviewCount / totalApplications) * 100).toFixed(1)
  : 0

const offerRate = totalApplications
  ? ((offerCount / totalApplications) * 100).toFixed(1)
  : 0

// Application status breakdown
const statusData = [
  { name: 'Applied', value: applications.filter(a => a.status === 'APPLIED').length },
  { name: 'Assessment', value: applications.filter(a => a.status === 'ASSESSMENT').length },
  { name: 'Interview', value: applications.filter(a => a.status === 'INTERVIEW').length },
  { name: 'Offer', value: applications.filter(a => a.status === 'OFFER').length },
  { name: 'Rejected', value: applications.filter(a => a.status === 'REJECTED').length }
]

// Applications submitted in the last six months
const monthlyData = Array.from({ length: 6 }, (_, index) => {
  const date = new Date()
  date.setDate(1)
  date.setMonth(date.getMonth() - (5 - index))

  const month = date.getMonth()
  const year = date.getFullYear()

  return {
    month: date.toLocaleDateString('en-IN', { month: 'short' }),
    applications: applications.filter(app => {
      if (!app.applicationDate) return false

      const [appYear, appMonth] = app.applicationDate.split('-').map(Number)

      return appYear === year && appMonth === month + 1
    }).length
  }
})

  // Show login or registration
  if (!authData) {
    return authPage === 'register'
      ? <Register onBackToLogin={() => setAuthPage('login')} />
      : <Login
          onLogin={handleLogin}
          onShowRegister={() => setAuthPage('register')}
        />
  }

  return (
    <div className="app-layout">

      {/* Sidebar */}
      <aside className="sidebar">
        <h2 className="logo">
          HireFlow<span>.</span>
        </h2>

        <nav>
          <a className="active" href="#">Dashboard</a>
          <a href="#applications">Applications</a>
          <a href="#applications">Interviews</a>
          <a href="#applications">Companies</a>
        </nav>

        <div className="sidebar-bottom">
          <button className="logout-button" onClick={handleLogout}>
            Logout
          </button>
        </div>
      </aside>

      {/* Main Content */}
      <main className="main-content">

        {/* Header */}
        <header className="topbar">
          <div>
            <h1>Dashboard</h1>
            <p>Track your job search progress.</p>
          </div>

          <button
            className="add-button"
            onClick={handleOpenForm}
          >
            + Add Application
          </button>
        </header>

        {/* Application Form */}
        {showForm && (
          <form
            className="application-form"
            onSubmit={handleAddApplication}
          >
            <div className="form-heading">
              <div>
                <h2>
                  {editingId !== null
                    ? 'Edit Application'
                    : 'New Application'}
                </h2>
                <p>Enter the details of your job application.</p>
              </div>

              <button
                type="button"
                className="close-form-button"
                onClick={handleCloseForm}
              >
                ✕
              </button>
            </div>

            <div className="form-grid">

              <label>
                Company Name *
                <input
                  type="text"
                  name="company"
                  placeholder="e.g. Google"
                  value={formData.company}
                  onChange={handleFormChange}
                  required
                />
              </label>

              <label>
                Job Position *
                <input
                  type="text"
                  name="position"
                  placeholder="e.g. Java Developer"
                  value={formData.position}
                  onChange={handleFormChange}
                  required
                />
              </label>

              <label>
                Location
                <input
                  type="text"
                  name="location"
                  placeholder="e.g. Bengaluru"
                  value={formData.location}
                  onChange={handleFormChange}
                />
              </label>

              <label>
                Annual Salary (₹)
                <input
                  type="number"
                  name="salary"
                  placeholder="e.g. 1200000"
                  min="0"
                  value={formData.salary}
                  onChange={handleFormChange}
                />
              </label>

              <label>
                Application Date *
                <input
                  type="date"
                  name="date"
                  value={formData.date}
                  onChange={handleFormChange}
                  required
                />
              </label>

              <label>
                Application Status
                <select
                  name="status"
                  value={formData.status}
                  onChange={handleFormChange}
                >
                  <option value="APPLIED">Applied</option>
                  <option value="ASSESSMENT">Assessment</option>
                  <option value="INTERVIEW">Interview</option>
                  <option value="OFFER">Offer</option>
                  <option value="REJECTED">Rejected</option>
                </select>
              </label>

              <label>
                Interview Date
                <input
                  type="date"
                  name="interviewDate"
                  value={formData.interviewDate}
                  onChange={handleFormChange}
                />
              </label>

              <label>
                Follow-up Date
                <input
                  type="date"
                  name="followUpDate"
                  value={formData.followUpDate}
                  onChange={handleFormChange}
                />
              </label>

              <label className="full-width">
                Job Description
                <textarea
                  name="jobDescription"
                  placeholder="Describe the role and its requirements..."
                  value={formData.jobDescription}
                  onChange={handleFormChange}
                  rows="4"
                />
              </label>

              <label className="full-width">
                Personal Notes
                <textarea
                  name="notes"
                  placeholder="Recruiter details, application source, follow-up notes..."
                  value={formData.notes}
                  onChange={handleFormChange}
                  rows="3"
                />
              </label>

            </div>

            {error && (
              <p className="error-message">{error}</p>
            )}

            <div className="form-actions">
              <button
                type="button"
                className="view-all-button"
                onClick={handleCloseForm}
              >
                Cancel
              </button>

              <button
                type="submit"
                className="add-button"
                disabled={saving}
              >
                {saving
                  ? 'Saving...'
                  : editingId !== null
                    ? 'Update Application'
                    : 'Save Application'}
              </button>
            </div>
          </form>
        )}

        {/* Dashboard Overview */}
        <section className="dashboard-content">
          <h2>Overview</h2>
          <p>Here's how your job search is going.</p>

          {/* Statistics */}
          <div className="stats-grid">
            {stats.map(stat => (
              <div className="stat-card" key={stat.title}>
                <p>{stat.title}</p>
                <h3>{stat.value}</h3>
                <span>{stat.change}</span>
              </div>
            ))}
          </div>


          {/* Analytics */}
          <section className="analytics-section">

            <h2>Performance Analytics</h2>
            <p>Understand how your job search is progressing.</p>

            <div className="analytics-cards">

              <div className="analytics-card">
                <span>Interview Rate</span>
                <h3>{interviewRate}%</h3>
                <p>Applications reaching interview stage</p>
              </div>

              <div className="analytics-card">
                <span>Offer Rate</span>
                <h3>{offerRate}%</h3>
                <p>Applications resulting in offers</p>
              </div>

            </div>

            <div className="charts-grid">

              <div className="chart-card">
                <h3>Application Status</h3>
                <ResponsiveContainer width="100%" height={280}>
                <PieChart>
                  <Pie
                    data={statusData}
                    dataKey="value"
                    nameKey="name"
                    cx="50%"
                    cy="50%"
                    outerRadius={85}
                    label
                  >
                    {statusData.map((entry, index) => (
                      <Cell
                        key={entry.name}
                        fill={['#818cf8', '#fcd34d', '#c4b5fd', '#86efac', '#fda4af'][index % 5]}
                      />
                    ))}
                  </Pie>
                  <Tooltip />
                  <Legend />
                </PieChart>
              </ResponsiveContainer>
                            </div>

              <div className="chart-card">
                <h3>Monthly Applications</h3>
                <ResponsiveContainer width="100%" height={280}>
                <BarChart data={monthlyData}>
                  <CartesianGrid strokeDasharray="3 3" stroke="#303544" />
                  <XAxis dataKey="month" stroke="#9298a5" />
                  <YAxis allowDecimals={false} stroke="#9298a5" />
                  <Tooltip />
                  <Bar
                    dataKey="applications"
                    name="Applications"
                    fill="#818cf8"
                    radius={[6, 6, 0, 0]}
                  />
                </BarChart>
              </ResponsiveContainer>
              </div>

            </div>

          </section>

          {/* Applications */}
          <div className="applications-section" id="applications">

            <div className="section-header">
              <div>
                <h2>Recent Applications</h2>
                <p>Your latest job applications.</p>
              </div>

              <span className="application-count">
                {totalElements} total
              </span>
            </div>

            {/* Search, filter and sort controls */}
          <div className="application-controls">

            <input
              type="text"
              placeholder="Search company, position or location..."
              value={searchTerm}
              onChange={e => {
                setSearchTerm(e.target.value)
                setCurrentPage(0)
              }}
            />

            <select
              value={statusFilter}
              onChange={e => {
                setStatusFilter(e.target.value)
                setCurrentPage(0)
              }}
            >
              <option value="ALL">All Statuses</option>
              <option value="APPLIED">Applied</option>
              <option value="ASSESSMENT">Assessment</option>
              <option value="INTERVIEW">Interview</option>
              <option value="OFFER">Offer</option>
              <option value="REJECTED">Rejected</option>
            </select>

            <select
              value={sortOrder}
              onChange={e => {
                setSortOrder(e.target.value)
                setCurrentPage(0)
              }}
            >
              <option value="NEWEST">Newest First</option>
              <option value="OLDEST">Oldest First</option>
            </select>

            <select
              value={pageSize}
              onChange={e => {
                setPageSize(Number(e.target.value))
                setCurrentPage(0)
              }}
              aria-label="Applications per page"
            >
              <option value={5}>5 per page</option>
              <option value={10}>10 per page</option>
              <option value={20}>20 per page</option>
            </select>

          </div>

            

            {error && !showForm && (
              <p className="error-message">{error}</p>
            )}

            <div className="applications-table">

              <div className="table-header">
                <span>Company</span>
                <span>Position</span>
                <span>Location</span>
                <span>Applied Date</span>
                <span>Status</span>
                <span>Actions</span>
              </div>

              {loading ? (
                  <p className="empty-message">
                    Loading applications...
                  </p>
                ) : filteredApplications.length === 0 ? (
                  <p className="empty-message">
                    No matching applications found.
                  </p>
                ) : (
                  filteredApplications.map(application => (
                  <div
                    className="table-row"
                    key={application.id}
                  >
                    <div className="company-cell">
                      <strong>{application.company}</strong>
                      <small>{formatSalary(application.salary)}</small>
                    </div>

                    <div className="position-cell">
                      <span>{application.position}</span>
                      {application.interviewDate && (
                        <small>
                          Interview: {formatDate(application.interviewDate)}
                        </small>
                      )}
                    </div>

                    <span>{application.location || '—'}</span>

                    <span>
                      {formatDate(application.applicationDate)}
                    </span>

                    <span
                      className={`status ${application.status.toLowerCase()}`}
                    >
                      {application.status}
                    </span>

                    <div className="action-buttons">
                      <button
                        className="edit-button"
                        onClick={() => handleEditApplication(application)}
                      >
                        Edit
                      </button>

                      <button
                        className="delete-button"
                        onClick={() => handleDeleteApplication(application.id)}
                      >
                        Delete
                      </button>
                    </div>

                    {(application.followUpDate ||
                      application.jobDescription ||
                      application.notes) && (
                      <details className="application-details">
                        <summary>More details</summary>

                        {application.followUpDate && (
                          <p>
                            <strong>Follow-up:</strong>{' '}
                            {formatDate(application.followUpDate)}
                          </p>
                        )}

                        {application.jobDescription && (
                          <p>
                            <strong>Job description:</strong>{' '}
                            {application.jobDescription}
                          </p>
                        )}

                        {application.notes && (
                          <p>
                            <strong>Notes:</strong> {application.notes}
                          </p>
                        )}
                      </details>
                    )}

                  </div>
                ))
              )}

            </div>

            <div className="pagination-controls">
              <button
                type="button"
                className="view-all-button"
                onClick={() => setCurrentPage(previous => Math.max(0, previous - 1))}
                disabled={currentPage === 0 || loading}
              >
                Previous
              </button>

              <span>
                Page {totalPages === 0 ? 0 : currentPage + 1} of {totalPages}
                {' · '}
                {totalElements} applications
              </span>

              <button
                type="button"
                className="view-all-button"
                onClick={() => setCurrentPage(previous => previous + 1)}
                disabled={totalPages === 0 || currentPage >= totalPages - 1 || loading}
              >
                Next
              </button>
            </div>
          </div>
        </section>

      </main>
    </div>
  )
}

export default App






