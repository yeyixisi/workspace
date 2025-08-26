import instance from "./instance";
export const login=(data)=>{
    
    return instance({
        url:'/login',
        method:'post',
        data:data
    })
}
export const register=(data)=>{
    return instance({
        url:'/register',
        method:'post',
        data:data
    })
}
export const refreshToken=(data)=>{
    
    return instance({
        url:'/refreshToken',
        method:'post',
        data:data
    })
}
// 获取验证码
export const getCodeImg=()=> {
    return instance({
      url: '/captcha/code',
      method: 'get',
      timeout: 20000
    })
}
//获取验证码状态
export const getCaptchaStatus=()=> {
return instance({
    url: '/captcha/status',
    method: 'get',
    timeout: 20000
})
}