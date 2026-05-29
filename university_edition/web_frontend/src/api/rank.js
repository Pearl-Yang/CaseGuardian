import request from '@/utils/request'

export function getRankList(params) {
  return request({
    url: '/rank/list',
    method: 'get',
    params
  })
}

export function getPersonalRank() {
  return request({
    url: '/rank/personal',
    method: 'get'
  })
}
