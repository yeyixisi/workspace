import instance from "./instance";
import { useUserStore } from '@/stores/user';


// 更新用户个人信息
export const updateProfile = (data) => {
  return instance({
    url: '/user/update-profile',
    method: 'post',
    data
  })
}
// 上传用户头像
export const uploadAvatar = (avatarFile) => {
  const userStore = useUserStore();
  const formData = new FormData();
  formData.append('file', avatarFile); 
  formData.append('username', userStore.userInfo.name);
  

  return instance({
    url: '/user/upload-avatar', 
    method: 'post',
    data: formData
  })
}

// 获取用户详细信息
export const fetchUserProfile = (username) => {
  const userStore = useUserStore();
  return instance({
    url: '/user/profile',
    method: 'post',
    data: {
      username: username || userStore.userInfo.name
    }
  })
}