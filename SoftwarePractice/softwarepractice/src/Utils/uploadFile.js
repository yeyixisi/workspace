// src/utils/uploadFile.js
import axios from 'axios';

// 创建axios实例，可根据你项目配置调整
const instance = axios.create({
  baseURL: '',  // 如果有公共基础路径，写这里
  timeout: 10000,
  headers: {
    // 默认不写Content-Type，浏览器会自动设置为 multipart/form-data
  }
});

/**
 * 通用文件上传函数
 * @param {File} file - 要上传的文件对象
 * @param {string} business - 业务标识，比如 'course', 'chat' 等（非必填）
 * @param {string} uploadUrl - 上传接口地址，默认 '/user/uploadFile'
 * @param {string} fieldName - 表单字段名，默认 'file'
 * @returns {Promise<object>} - 返回接口响应，期望返回带有 url 字段
 */
export async function uploadFile(file, business = 'default', uploadUrl = '/user/uploadFile', fieldName = 'file') {
  if (!file) {
    throw new Error('上传文件不能为空');
  }

  const formData = new FormData();
  formData.append(fieldName, file);
  formData.append('business', business);

  try {
    const res = await instance({
      url: uploadUrl,
      method: 'post',
      data: formData
    });

    if (res && res.data && res.data.url) {
      return res.data;
    } else {
      throw new Error('上传接口返回格式错误');
    }
  } catch (error) {
    throw error;
  }
}

