// 测试接口
import request from '@/utils/request'

export function testHello() {
  return request({
    url: '/api-test/hello',
    method: 'get'
  })
}