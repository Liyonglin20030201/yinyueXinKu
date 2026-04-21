import request from '@/utils/request'

export function login(account, password) {
  return request({
    url: '/user/login',
    method: 'post',
    params: { account, password }
  })
}

export function loginByPhone(phone, code) {
  return request({
    url: '/user/login/phone',
    method: 'post',
    params: { phone, code }
  })
}

export function register(username, password, phone) {
  return request({
    url: '/user/register',
    method: 'post',
    params: { username, password, phone }
  })
}

export function getUserInfo() {
  return request({
    url: '/user/info',
    method: 'get'
  })
}

export function updateUserInfo(data) {
  return request({
    url: '/user/info',
    method: 'put',
    data
  })
}

export function updatePassword(oldPassword, newPassword) {
  return request({
    url: '/user/password',
    method: 'put',
    params: { oldPassword, newPassword }
  })
}

export function checkUsername(username) {
  return request({
    url: '/user/check-username',
    method: 'get',
    params: { username }
  })
}

export function checkPhone(phone) {
  return request({
    url: '/user/check-phone',
    method: 'get',
    params: { phone }
  })
}

export function getUserList(params) {
  return request({
    url: '/user/list',
    method: 'get',
    params
  })
}

export function banUser(userId, status) {
  return request({
    url: `/user/ban/${userId}`,
    method: 'put',
    params: { status }
  })
}
