import { getCookie } from '@/Utils/cookieUtil';
import { useUserStore } from '@/stores/user';
import { ElMessage } from 'element-plus';
import { wsClient } from '@/Utils/webSocketUtil';

export function handleFriendResponse(toUsername, status) {
  const userStore = useUserStore();  // 放在函数内避免 pinia 跨模块失效
  const currentUser = userStore.userInfo.name;
  const token = getCookie('sands_ACCESS_TOKEN');

  const body = {
    fromUsername: currentUser,
    toUsername: toUsername,
    status: status  // accepted / rejected
  };

  wsClient.send('/app/friendResponse', {
    Authorization: `Bearer ${token}`,
    'X-Client-Type': 'web'
  }, body);

  if (status === 'accepted') {
    ElMessage.success('已同意添加好友');
  } else {
    ElMessage.info('已拒绝好友请求');
  }
}
