/**
 * 时间日期工具类
 */

/**
 * 格式化时间为 YYYY-MM-DD HH:mm:ss
 * @param dateStr 时间字符串或 Date 对象
 */
export const formatDateTime = (dateStr: string | Date | number) => {
  if (!dateStr) return '--';
  const date = new Date(dateStr);
  if (isNaN(date.getTime())) return '--';
  
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  const h = String(date.getHours()).padStart(2, '0');
  const min = String(date.getMinutes()).padStart(2, '0');
  const s = String(date.getSeconds()).padStart(2, '0');
  return `${y}-${m}-${d} ${h}:${min}:${s}`;
};

/**
 * 格式化时间为 YYYY-MM-DD
 * @param dateStr 时间字符串或 Date 对象
 */
export const formatDate = (dateStr: string | Date | number) => {
  if (!dateStr) return '--';
  const date = new Date(dateStr);
  if (isNaN(date.getTime())) return '--';
  
  const y = date.getFullYear();
  const m = String(date.getMonth() + 1).padStart(2, '0');
  const d = String(date.getDate()).padStart(2, '0');
  return `${y}-${m}-${d}`;
};
