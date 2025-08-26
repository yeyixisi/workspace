export class MessageManager {
  /**
   * 创建自己发出的文本消息
   * @param {string} from - 通常为 'me'
   * @param {string} text - 消息内容
   * @returns {object}
   */
  static createTextMessage(from, text) {
    return {
      type: 'text',
      from: from,     // 'me'
      text: text,
      timestamp: Date.now()
    };
  }

  /**
   * 创建接收到的文本消息（用于显示来自好友的消息）
   * @param {string} fromUsername - 发送方用户名
   * @param {string} text - 消息内容
   * @returns {object}
   */
  static createReceivedMessage(fromUsername, text) {
    return {
      type: 'text',
      from: 'friend',      // 用于识别消息来源
      username: fromUsername,
      text: text,
      timestamp: Date.now()
    };
  }
}