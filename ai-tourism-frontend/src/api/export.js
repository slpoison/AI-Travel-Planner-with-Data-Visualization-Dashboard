import request from '@/utils/request'

export function exportAsText(id) {
  return request({
    url: `/api/export/itinerary/${id}/text`,
    method: 'get',
    responseType: 'text'
  })
}

export function exportAsHtml(id) {
  return request({
    url: `/api/export/itinerary/${id}/html`,
    method: 'get',
    responseType: 'text'
  })
}

export function exportAsJson(id) {
  return request({
    url: `/api/export/itinerary/${id}/json`,
    method: 'get'
  })
}