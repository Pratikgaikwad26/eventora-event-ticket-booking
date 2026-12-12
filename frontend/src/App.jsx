
import { useEffect, useState } from 'react'
import './App.css'

import {
  registerUser,
  loginUser,
  getCurrentUser,
  getUpcomingEvents,
  searchEvents,
  createEvent,
  updateEvent,
  deleteEvent,
  addSeats,
  bookTickets,
  getMyBookings,
  cancelBooking
} from './services/api'

function App() {
  const [authMode, setAuthMode] = useState('login')
  const [showAuth, setShowAuth] = useState(false)
  const [showEventForm, setShowEventForm] = useState(false)
  const [showBookings, setShowBookings] = useState(false)
  const [selectedEvent, setSelectedEvent] = useState(null)
  const [editingEventId, setEditingEventId] = useState(null)

  const [name, setName] = useState('')
  const [email, setEmail] = useState('')
  const [password, setPassword] = useState('')

  const [user, setUser] = useState(null)
  const [events, setEvents] = useState([])
  const [bookings, setBookings] = useState([])
  const [ticketQuantity, setTicketQuantity] = useState(1)

  const [searchFilters, setSearchFilters] = useState({
    name: '',
    venue: '',
    category: '',
    startDate: '',
    endDate: '',
    minPrice: '',
    maxPrice: ''
  })

  const [loading, setLoading] = useState(false)
  const [message, setMessage] = useState('')
  const [messageType, setMessageType] = useState('error')

  const [eventForm, setEventForm] = useState({
    eventCode: '',
    name: '',
    description: '',
    venue: '',
    category: 'CONCERT',
    eventDateTime: '',
    ticketPrice: '',
    availableSeats: ''
  })

  const token = localStorage.getItem('eventora_token')

  const emptyEventForm = {
    eventCode: '',
    name: '',
    description: '',
    venue: '',
    category: 'CONCERT',
    eventDateTime: '',
    ticketPrice: '',
    availableSeats: ''
  }

  // Restore logged-in session
  useEffect(() => {
    async function restoreSession() {
      const savedToken = localStorage.getItem('eventora_token')

      if (!savedToken) return

      try {
        const currentUser = await getCurrentUser(savedToken)
        setUser(currentUser)

        const eventData = await getUpcomingEvents(savedToken)
        setEvents(eventData)
      } catch {
        localStorage.removeItem('eventora_token')
        localStorage.removeItem('eventora_user')
        setUser(null)
      }
    }

    restoreSession()
  }, [])

  // Display success and error messages
  const showMessage = (text, type = 'error') => {
    setMessage(text)
    setMessageType(type)
  }

  // Register user
  const handleRegister = async (e) => {
    e.preventDefault()
    setLoading(true)
    setMessage('')

    try {
      await registerUser({ name, email, password })

      setAuthMode('login')
      setPassword('')
      showMessage('Registration successful! Please log in.', 'success')
    } catch (error) {
      showMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  // Login user
  const handleLogin = async (e) => {
    e.preventDefault()
    setLoading(true)
    setMessage('')

    try {
      const response = await loginUser({ email, password })

      localStorage.setItem('eventora_token', response.token)
      localStorage.setItem('eventora_user', JSON.stringify(response.user))

      setUser(response.user)

      const eventData = await getUpcomingEvents(response.token)
      setEvents(eventData)

      setShowAuth(false)
      setPassword('')
      showMessage('Login successful!', 'success')
    } catch (error) {
      showMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  // Logout user
  const handleLogout = () => {
    localStorage.removeItem('eventora_token')
    localStorage.removeItem('eventora_user')

    setUser(null)
    setEvents([])
    setBookings([])
    setShowAuth(false)
    setShowEventForm(false)
    setShowBookings(false)
    setSelectedEvent(null)
    setEditingEventId(null)

    showMessage('You have logged out successfully.', 'success')
  }

  // Handle search filter input
  const handleSearchInput = (e) => {
    const { name, value } = e.target

    setSearchFilters((previous) => ({
      ...previous,
      [name]: value
    }))
  }

  // Search events
  const handleSearchEvents = async (e) => {
    e.preventDefault()

    if (!token) {
      openAuth('login')
      return
    }

    if (
      searchFilters.startDate &&
      searchFilters.endDate &&
      searchFilters.startDate > searchFilters.endDate
    ) {
      showMessage('Start date cannot be after end date.')
      return
    }

    if (
      searchFilters.minPrice !== '' &&
      searchFilters.maxPrice !== '' &&
      Number(searchFilters.minPrice) > Number(searchFilters.maxPrice)
    ) {
      showMessage('Minimum price cannot exceed maximum price.')
      return
    }

    setLoading(true)
    setMessage('')

    try {
      const results = await searchEvents(searchFilters, token)
      setEvents(results)
    } catch (error) {
      showMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  // Reset search filters
  const handleResetSearch = async () => {
    setSearchFilters({
      name: '',
      venue: '',
      category: '',
      startDate: '',
      endDate: '',
      minPrice: '',
      maxPrice: ''
    })

    if (!token) return

    setLoading(true)
    setMessage('')

    try {
      const eventData = await getUpcomingEvents(token)
      setEvents(eventData)
    } catch (error) {
      showMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  // Handle event form input
  const handleEventInput = (e) => {
    const { name, value } = e.target

    setEventForm((previous) => ({
      ...previous,
      [name]: value
    }))
  }

  // Convert event date to local datetime-local format
  const toLocalDateTime = (dateValue) => {
    const date = new Date(dateValue)

    const year = date.getFullYear()
    const month = String(date.getMonth() + 1).padStart(2, '0')
    const day = String(date.getDate()).padStart(2, '0')
    const hours = String(date.getHours()).padStart(2, '0')
    const minutes = String(date.getMinutes()).padStart(2, '0')

    return `${year}-${month}-${day}T${hours}:${minutes}`
  }

  // Reset event form
  const resetEventForm = () => {
    setEventForm({ ...emptyEventForm })
    setEditingEventId(null)
    setMessage('')
  }

  // Open form for creating an event
  const handleOpenCreateForm = () => {
    resetEventForm()
    setShowEventForm(true)
  }

  // Open form for editing an event
  const handleEditEvent = (event) => {
    setEditingEventId(event.id)

    setEventForm({
      eventCode: event.eventCode || '',
      name: event.name || '',
      description: event.description || '',
      venue: event.venue || '',
      category: event.category || 'CONCERT',
      eventDateTime: toLocalDateTime(event.eventDateTime),
      ticketPrice: event.ticketPrice ?? '',
      availableSeats: event.availableSeats ?? ''
    })

    setMessage('')
    setShowEventForm(true)
  }

  // Create or update event
  const handleCreateEvent = async (e) => {
    e.preventDefault()

    if (!token) {
      showMessage('Please log in again.')
      return
    }

    if (new Date(eventForm.eventDateTime) <= new Date()) {
      showMessage('Please select a future event date and time.')
      return
    }

    setLoading(true)
    setMessage('')

    try {
      const eventData = {
        ...eventForm,
        ticketPrice: Number(eventForm.ticketPrice),
        availableSeats: Number(eventForm.availableSeats)
      }

      if (editingEventId !== null) {
        await updateEvent(editingEventId, eventData, token)
      } else {
        await createEvent(eventData, token)
      }

      const updatedEvents = await getUpcomingEvents(token)
      setEvents(updatedEvents)

      setShowEventForm(false)
      resetEventForm()

      showMessage(
        editingEventId !== null
          ? 'Event updated successfully!'
          : 'Event created successfully!',
        'success'
      )
    } catch (error) {
      showMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  // Delete event
  const handleDeleteEvent = async (eventId, eventName) => {
    if (!token) {
      showMessage('Please log in again.')
      return
    }

    const confirmed = window.confirm(
      `Are you sure you want to delete "${eventName}"?`
    )

    if (!confirmed) return

    setLoading(true)
    setMessage('')

    try {
      await deleteEvent(eventId, token)

      const updatedEvents = await getUpcomingEvents(token)
      setEvents(updatedEvents)

      showMessage('Event deleted successfully!', 'success')
    } catch (error) {
      showMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  // Add seats to an event
  const handleAddSeats = async (eventId, eventName) => {
    if (!token) {
      showMessage('Please log in again.')
      return
    }

    const seatsInput = window.prompt(
      `How many seats would you like to add to "${eventName}"?`
    )

    if (seatsInput === null) return

    const seats = Number(seatsInput)

    if (!Number.isInteger(seats) || seats < 1) {
      showMessage('Please enter a valid positive whole number.')
      return
    }

    setLoading(true)
    setMessage('')

    try {
      await addSeats(eventId, seats, token)

      const updatedEvents = await getUpcomingEvents(token)
      setEvents(updatedEvents)

      showMessage(`${seats} seats added successfully!`, 'success')
    } catch (error) {
      showMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  // Load current user's bookings
  const handleOpenBookings = async () => {
    if (!token) {
      openAuth('login')
      return
    }

    setLoading(true)
    setMessage('')

    try {
      const bookingData = await getMyBookings(token)
      setBookings(bookingData)
      setShowBookings(true)
    } catch (error) {
      showMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  // Book tickets
  const handleBooking = async () => {
    if (!token) {
      setSelectedEvent(null)
      openAuth('login')
      return
    }

    if (!selectedEvent || ticketQuantity < 1) return

    setLoading(true)
    setMessage('')

    try {
      await bookTickets(selectedEvent.id, ticketQuantity, token)

      const updatedEvents = await getUpcomingEvents(token)
      setEvents(updatedEvents)

      setSelectedEvent(null)
      setTicketQuantity(1)

      showMessage('Tickets booked successfully!', 'success')
    } catch (error) {
      showMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  // Cancel a booking
  const handleCancelBooking = async (bookingId) => {
    if (!token) return

    const confirmed = window.confirm(
      'Are you sure you want to cancel this booking?'
    )

    if (!confirmed) return

    setLoading(true)
    setMessage('')

    try {
      await cancelBooking(bookingId, token)

      const updatedBookings = await getMyBookings(token)
      setBookings(updatedBookings)

      const updatedEvents = await getUpcomingEvents(token)
      setEvents(updatedEvents)

      showMessage('Booking cancelled successfully!', 'success')
    } catch (error) {
      showMessage(error.message)
    } finally {
      setLoading(false)
    }
  }

  // Format event date
  const formatDate = (date) => {
    if (!date) return 'Date to be announced'

    return new Date(date).toLocaleDateString('en-IN', {
      day: 'numeric',
      month: 'short',
      year: 'numeric'
    })
  }

  // Format event time
  const formatTime = (date) => {
    if (!date) return ''

    return new Date(date).toLocaleTimeString('en-IN', {
      hour: '2-digit',
      minute: '2-digit'
    })
  }

  // Format currency
  const formatPrice = (price) => {
    return Number(price || 0).toLocaleString('en-IN', {
      maximumFractionDigits: 2
    })
  }

  // Get category-specific event image
  const getEventImage = (category) => {
    const images = {
      CONCERT:
        'https://images.unsplash.com/photo-1459749411175-04bf5292ceea?w=900',
      CONFERENCE:
        'https://images.unsplash.com/photo-1540575467063-178a50c2df87?w=900',
      SPORTS:
        'https://images.unsplash.com/photo-1461896836934-ffe607ba8211?w=900',
      THEATRE:
        'https://images.unsplash.com/photo-1503095396549-807759245b35?w=900'
    }

    return images[category] ||
      'https://images.unsplash.com/photo-1492684223066-81342ee5ff30?w=900'
  }

  // Open login or registration popup
  const openAuth = (mode) => {
    setAuthMode(mode)
    setMessage('')
    setPassword('')
    setShowAuth(true)
  }

  return (
    <div className="app">

      {/* NAVIGATION */}

      <nav className="navbar">
        <a className="logo" href="#home">
          eventora<span>.</span>
        </a>

        <div className="nav-links">
          <a href="#home">Home</a>
          <a href="#events">Explore Events</a>
          <a href="#about">About</a>
        </div>

        <div className="nav-actions">
          {user ? (
            <>
              <span className="welcome-user">
                Hi, {user.name} ({user.role})
              </span>

              <button
                className="login-btn"
                onClick={handleOpenBookings}
                disabled={loading}
              >
                My Bookings
              </button>

              <button className="signup-btn" onClick={handleLogout}>
                Logout
              </button>
            </>
          ) : (
            <>
              <button
                className="login-btn"
                onClick={() => openAuth('login')}
              >
                Login
              </button>

              <button
                className="signup-btn"
                onClick={() => openAuth('register')}
              >
                Sign Up
              </button>
            </>
          )}
        </div>
      </nav>

      <main>

        {/* HERO SECTION */}

        <section className="hero" id="home">
          <div className="hero-content">
            <span className="eyebrow">
              DISCOVER EXPERIENCES
            </span>

            <h1>
              Make every moment
              <br />
              an <span>experience.</span>
            </h1>

            <p>
              Discover exciting events, connect with people,
              and create memories that last forever.
            </p>

            <a href="#events" className="explore-btn">
              Explore Events →
            </a>
          </div>
        </section>

        {/* UPCOMING EVENTS */}

        <section className="events-section" id="events">
          <div className="section-heading">
            <div>
              <span className="eyebrow">
                WHAT'S HAPPENING
              </span>

              <h2>Upcoming Events</h2>

              <p>
                Explore events available on Eventora.
              </p>
            </div>

            <div>
              {user?.role === 'ADMIN' && (
                <button
                  className="signup-btn"
                  onClick={handleOpenCreateForm}
                >
                  + Add Event
                </button>
              )}

              <a href="#events" className="view-all">
                View all events →
              </a>
            </div>
          </div>

          {/* EVENT SEARCH AND FILTERS */}

          <form className="event-search-form" onSubmit={handleSearchEvents}>
            <div className="search-fields">

              <input
                type="text"
                name="name"
                placeholder="Search event name"
                value={searchFilters.name}
                onChange={handleSearchInput}
              />

              <input
                type="text"
                name="venue"
                placeholder="Search venue"
                value={searchFilters.venue}
                onChange={handleSearchInput}
              />

              <select
                name="category"
                value={searchFilters.category}
                onChange={handleSearchInput}
              >
                <option value="">All Categories</option>
                <option value="CONCERT">Concert</option>
                <option value="CONFERENCE">Conference</option>
                <option value="SPORTS">Sports</option>
                <option value="THEATRE">Theatre</option>
              </select>

              <label>
                Start Date
                <input
                  type="date"
                  name="startDate"
                  value={searchFilters.startDate}
                  onChange={handleSearchInput}
                />
              </label>

              <label>
                End Date
                <input
                  type="date"
                  name="endDate"
                  value={searchFilters.endDate}
                  onChange={handleSearchInput}
                />
              </label>

              <input
                type="number"
                name="minPrice"
                placeholder="Minimum price"
                min="0"
                value={searchFilters.minPrice}
                onChange={handleSearchInput}
              />

              <input
                type="number"
                name="maxPrice"
                placeholder="Maximum price"
                min="0"
                value={searchFilters.maxPrice}
                onChange={handleSearchInput}
              />

            </div>

            <div className="search-actions">
              <button
                type="submit"
                className="signup-btn"
                disabled={loading}
              >
                {loading ? 'Searching...' : 'Search Events'}
              </button>

              <button
                type="button"
                className="login-btn"
                onClick={handleResetSearch}
                disabled={loading}
              >
                Reset Filters
              </button>
            </div>
          </form>

          <div className="event-grid">
            {events.length > 0 ? (
              events.map((event) => (
                <article className="event-card" key={event.id}>
                  <div className="event-image">
                    <img
                      src={getEventImage(event.category)}
                      alt={event.name}
                      loading="lazy"
                    />

                    <span className="category">
                      {event.category}
                    </span>
                  </div>

                  <div className="event-info">
                    <span className="event-date">
                      {formatDate(event.eventDateTime)}
                    </span>

                    <h3>{event.name}</h3>

                    <p className="location">
                      📍 {event.venue}
                    </p>

                    <div className="event-bottom">
                      <div>
                        <small>Ticket price</small>
                        <strong>
                          ₹{formatPrice(event.ticketPrice)}
                        </strong>
                      </div>

                      <button
                        className="book-btn"
                        onClick={() => {
                          setTicketQuantity(1)
                          setMessage('')
                          setSelectedEvent(event)
                        }}
                      >
                        View Details →
                      </button>
                    </div>

                    {/* ADMIN EVENT MANAGEMENT */}

                    {user?.role === 'ADMIN' && (
                      <div className="admin-event-actions">
                        <button
                          type="button"
                          onClick={() => handleEditEvent(event)}
                          disabled={loading}
                        >
                          Edit
                        </button>

                        <button
                          type="button"
                          onClick={() => handleAddSeats(event.id, event.name)}
                          disabled={loading}
                        >
                          Add Seats
                        </button>

                        <button
                          type="button"
                          onClick={() => handleDeleteEvent(event.id, event.name)}
                          disabled={loading}
                        >
                          Delete
                        </button>
                      </div>
                    )}
                  </div>
                </article>
              ))
            ) : (
              <p className="empty-events">
                No upcoming events available.
              </p>
            )}
          </div>
        </section>

        {/* CALL TO ACTION */}

        <section className="cta" id="about">
          <h2>Ready for your next experience?</h2>

          <p>
            Find events. Book tickets. Make memories.
          </p>

          <a href="#events">
            Discover Events →
          </a>
        </section>

      </main>

      {/* EVENT CREATION / EDIT FORM */}

      {showEventForm && (
        <div className="auth-overlay">
          <div className="auth-card event-form-card">

            <button
              className="close-auth"
              onClick={() => {
                setShowEventForm(false)
                resetEventForm()
              }}
              aria-label="Close"
            >
              ×
            </button>

            <span className="eyebrow">
              EVENT MANAGEMENT
            </span>

            <h2>
              {editingEventId !== null
                ? 'Edit Event'
                : 'Create New Event'}
            </h2>

            <p className="auth-subtitle">
              Enter the event details below.
            </p>

            <form onSubmit={handleCreateEvent}>

              <label>
                Event Code
                <input
                  name="eventCode"
                  value={eventForm.eventCode}
                  onChange={handleEventInput}
                  placeholder="Example: EVT001"
                  required
                />
              </label>

              <label>
                Event Name
                <input
                  name="name"
                  value={eventForm.name}
                  onChange={handleEventInput}
                  placeholder="Enter event name"
                  required
                />
              </label>

              <label>
                Description
                <textarea
                  name="description"
                  value={eventForm.description}
                  onChange={handleEventInput}
                  placeholder="Describe your event"
                  required
                />
              </label>

              <label>
                Venue
                <input
                  name="venue"
                  value={eventForm.venue}
                  onChange={handleEventInput}
                  placeholder="Enter event location"
                  required
                />
              </label>

              <label>
                Category
                <select
                  name="category"
                  value={eventForm.category}
                  onChange={handleEventInput}
                  required
                >
                  <option value="CONCERT">Concert</option>
                  <option value="CONFERENCE">Conference</option>
                  <option value="SPORTS">Sports</option>
                  <option value="THEATRE">Theatre</option>
                </select>
              </label>

              <label>
                Event Date and Time
                <input
                  type="datetime-local"
                  name="eventDateTime"
                  value={eventForm.eventDateTime}
                  onChange={handleEventInput}
                  required
                />
              </label>

              <label>
                Ticket Price (₹)
                <input
                  type="number"
                  name="ticketPrice"
                  value={eventForm.ticketPrice}
                  onChange={handleEventInput}
                  min="0"
                  step="0.01"
                  placeholder="Enter ticket price"
                  required
                />
              </label>

              <label>
                Available Seats
                <input
                  type="number"
                  name="availableSeats"
                  value={eventForm.availableSeats}
                  onChange={handleEventInput}
                  min="0"
                  step="1"
                  placeholder="Enter available seats"
                  required
                />
              </label>

              {message && (
                <p className={`auth-message ${messageType}`}>
                  {message}
                </p>
              )}

              <button
                className="auth-submit"
                type="submit"
                disabled={loading}
              >
                {loading
                  ? 'Please wait...'
                  : editingEventId !== null
                    ? 'Update Event'
                    : 'Create Event'}
              </button>

            </form>
          </div>
        </div>
      )}

      {/* EVENT DETAILS AND TICKET BOOKING */}

      {selectedEvent && (
        <div
          className="auth-overlay details-overlay"
          onClick={() => setSelectedEvent(null)}
        >
          <div
            className="event-details-card"
            onClick={(e) => e.stopPropagation()}
          >

            <button
              className="close-auth"
              onClick={() => setSelectedEvent(null)}
              aria-label="Close"
            >
              ×
            </button>

            <div className="details-image">
              <img
                src={getEventImage(selectedEvent.category)}
                alt={selectedEvent.name}
              />

              <span className="category">
                {selectedEvent.category}
              </span>
            </div>

            <div className="details-content">

              <span className="event-date">
                {formatDate(selectedEvent.eventDateTime)}
              </span>

              <h2>{selectedEvent.name}</h2>

              <p className="details-description">
                {selectedEvent.description}
              </p>

              <div className="details-information">

                <div>
                  <span>LOCATION</span>
                  <strong>📍 {selectedEvent.venue}</strong>
                </div>

                <div>
                  <span>DATE AND TIME</span>
                  <strong>
                    {formatTime(selectedEvent.eventDateTime)}
                  </strong>
                </div>

                <div>
                  <span>AVAILABLE SEATS</span>
                  <strong>{selectedEvent.availableSeats}</strong>
                </div>

                <div>
                  <span>TICKET PRICE</span>
                  <strong>
                    ₹{formatPrice(selectedEvent.ticketPrice)}
                  </strong>
                </div>

              </div>

              {selectedEvent.availableSeats > 0 ? (
                <>
                  <label className="ticket-quantity">
                    Number of Tickets

                    <input
                      type="number"
                      min="1"
                      max={selectedEvent.availableSeats}
                      value={ticketQuantity}
                      onChange={(e) => {
                        const value = Number(e.target.value)

                        if (
                          value >= 1 &&
                          value <= selectedEvent.availableSeats
                        ) {
                          setTicketQuantity(value)
                        } else if (e.target.value === '') {
                          setTicketQuantity('')
                        }
                      }}
                    />
                  </label>

                  <div className="booking-total">
                    <span>Total Amount</span>
                    <strong>
                      ₹{formatPrice(
                        Number(selectedEvent.ticketPrice) *
                        Number(ticketQuantity || 0)
                      )}
                    </strong>
                  </div>

                  <button
                    className="auth-submit"
                    onClick={handleBooking}
                    disabled={
                      loading ||
                      !ticketQuantity ||
                      ticketQuantity < 1 ||
                      ticketQuantity > selectedEvent.availableSeats
                    }
                  >
                    {loading ? 'Processing...' : 'Confirm Booking'}
                  </button>
                </>
              ) : (
                <p className="empty-events">
                  Sorry, all tickets for this event are sold out.
                </p>
              )}

              {message && (
                <p className={`auth-message ${messageType}`}>
                  {message}
                </p>
              )}

              {!user && (
                <p className="auth-subtitle">
                  Please log in to book your tickets.
                </p>
              )}

            </div>
          </div>
        </div>
      )}

      {/* MY BOOKINGS */}

      {showBookings && (
        <div
          className="auth-overlay"
          onClick={() => setShowBookings(false)}
        >
          <div
            className="auth-card bookings-card"
            onClick={(e) => e.stopPropagation()}
          >

            <button
              className="close-auth"
              onClick={() => setShowBookings(false)}
              aria-label="Close"
            >
              ×
            </button>

            <span className="eyebrow">
              YOUR EVENTORA ACCOUNT
            </span>

            <h2>My Bookings</h2>

            <p className="auth-subtitle">
              View and manage your event tickets.
            </p>

            {bookings.length > 0 ? (
              <div className="bookings-list">
                {bookings.map((booking) => (
                  <div
                    className="booking-item"
                    key={booking.bookingId}
                  >
                    <h3>{booking.eventName}</h3>

                    <p>📍 {booking.venue}</p>

                    <p>
                      Event date: {formatDate(booking.eventDate)}
                    </p>

                    <p>
                      Tickets: {booking.numberOfTickets}
                    </p>

                    <p>
                      Ticket price: ₹{formatPrice(booking.unitTicketPrice)}
                    </p>

                    <p>
                      Total: ₹{formatPrice(booking.totalPrice)}
                    </p>

                    <p>
                      Booking status:{' '}
                      <strong className={`booking-status ${booking.status?.toLowerCase()}`}>
                        {booking.status}
                      </strong>
                    </p>

                    {booking.cancellable && (
                      <button
                        className="cancel-booking-btn"
                        onClick={() => handleCancelBooking(booking.bookingId)}
                        disabled={loading}
                      >
                        {loading ? 'Please wait...' : 'Cancel Booking'}
                      </button>
                    )}
                  </div>
                ))}
              </div>
            ) : (
              <p className="empty-events">
                You haven't booked any events yet.
              </p>
            )}

          </div>
        </div>
      )}

      {/* LOGIN AND REGISTRATION POPUP */}

      {showAuth && (
        <div className="auth-overlay">
          <div className="auth-card">

            <button
              className="close-auth"
              onClick={() => setShowAuth(false)}
              aria-label="Close"
            >
              ×
            </button>

            <span className="eyebrow">
              WELCOME TO EVENTORA
            </span>

            <h2>
              {authMode === 'login'
                ? 'Welcome back!'
                : 'Create your account'}
            </h2>

            <p className="auth-subtitle">
              {authMode === 'login'
                ? 'Log in to discover and book events.'
                : 'Join Eventora and discover exciting events.'}
            </p>

            <div className="auth-tabs">

              <button
                className={authMode === 'login' ? 'active' : ''}
                onClick={() => {
                  setAuthMode('login')
                  setMessage('')
                }}
              >
                Login
              </button>

              <button
                className={authMode === 'register' ? 'active' : ''}
                onClick={() => {
                  setAuthMode('register')
                  setMessage('')
                }}
              >
                Register
              </button>

            </div>

            <form
              onSubmit={
                authMode === 'login'
                  ? handleLogin
                  : handleRegister
              }
            >

              {authMode === 'register' && (
                <label>
                  Full name
                  <input
                    type="text"
                    placeholder="Enter your full name"
                    value={name}
                    onChange={(e) => setName(e.target.value)}
                    maxLength={100}
                    required
                  />
                </label>
              )}

              <label>
                Email address
                <input
                  type="email"
                  placeholder="Enter your email"
                  value={email}
                  onChange={(e) => setEmail(e.target.value)}
                  required
                />
              </label>

              <label>
                Password
                <input
                  type="password"
                  placeholder="Enter your password"
                  value={password}
                  onChange={(e) => setPassword(e.target.value)}
                  minLength={6}
                  required
                />
              </label>

              {message && (
                <p className={`auth-message ${messageType}`}>
                  {message}
                </p>
              )}

              <button
                className="auth-submit"
                type="submit"
                disabled={loading}
              >
                {loading
                  ? 'Please wait...'
                  : authMode === 'login'
                    ? 'Login to Eventora'
                    : 'Create Account'}
              </button>

            </form>

            <p className="auth-switch">
              {authMode === 'login'
                ? "Don't have an account? "
                : 'Already have an account? '}

              <button
                onClick={() => {
                  setAuthMode(
                    authMode === 'login' ? 'register' : 'login'
                  )
                  setMessage('')
                }}
              >
                {authMode === 'login' ? 'Register' : 'Login'}
              </button>
            </p>

          </div>
        </div>
      )}

      {/* TOAST MESSAGE */}

      {message &&
        !showAuth &&
        !showEventForm &&
        !selectedEvent &&
        !showBookings && (
          <div className={`toast-message ${messageType}`}>
            {message}
          </div>
        )}

      {/* FOOTER */}

      <footer>
        <a className="logo" href="#home">
          eventora<span>.</span>
        </a>

        <p>Discover. Experience. Remember.</p>

        <small>© 2026 Eventora. All rights reserved.</small>
      </footer>

    </div>
  )
}

export default App
