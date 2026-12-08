import request from '@/utils/request'

export function opcuaListApi(params) {
  return request({ url: '/opcua', method: 'get', params })
}

export function opcuaAddApi(data) {
  return request({ url: '/opcua', method: 'post', data })
}

export function opcuaUpdateApi(data) {
  return request({ url: '/opcua', method: 'put', data })
}

export function opcuaDeleteApi(id) {
  return request({ url: `/opcua/${id}`, method: 'delete' })
}

export function opcuaTestApi(id) {
  return request({ url: `/opcua/${id}/test`, method: 'post' })
}
