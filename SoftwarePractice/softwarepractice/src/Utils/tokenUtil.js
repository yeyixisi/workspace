class TokenUtil {
  // 解析JWT并返回完整Payload对象
  static parseToken(token) {
    if (!token || typeof token !== 'string') {
      console.error('Invalid token format');
      return null;
    }
    
    try {
      const parts = token.split('.');
      if (parts.length !== 3) {
        console.error('Invalid JWT structure');
        return null;
      }

      const base64Url = parts[1];
      const base64 = base64Url.replace(/-/g, '+').replace(/_/g, '/');
      const jsonPayload = decodeURIComponent(
        atob(base64)
          .split('')
          .map(c => '%' + ('00' + c.charCodeAt(0).toString(16)).slice(-2))
          .join('')
      );
      
      return JSON.parse(jsonPayload);
    } catch (error) {
      console.error('JWT parsing failed:', error);
      return null;
    }
  }

  // 获取用户名
  static getUsername(token) {
    const payload = this.parseToken(token);
    return payload?.sub || payload?.username || null;
  }

  // 获取用户角色
  static getUserRole(token) {
    const payload = this.parseToken(token);
    return payload?.role || null;
  }

  // 获取过期时间戳(毫秒)
  static getExpirationTimestamp(token) {
    const payload = this.parseToken(token);
    return payload?.exp ? payload.exp * 1000 : null;
  }

  // 检查是否过期
  static isTokenExpired(token) {
    const expTimestamp = this.getExpirationTimestamp(token);
    if (!expTimestamp) return true;
    return Date.now() >= expTimestamp;
  }

  // 获取签发时间(毫秒)
  static getIssuedAtTimestamp(token) {
    const payload = this.parseToken(token);
    return payload?.iat ? payload.iat * 1000 : null;
  }

  // 获取所有声明
  static getClaims(token) {
    return this.parseToken(token) || {};
  }
}

export default TokenUtil;