
const API_BASE_URL = '/api'

async function handleResponse(response, fallbackMessage) {
  const data = await response.json()

  if (!response.ok) {
    throw new Error(data.message || fallbackMessage)
  }

  return data
}

export async function registerUser(userData) {
  const response = await fetch(`${API_BASE_URL}/auth/register`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(userData)
  })

  return handleResponse(response, 'Registration failed')
}

export async function loginUser(credentials) {
  const response = await fetch(`${API_BASE_URL}/auth/login`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify(credentials)
  })

  return handleResponse(response, 'Login failed')
}

export async function getCurrentUser(token) {
  const response = await fetch(`${API_BASE_URL}/auth/me`, {
    headers: { Authorization: `Bearer ${token}` }
  })

  return handleResponse(response, 'Unable to fetch profile')
}

export async function getUpcomingEvents(token) {
  const response = await fetch(`${API_BASE_URL}/events`, {
    headers: { Authorization: `Bearer ${token}` }
  })

  return handleResponse(response, 'Unable to load events')
}

// Search and filter events
export async function searchEvents(filters, token) {
  const params = new URLSearchParams()

  Object.entries(filters).forEach(([key, value]) => {
    if (value !== '' && value !== null && value !== undefined) {
      params.append(key, value)
    }
  })

  const response = await fetch(
    `${API_BASE_URL}/events/search?${params.toString()}`,
    {
      headers: {
        Authorization: `Bearer ${token}`
      }
    }
  )

  return handleResponse(response, 'Unable to search events')
}

export async function createEvent(eventData, token) {
  const response = await fetch(`${API_BASE_URL}/events`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`
    },
    body: JSON.stringify(eventData)
  })

  return handleResponse(response, 'Unable to create event')
}

// Book tickets for an event
export async function bookTickets(eventId, tickets, token) {
  const response = await fetch(
    `${API_BASE_URL}/bookings/events/${eventId}`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`
      },
      body: JSON.stringify({ tickets })
    }
  )

  return handleResponse(response, 'Unable to book tickets')
}

// Get bookings of the logged-in user
export async function getMyBookings(token) {
  const response = await fetch(`${API_BASE_URL}/bookings/my`, {
    headers: {
      Authorization: `Bearer ${token}`
    }
  })

  return handleResponse(response, 'Unable to load your bookings')
}

// Cancel a booking
export async function cancelBooking(bookingId, token) {
  const response = await fetch(
    `${API_BASE_URL}/bookings/${bookingId}/cancel`,
    {
      method: 'PATCH',
      headers: {
        Authorization: `Bearer ${token}`
      }
    }
  )

  return handleResponse(response, 'Unable to cancel booking')
}

// Update an existing event (Admin only)
export async function updateEvent(eventId, eventData, token) {
  const response = await fetch(`${API_BASE_URL}/events/${eventId}`, {
    method: 'PUT',
    headers: {
      'Content-Type': 'application/json',
      Authorization: `Bearer ${token}`
    },
    body: JSON.stringify(eventData)
  })

  return handleResponse(response, 'Unable to update event')
}

// Delete an event (Admin only)
export async function deleteEvent(eventId, token) {
  const response = await fetch(`${API_BASE_URL}/events/${eventId}`, {
    method: 'DELETE',
    headers: {
      Authorization: `Bearer ${token}`
    }
  })

  return handleResponse(response, 'Unable to delete event')
}

// Add seats to an existing event (Admin only)
export async function addSeats(eventId, seats, token) {
  const response = await fetch(
    `${API_BASE_URL}/events/${eventId}/add-seats`,
    {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token}`
      },
      body: JSON.stringify({ seats })
    }
  )

  return handleResponse(response, 'Unable to add seats')
}
