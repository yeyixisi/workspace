import instance from './instance'

// 获取消息记录
export const fetchMessages = (data) => {
  return instance({
    url: '/user/get-message',
    method: 'post',
    data
  })
}

// 获取聊天用户列表
export const fetchChatUsers = (data) => {
  return instance({
    url: '/user/get-chat-users',
    method: 'post',
    data
  })
}

// 获取好友用户列表
export const fetchFriendUsers = (data) => {
  return instance({
    url: '/user/get-friend-users',
    method: 'post',
    data
  })
}

// 获取好友请求列表
export const fetchFriendRequests = (data) => {
  return instance({
    url: '/user/get-friend-requests',
    method: 'post',
    data
  })
}

// 返回好友请求结果
export const returnFriendRequestAnswer = (data) => {
  return instance({
    url: '/user/return-friend-request-answer',
    method: 'post',
    data
  })
}

//同意添加好友
export const acceptAddFriend = (data) => {
    
    return instance({
        url:'/user/addFriend',
        method:'post',
        data:data
    })
} 


//搜索好友
export const searchUsers = (data) => {
    
    return instance({
        url:'/user/getUser',
        method:'post',
        data:data
    })
}

