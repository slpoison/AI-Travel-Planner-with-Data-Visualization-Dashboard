import request from '@/utils/request'

export function submitFeedback(data) {
  return request({
    url: '/api/feedback',
    method: 'post',
    data
  })
}

export function getMyFeedbacks() {
  return request({
    url: '/api/feedback/my',
    method: 'get'
  })
}

export function getAllFeedbacks(params) {
  return request({
    url: '/api/admin/feedbacks',
    method: 'get',
    params
  })
}

export function getFeedbackById(id) {
  return request({
    url: `/api/admin/feedbacks/${id}`,
    method: 'get'
  })
}

export function createFeedback(data) {
  return request({
    url: '/api/admin/feedbacks',
    method: 'post',
    data
  })
}

export function updateFeedback(id, data) {
  return request({
    url: `/api/admin/feedbacks/${id}`,
    method: 'put',
    data
  })
}

export function replyFeedback(id, reply) {
  return request({
    url: `/api/admin/feedbacks/${id}/reply`,
    method: 'put',
    data: { reply }
  })
}

export function deleteFeedback(id) {
  return request({
    url: `/api/admin/feedbacks/${id}`,
    method: 'delete'
  })
}