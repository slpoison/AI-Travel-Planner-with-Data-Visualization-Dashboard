import request from '@/utils/request'

export function getAllUsers() {
  return request({
    url: '/api/admin/users',
    method: 'get'
  })
}

export function getUserById(id) {
  return request({
    url: `/api/admin/users/${id}`,
    method: 'get'
  })
}

export function resetUserPassword(id, data) {
  return request({
    url: `/api/admin/users/${id}/reset-password`,
    method: 'post',
    data
  })
}

export function deleteUser(id) {
  return request({
    url: `/api/admin/users/${id}`,
    method: 'delete'
  })
}

export function enableUser(id) {
  return request({
    url: `/api/admin/users/${id}/enable`,
    method: 'put'
  })
}

export function disableUser(id) {
  return request({
    url: `/api/admin/users/${id}/disable`,
    method: 'put'
  })
}