import ACCESS_ENUM from "@/access/accessEnum";

const checkAccess = (
  loginUser: any,
  needAccess: number = ACCESS_ENUM.NOT_LOGIN
) => {
  const loginUserAccess = loginUser?.roleType ?? ACCESS_ENUM.NOT_LOGIN;

  if (needAccess === ACCESS_ENUM.NOT_LOGIN) {
    return true;
  }

  if (needAccess === ACCESS_ENUM.CUSTOMER) {
    return loginUserAccess !== ACCESS_ENUM.NOT_LOGIN;
  }

  if (needAccess === ACCESS_ENUM.COURIER) {
    return (
      loginUserAccess === ACCESS_ENUM.COURIER ||
      loginUserAccess === ACCESS_ENUM.ADMIN
    );
  }

  if (needAccess === ACCESS_ENUM.ADMIN) {
    return loginUserAccess === ACCESS_ENUM.ADMIN;
  }

  return true;
};

export default checkAccess;
