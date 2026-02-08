import axios from 'axios'

// 创建axios实例
const api = axios.create({
  baseURL: '/api',
  timeout: 10000,
  headers: {
    'Content-Type': 'application/json'
  }
})

// 请求拦截器
api.interceptors.request.use(
  config => {
    // 可以在这里添加token等认证信息
    return config
  },
  error => {
    console.error('请求错误:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
api.interceptors.response.use(
  response => {
    const res = response.data
    if (!res.success) {
      console.error('响应错误:', res.message)
      return Promise.reject(new Error(res.message || '请求失败'))
    }
    return res.data
  },
  error => {
    console.error('响应错误:', error)
    return Promise.reject(error)
  }
)

// 配置元数据API
export const configMetadataApi = {
  // 获取所有配置元数据
  getAll: () => api.get('/admin/config/metadata'),
  
  // 根据编码获取配置元数据
  getByCode: (code) => api.get(`/admin/config/metadata/${code}`),
  
  // 根据分类获取配置元数据
  getByCategory: (category) => api.get(`/admin/config/metadata/category/${category}`),
  
  // 根据状态获取配置元数据
  getByStatus: (status) => api.get(`/admin/config/metadata/status/${status}`),
  
  // 创建配置元数据
  create: (data) => api.post('/admin/config/metadata', data),
  
  // 更新配置元数据
  update: (data) => api.put('/admin/config/metadata', data),
  
  // 删除配置元数据
  delete: (code) => api.delete(`/admin/config/metadata/${code}`)
}

// 配置实例API
export const configInstanceApi = {
  // 获取所有配置实例
  getAll: () => api.get('/admin/config/instance'),
  
  // 根据ID获取配置实例
  getById: (id) => api.get(`/admin/config/instance/${id}`),
  
  // 根据配置元数据编码获取配置实例
  getByMetadataCode: (metadataCode) => api.get(`/admin/config/instance/metadata/${metadataCode}`),
  
  // 根据状态获取配置实例
  getByStatus: (status) => api.get(`/admin/config/instance/status/${status}`),
  
  // 根据配置元数据编码和状态获取配置实例
  getByMetadataCodeAndStatus: (metadataCode, status) => 
    api.get(`/admin/config/instance/metadata/${metadataCode}/status/${status}`),
  
  // 创建配置实例
  create: (data) => api.post('/admin/config/instance', data),
  
  // 更新配置实例
  update: (data) => api.put('/admin/config/instance', data),
  
  // 删除配置实例
  delete: (id) => api.delete(`/admin/config/instance/${id}`)
}

export default api