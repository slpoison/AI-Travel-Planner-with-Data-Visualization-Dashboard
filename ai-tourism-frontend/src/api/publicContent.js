import request from '@/utils/request'

export function getNews() {
  return request({
    url: '/api/public/news',
    method: 'get'
  })
}

export function getNewsById(id) {
  return request({
    url: `/api/public/news/${id}`,
    method: 'get'
  })
}

export function getHeatmap() {
  return request({
    url: '/api/public/heatmap',
    method: 'get'
  })
}

export function getRecommendedTrips() {
  return request({
    url: '/api/public/recommended-trips',
    method: 'get'
  })
}

export function getRecommendedTripById(id) {
  return request({
    url: `/api/public/recommended-trips/${id}`,
    method: 'get'
  })
}

export function getFAQ() {
  return request({
    url: '/api/public/faq',
    method: 'get'
  })
}

export function getFAQById(id) {
  return request({
    url: `/api/public/faq/${id}`,
    method: 'get'
  })
}

// 新闻管理接口
export function createNews(data) {
  return request({
    url: '/api/admin/news',
    method: 'post',
    data
  })
}

export function updateNews(id, data) {
  return request({
    url: `/api/admin/news/${id}`,
    method: 'put',
    data
  })
}

export function deleteNews(id) {
  return request({
    url: `/api/admin/news/${id}`,
    method: 'delete'
  })
}

export function getAllNews(params) {
  return request({
    url: '/api/admin/news',
    method: 'get',
    params
  })
}

// 问答管理接口
export function createQuestion(data) {
  return request({
    url: '/api/qa/question',
    method: 'post',
    data
  })
}

export function createAnswer(data) {
  return request({
    url: '/api/qa/answer',
    method: 'post',
    data
  })
}

export function getQuestions(params) {
  return request({
    url: '/api/qa/questions',
    method: 'get',
    params
  })
}

export function getQuestionById(id) {
  return request({
    url: `/api/qa/questions/${id}`,
    method: 'get'
  })
}

export function updateQuestion(id, data) {
  return request({
    url: `/api/admin/qa/${id}`,
    method: 'put',
    data
  })
}

export function deleteQuestion(id) {
  return request({
    url: `/api/admin/qa/${id}`,
    method: 'delete'
  })
}

export function getAllQuestions(params) {
  return request({
    url: '/api/admin/qa',
    method: 'get',
    params
  })
}

export function checkSensitiveWords(content) {
  return request({
    url: '/api/qa/check-sensitive',
    method: 'post',
    data: { content }
  })
}
