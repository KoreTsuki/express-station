/**
 * 权限控制枚举
 * 严格对齐后端数据库的 roleType
 */
const ACCESS_ENUM = {
  NOT_LOGIN: -1, // 未登录
  CUSTOMER: 0,   // 客户
  COURIER: 1,    // 快递员
  ADMIN: 2,      // 管理员
};

export default ACCESS_ENUM;