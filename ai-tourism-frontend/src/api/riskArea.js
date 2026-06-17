import request from '@/utils/request'

export function getPublicRiskAreas() {
  return request({
    url: '/api/public/risk-areas',
    method: 'get'
  })
}

export function getAllRiskAreas() {
  return request({
    url: '/api/admin/risk-areas',
    method: 'get'
  })
}

export function getRiskAreaById(id) {
  return request({
    url: `/api/admin/risk-areas/${id}`,
    method: 'get'
  })
}

export function createRiskArea(data) {
  return request({
    url: '/api/admin/risk-areas',
    method: 'post',
    data
  })
}

export function updateRiskArea(id, data) {
  return request({
    url: `/api/admin/risk-areas/${id}`,
    method: 'put',
    data
  })
}

export function deleteRiskArea(id) {
  return request({
    url: `/api/admin/risk-areas/${id}`,
    method: 'delete'
  })
}
