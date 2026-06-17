import request from '@/utils/request'

export function getSystemConfigs() {
  return request({
    url: '/api/system/config',
    method: 'get'
  })
}

export function getSystemConfig(key) {
  return request({
    url: `/api/system/config/${key}`,
    method: 'get'
  })
}

export function updateSystemConfig(key, value) {
  return request({
    url: `/api/system/config/${key}`,
    method: 'put',
    data: { value }
  })
}

export function getAiParams() {
  return request({
    url: '/api/system/ai/params',
    method: 'get'
  })
}

export function getConfigsByType(type) {
  return request({
    url: `/api/system/config/type/${type}`,
    method: 'get'
  })
}