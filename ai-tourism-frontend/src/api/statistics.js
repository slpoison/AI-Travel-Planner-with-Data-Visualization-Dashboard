import request from '@/utils/request'

export function getDestinationHot() {
  return request({
    url: '/api/stats/destination-ranking',
    method: 'get'
  })
}

export function getBudgetDistribution() {
  return request({
    url: '/api/stats/budget-distribution',
    method: 'get'
  })
}

export function getDaysPreference() {
  return request({
    url: '/api/stats/days-preference',
    method: 'get'
  })
}

export function getTopAttractions() {
  return request({
    url: '/api/stats/top-attractions',
    method: 'get'
  })
}

export function getMonthlyTrend() {
  return request({
    url: '/api/stats/monthly-trend',
    method: 'get'
  })
}

export function getTravelType() {
  return request({
    url: '/api/stats/travel-type',
    method: 'get'
  })
}