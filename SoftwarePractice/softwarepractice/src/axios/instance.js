import axios from 'axios'
import baseConfig from './baseConfig.js'
import router from '../router/index.js'
import { setCookie, getCookie } from '@/Utils/cookieUtil.js';
import { refreshToken } from './requestLogin.js';
import { ElMessage } from 'element-plus'
//js文件中不能用vue规范的import语法，只能用require语法
const instance = axios.create({ ...baseConfig });  // 创建axios实例

// 请求拦截器,config是从instance.request()方法中传入的参数,可以对config做一些处理,比如设置headers,添加token等
//config初始值是从baseConfig中获取的
instance.interceptors.request.use(config => {
  // 检查是否是不需要认证的公共接口
  const publicEndpoints = ['/register', '/login', '/captcha/code', '/captcha/status'];
  const isPublicEndpoint = publicEndpoints.some(endpoint =>
    config.url.includes(endpoint)
  );

  // 只对非公共端点设置Authorization头
  if (!isPublicEndpoint) {
    let token = getCookie('sands_ACCESS_TOKEN');
    // 只有当token存在且不为'undefined'时才设置Authorization头
    if (token && token !== 'undefined') {
      config.headers.Authorization = 'Bearer ' + token;
    }
  } else {
    // 确保公共端点不包含Authorization头
    delete config.headers.Authorization;
  }

  // 动态设置 Content-Type
  if (!config.headers['Content-Type']) {
    // 默认 JSON 格式
    config.headers['Content-Type'] = 'application/json;charset=UTF-8';
  }
  // 如果是 FormData，让浏览器自动处理（删除手动设置的 Content-Type）
  if (config.data instanceof FormData) {
    delete config.headers['Content-Type'];
  }

  return config;
}, error => {
  return Promise.reject(error);
});


// 响应拦截器
instance.interceptors.response.use(response => {
  // 对响应数据做点什么,数据解套，分析。
  return response.data;

}, error => {
  // 对响应错误做点什么
  console.log(error);
  if (error.code === 'ECONNABORTED' && error.message.indexOf('timeout') !== -1) {
    ElMessage.error('请求超时，请重试, 请联系管理员！')
    return Promise.reject(error)
  }

  // 检查 error.response 是否存在
  if (!error.response) {
    ElMessage.error('网络连接错误，请检查后端服务是否启动！');
    return Promise.reject(error);
  }

  if (error.response.status === 403) {
    // 检查是否是不需要认证的接口（如注册、登录等）
    const publicEndpoints = ['/register', '/login', '/captcha/code', '/captcha/status'];
    const isPublicEndpoint = publicEndpoints.some(endpoint =>
      error.config.url.includes(endpoint)
    );

    if (!isPublicEndpoint) {
      //access_token失效，向/refreshToken发送请求，获取新的access_token
      let token = getCookie('sands_REFRESH_TOKEN');
      console.log("refresh token:" + token)
      let data = {
        refreshToken: token
      };
      console.log(data);
      refreshToken(data).then((res) => {
        console.log(res);
        if (res.code === 200) {
          setCookie("sands_ACCESS_TOKEN", res.data.ACCESS_TOKEN, 10);
          console.log("refresh token success");
          ElMessage.error('刷新Token，操作未执行，请重新操作！')
        }
      });
    } else {
      // 对于公共端点的403错误，直接传递给调用者处理
      console.log('Public endpoint 403 error:', error.config.url);
    }
  } else if (error.response.status === 401) {
    router.push('/login');
  } else if (error.response.status === 500) {
    ElMessage.error('服务器报错，操作失败，请联系管理员！')
  }
  return Promise.reject(error)
})




export default instance      // 导出实例