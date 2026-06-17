import request from '@/utils/request'

export function getAttractions(params) {
  return request({
    url: '/api/attractions',
    method: 'get',
    params
  })
}

export function getAttractionDetail(id) {
  return request({
    url: `/api/attractions/${id}`,
    method: 'get'
  })
}

export function searchAttractions(keyword) {
  return request({
    url: '/api/attractions/search',
    method: 'get',
    params: { keyword }
  })
}

export function addAttraction(data) {
  return request({
    url: '/api/attractions',
    method: 'post',
    data
  })
}

export function updateAttraction(id, data) {
  return request({
    url: `/api/attractions/${id}`,
    method: 'put',
    data
  })
}

export function deleteAttraction(id) {
  return request({
    url: `/api/attractions/${id}`,
    method: 'delete'
  })
}

export function getProvinces() {
  return request({
    url: '/api/crawler/provinces',
    method: 'get'
  })
}

export function getCities(province) {
  return request({
    url: '/api/crawler/cities',
    method: 'get',
    params: { province }
  })
}

export function crawlAttractionsByCity(city) {
  return request({
    url: '/api/crawler/attractions/city',
    method: 'get',
    params: { city }
  })
}

export function crawlAttractionsByProvince(province) {
  return request({
    url: '/api/crawler/attractions/province',
    method: 'get',
    params: { province }
  })
}

export function crawlAllAttractions() {
  return request({
    url: '/api/crawler/attractions/all',
    method: 'get'
  })
}

export function saveAttractionsByProvince(province) {
  return request({
    url: '/api/crawler/save/province',
    method: 'post',
    params: { province }
  })
}

export function saveAllAttractions() {
  return request({
    url: '/api/crawler/save/all',
    method: 'post'
  })
}