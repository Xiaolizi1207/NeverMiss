// 获取用户ID（从本地存储或其他地方）
const getUserId = () => {
  // TODO: 从实际应用中获取用户ID
  return uni.getStorageSync('userId') || '1'
}

const BASE_URL = 'http://127.0.0.1:8080'

/**
 * uni-app 请求封装
 * @param {Object} config - 请求配置
 * @returns {Promise}
 */
export default function request(config) {
  const {
    url,
    method = 'GET',
    data = null,
    params = null,
    header = {}
  } = config

  return new Promise((resolve, reject) => {
    // 构建完整 URL
    let fullUrl = BASE_URL + url
    
    // 处理 GET 请求的 params
    if (params && method.toUpperCase() === 'GET') {
      const queryString = new URLSearchParams(params).toString()
      if (queryString) {
        fullUrl += (fullUrl.includes('?') ? '&' : '?') + queryString
      }
    }

    uni.request({
      url: fullUrl,
      method: method.toUpperCase(),
      data: method.toUpperCase() !== 'GET' ? data : undefined,
      header: {
        'Content-Type': 'application/json',
        'UserId': getUserId(),
        ...header
      },
      timeout: 5000,
      success: (response) => {
        console.log('HTTP 响应状态码:', response.statusCode);
        console.log('HTTP 响应数据:', response.data);
        const res = response.data
        if (res.code === 200) {
          console.log('请求成功，返回数据:', res.data);
          resolve(res.data)
        } else {
          console.error('业务错误 - 错误码:', res.code, '错误信息:', res.message);
          reject(new Error(res.message || 'Error'))
        }
      },
      fail: (error) => {
        console.error('网络请求错误', error);
        reject(error)
      }
    })
  })
}
