import request from '@/utils/request'

export function getOperationLogs(params) {
  return request({
    url: '/api/logs/operations',
    method: 'get',
    params
  })
}

export function getApiCallLogs(params) {
  return request({
    url: '/api/logs/api-calls',
    method: 'get',
    params
  })
}

export function getPopularApis() {
  return request({
    url: '/api/logs/api-calls/popular',
    method: 'get'
  })
}