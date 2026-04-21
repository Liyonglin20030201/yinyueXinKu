import request from '@/utils/request'

export function getMusicList(params) {
  return request({
    url: '/music/list',
    method: 'get',
    params
  })
}

export function searchMusic(keyword, limit) {
  return request({
    url: '/music/search',
    method: 'get',
    params: { keyword, limit }
  })
}

export function getMusicDetail(id) {
  return request({
    url: `/music/detail/${id}`,
    method: 'get'
  })
}

export function getMusicByCategory(categoryId, limit) {
  return request({
    url: `/music/category/${categoryId}`,
    method: 'get',
    params: { limit }
  })
}

export function getHotMusic(limit) {
  return request({
    url: '/music/rank/hot',
    method: 'get',
    params: { limit }
  })
}

export function getNewMusic(limit) {
  return request({
    url: '/music/rank/new',
    method: 'get',
    params: { limit }
  })
}

export function getSurgeMusic(limit) {
  return request({
    url: '/music/rank/surge',
    method: 'get',
    params: { limit }
  })
}

export function incrementPlayCount(id) {
  return request({
    url: `/music/play/${id}`,
    method: 'post'
  })
}

export function addMusic(data) {
  return request({
    url: '/music/add',
    method: 'post',
    data
  })
}

export function updateMusic(data) {
  return request({
    url: '/music/update',
    method: 'put',
    data
  })
}

export function deleteMusic(id) {
  return request({
    url: `/music/delete/${id}`,
    method: 'delete'
  })
}

export function batchDeleteMusic(ids) {
  return request({
    url: '/music/delete/batch',
    method: 'delete',
    data: ids
  })
}
