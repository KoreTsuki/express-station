import ACCESS_ENUM from "@/access/accessEnum";

/**
 * 检查权限（判断当前登录用户是否具有某个权限）
 * @param loginUser 当前登录用户 (Vuex 中的 user 对象)
 * @param needAccess 页面需要的权限 (路由 meta.access 配置)
 * @return boolean 有无权限
 */
const checkAccess = (loginUser: any, needAccess: number = ACCESS_ENUM.NOT_LOGIN) => {
  // 获取当前用户的权限角色，如果为 null/undefined 则视为未登录
  const loginUserAccess = loginUser?.roleType ?? ACCESS_ENUM.NOT_LOGIN;

  // 1. 页面不需要任何权限，直接放行
  if (needAccess === ACCESS_ENUM.NOT_LOGIN) {
    return true;
  }

  // 2. 页面需要【客户】权限（即只要登录了就能进）
  if (needAccess === ACCESS_ENUM.CUSTOMER) {
    if (loginUserAccess === ACCESS_ENUM.NOT_LOGIN) {
      return false;
    }
  }

  // 3. 页面需要【快递员】权限（快递员和管理员均可访问）
  if (needAccess === ACCESS_ENUM.COURIER) {
    if (loginUserAccess !== ACCESS_ENUM.COURIER && loginUserAccess !== ACCESS_ENUM.ADMIN) {
      return false;
    }
  }

  // 4. 页面需要【管理员】权限（仅限管理员访问）
  if (needAccess === ACCESS_ENUM.ADMIN) {
    if (loginUserAccess !== ACCESS_ENUM.ADMIN) {
      return false;
    }
  }

  return true;
};

export default checkAccess;