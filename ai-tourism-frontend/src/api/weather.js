import request from '@/utils/request'

export function getCurrentWeather(city) {
  return request({
    url: '/api/weather/current',
    method: 'get',
    params: { city }
  })
}

export function getDailyWeather(city) {
  return request({
    url: '/api/weather/3d',
    method: 'get',
    params: { city }
  })
}

export function getWeeklyWeather(city) {
  return request({
    url: '/api/weather/7d',
    method: 'get',
    params: { city }
  })
}