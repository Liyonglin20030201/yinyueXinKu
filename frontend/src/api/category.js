import request from '@/utils/request'

export function getAllCategories() {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

export function getCategoryPage(params) {
  return request({
    url: '/category/page',
    method: 'get',
    params
  })
}

export function addCategory(data) {
  return request({
    url: '/category/add',
    method: 'post',
    data
  })
}

export function updateCategory(data) {
  return request({
    url: '/category/update',
    method: 'put',
    data
  })
}

export function deleteCategory(id) {
  return request({
    url: `/category/delete/${id}`,
    method: 'delete'
  })
}
