function formatDate(dateString) {
    if (!dateString) return '未知时间';  // 处理空值
    
    const date = new Date(dateString);
    if (isNaN(date.getTime())) {  // 检查是否有效日期
        console.error('无效的日期格式:', dateString);
        return '无效时间';
    }
    
    return `${date.getMonth()+1}月${date.getDate()}日 ${date.getHours()}:${date.getMinutes().toString().padStart(2, '0')}`;
}
export { formatDate };