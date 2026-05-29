import request from '@/utils/request'

export function getCompetitionList(params) {
  return request({
    url: '/competition/list',
    method: 'get',
    params
  })
}

export function getCompetitionDetail(id) {
  return request({
    url: `/competition/${id}`,
    method: 'get'
  })
}

export function joinCompetition(id) {
  return request({
    url: `/competition/${id}/join`,
    method: 'post'
  })
}

export function startCompetition(id) {
  return request({
    url: `/competition/${id}/start`,
    method: 'post'
  })
}

export function submitAnswers(id, data) {
  return request({
    url: `/competition/${id}/submit`,
    method: 'post',
    data
  })
}

export function getRanking(id) {
  return request({
    url: `/competition/${id}/ranking`,
    method: 'get'
  })
}
