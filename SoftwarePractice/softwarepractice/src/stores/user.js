import { defineStore } from 'pinia';
import { getCookie } from '@/Utils/cookieUtil.js';
import TokenUtil from '@/Utils/tokenUtil.js';
import { updateProfile, uploadAvatar, fetchUserProfile } from '@/axios/requestProfile.js';

export const useUserStore = defineStore('user', {
  state: () => ({
    isLoggedIn: false,
    userInfo: {
      name: '',
      role: '',
      avatar: 'src/assets/icon/icon_user.png',//默认头像
      nickname: '',
      gender: '',
      age: '',
      email: '',
      phone: '',
    }
  }),

  actions: {
    initialize() {
      const token = getCookie("sands_ACCESS_TOKEN");
      if (token && !TokenUtil.isTokenExpired(token)) {
        this.isLoggedIn = true;
        const username = TokenUtil.getUsername(token) || '';
        const role = TokenUtil.getUserRole(token) || '';

        // 先加载本地缓存的基础信息
        this.userInfo = {
          ...this.userInfo,
          name: username,
          role,
          ...this.loadUserInfoFromStorage()
        };

        // 请求最新用户详情，按字段合并，保留 JWT 中解析出的 role/name
        fetchUserProfile(username).then(profile => {
          if (profile) {
            const payload = profile?.data ?? profile;
            this.userInfo = {
              ...this.userInfo,
              ...payload,
              // 强制保留登录态解析到的关键信息，避免被空值覆盖
              role: this.userInfo.role,
              name: this.userInfo.name,
            };
            this.saveUserInfoToStorage();
          }
        });
      } else {
        if (token) {
          alert("登录信息已过期，请重新登录！");
        }
        this.logout();
      }
    },

    login(token) {
      if (!token) return false;

      this.isLoggedIn = true;
      const username = TokenUtil.getUsername(token) || '';
      const role = TokenUtil.getUserRole(token) || '';

      // 先赋值基本信息
      this.userInfo = {
        ...this.userInfo,
        name: username,
        role,
        ...this.loadUserInfoFromStorage()
      };

      // 请求用户详细信息
      return fetchUserProfile(username).then(profile => {
        if (profile) {
          const payload = profile?.data ?? profile;
          this.userInfo = {
            ...this.userInfo,
            ...payload,
            role: this.userInfo.role,
            name: this.userInfo.name,
          };
          this.saveUserInfoToStorage();
        }
        console.log('用户登录成功:', this.userInfo);
        return true;
      });
    },

    logout() {
      this.isLoggedIn = false;
      this.userInfo = {
        name: '',
        role: '',
        avatar: '/src/assets/vue.svg',
        nickname: '',
        gender: '',
        age: '',
        email: '',
        phone: '',
      };
      document.cookie = "sands_ACCESS_TOKEN=;expires=Thu, 01 Jan 1970 00:00:00 GMT";
      document.cookie = "sands_REFRESH_TOKEN=;expires=Thu, 01 Jan 1970 00:00:00 GMT";
      localStorage.removeItem('userProfile');
    },

    updateUserInfo(newInfo) {
      if (!this.isLoggedIn) return false;

      // 排除avatar字段，因为头像有单独的处理方法
      const { avatar, ...otherInfo } = newInfo;
      const finalInfo = { username: this.userInfo.name, ...otherInfo };
      console.log(finalInfo)
      return updateProfile(finalInfo)
        .then(response => {
          if (response.code == 200) {
            this.userInfo = {
              ...this.userInfo,
              ...finalInfo

            };
            this.saveUserInfoToStorage();
            return true;
          } else {
            console.error('个人信息更新失败:', response.message);
            return false;
          }
        })
        .catch(err => {
          console.error('更新个人信息接口错误:', err);
          return false;
        });
    },

    updateAvatar(avatarFile) {
      if (!this.isLoggedIn) {
        console.error('用户未登录');
        return Promise.resolve(false)
      };

      // 检查avatarFile是否为File对象
      if (!(avatarFile instanceof File)) {
        console.error('头像必须是一个文件对象');
        return Promise.resolve(false);
      }
      // 检查文件类型和大小
      if (!avatarFile.type.match('image.*')) {
        console.error('只有图片文件可以上传');
        return Promise.resolve(false);
      }
      if (avatarFile.size > 2 * 1024 * 1024) {
        console.error('图片大小不能超过2MB');
        return Promise.resolve(false);
      }

      // 调用上传头像的API
      return uploadAvatar(avatarFile)
        .then(response => {

          console.log('头像上传响应:', response);

          if (response.success == true) {
            this.userInfo.avatar = response.avatarUrl;
            this.saveUserInfoToStorage();
            return true;
          } else {
            console.error('头像上传失败:', response.message);
            return false;
          }
        })
        .catch(error => {
          console.error('头像上传错误:', error);
          return false;
        });
    },

    // 新增方法：保存用户信息到本地存储
    saveUserInfoToStorage() {
      if (this.isLoggedIn) {
        localStorage.setItem('userProfile', JSON.stringify(this.userInfo));
      }
    },

    // 新增方法：从本地存储加载用户信息
    loadUserInfoFromStorage() {
      try {
        const profile = localStorage.getItem('userProfile');
        return profile ? JSON.parse(profile) : {};
      } catch (e) {
        console.error('Failed to load user profile from storage', e);
        return {};
      }
    }
  }
});