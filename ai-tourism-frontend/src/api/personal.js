import request from '@/utils/request'

export function getPersonalStats() {
  return request({
    url: '/api/personal/stats',
    method: 'get'
  })
}

export function getPersonalTrend(days) {
  return request({
    url: '/api/personal/trend',
    method: 'get',
    params: { days }
  })
}