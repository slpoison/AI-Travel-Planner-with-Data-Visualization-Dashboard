import request from '@/utils/request'

export function chat(data) {
  return request({
    url: '/api/ai/chat',
    method: 'post',
    data
  })
}

export function chatWithHistory(data) {
  return request({
    url: '/api/ai/chat-with-history',
    method: 'post',
    data
  })
}

export function generateItinerary(data) {
  return request({
    url: '/api/ai/generate-itinerary',
    method: 'post',
    data
  })
}