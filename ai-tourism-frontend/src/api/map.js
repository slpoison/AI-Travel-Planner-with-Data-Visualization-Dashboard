import request from '@/utils/request'

export function geocode(address) {
  return request({
    url: '/api/map/geocode',
    method: 'get',
    params: { address }
  })
}

export function reverseGeocode(lat, lng) {
  return request({
    url: '/api/map/reverse-geocode',
    method: 'get',
    params: { lat, lng }
  })
}

export function searchAttractions(city, keyword, pageSize = 10) {
  return request({
    url: '/api/map/attractions',
    method: 'get',
    params: { city, keyword, pageSize }
  })
}

export function searchHotels(city, keyword, pageSize = 10) {
  return request({
    url: '/api/map/hotels',
    method: 'get',
    params: { city, keyword, pageSize }
  })
}

export function searchRestaurants(city, keyword, pageSize = 10) {
  return request({
    url: '/api/map/restaurants',
    method: 'get',
    params: { city, keyword, pageSize }
  })
}