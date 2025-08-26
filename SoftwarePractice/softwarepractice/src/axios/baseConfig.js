//baseConfig.js文件是axios的基础配置，包含了请求地址、超时时间、请求头等信息。
const baseConfig = {
  baseURL: '/sands',                     // 使用Vite代理
  timeout: 5000,                         // 超时时间
  headers: {
    // 不再设置默认的Authorization头，由拦截器根据实际情况添加
  },
  method: 'get',                        // 请求方法
  withCredentials: true,                 // 允许携带cookie
  responseType: 'json'                   // 返回数据类型
}
export default baseConfig;