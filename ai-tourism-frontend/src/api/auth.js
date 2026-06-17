import request from '@/utils/request'

export function register(data) {
  return request({
    url: '/api/auth/register',
    method: 'post',
    data
  })
}

export function login(data) {
  return request({
    url: '/api/auth/login',
    method: 'post',
    data
  })
}

export function getUserInfo() {
  return request({
    url: '/api/auth/profile',
    method: 'get'
  })
}

export function updateProfile(data) {
  return request({
    url: '/api/auth/profile',
    method: 'put',
    data
  })
}

export function changePassword(data) {
  return request({
    url: '/api/auth/password',
    method: 'put',
    data
  })
}

export function forgotPassword(email) {
  return request({
    url: '/api/auth/forgot-password',
    method: 'post',
    data: { email }
  })
}

export function resetPassword(data) {
  return request({
    url: '/api/auth/reset-password',
    method: 'post',
    data
  })
}

export function refreshToken(refreshToken) {
  return request({
    url: '/api/auth/refresh',
    method: 'post',
    data: { refreshToken }
  })
}

export function getAllUsers() {
  return request({
    url: '/api/admin/users',
    method: 'get'
  })
}

export function resetUserPassword(userId, newPassword) {
  return request({
    url: `/api/admin/users/${userId}/reset-password`,
    method: 'post',
    data: { newPassword }
  })
}

export function deleteUser(userId) {
  return request({
    url: `/api/admin/users/${userId}`,
    method: 'delete'
  })
}

export function updateUserStatus(userId, status) {
  return request({
    url: `/api/admin/users/${userId}/status`,
    method: 'put',
    data: { status }
  })
}