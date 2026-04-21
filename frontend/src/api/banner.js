import request from '@/utils/request'

export function getActiveBanners() {
  return request({
    url: '/banner/list',
    method: 'get'
  })
}

export function getBannerPage(params) {
  return request({
    url: '/banner/page',
    method: 'get',
    params
  })
}

export function addBanner(data) {
  return request({
    url: '/banner/add',
    method: 'post',
    data
  })
}

export function updateBanner(data) {
  return request({
    url: '/banner/update',
    method: 'put',
    data
  })
}

export function deleteBanner(id) {
  return request({
    url: `/banner/delete/${id}`,
    method: 'delete'
  })
}
