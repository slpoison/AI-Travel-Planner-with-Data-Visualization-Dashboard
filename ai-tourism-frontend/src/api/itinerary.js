import request from '@/utils/request'

export function getItineraries(params) {
  return request({
    url: '/api/itinerary',
    method: 'get',
    params
  })
}

export function createItinerary(data) {
  return request({
    url: '/api/itinerary',
    method: 'post',
    data
  })
}

export function updateItinerary(id, data) {
  return request({
    url: `/api/itinerary/${id}`,
    method: 'put',
    data
  })
}

export function deleteItinerary(id) {
  return request({
    url: `/api/itinerary/${id}`,
    method: 'delete'
  })
}

export function getItineraryDetail(id) {
  return request({
    url: `/api/itinerary/${id}`,
    method: 'get'
  })
}

export function getHistory(userId) {
  return request({
    url: '/api/itinerary/history',
    method: 'get',
    params: { userId }
  })
}

export function getAllItineraries(params) {
  return request({
    url: '/api/itinerary',
    method: 'get',
    params
  })
}

export function updateItineraryStatus(id, status) {
  return request({
    url: `/api/itinerary/${id}/status`,
    method: 'put',
    data: { status }
  })
}