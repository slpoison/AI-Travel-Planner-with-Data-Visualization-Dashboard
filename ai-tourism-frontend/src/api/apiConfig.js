import request from '@/utils/request'

export function getUserApiConfigs() {
  return request({
    url: '/api/user-api-config',
    method: 'get'
  })
}

export function saveApiConfig(data) {
  return request({
    url: '/api/user-api-config',
    method: 'post',
    data
  })
}

export function deleteApiConfig(id) {
  return request({
    url: `/api/user-api-config/${id}`,
    method: 'delete'
  })
}

export function toggleApiConfig(id, isEnabled) {
  return request({
    url: `/api/user-api-config/${id}/toggle`,
    method: 'put',
    params: { isEnabled }
  })
}