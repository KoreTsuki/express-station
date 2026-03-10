<template>
  <div id="userLayout">
    <a-layout style="min-height: 100vh">
      <a-layout-header class="header">
        <div class="logo">
          <img src="https://gw.alipayobjects.com/zos/rmsportal/KDpgvguMpGfqaHPjicRK.svg" alt="logo" />
          <span class="title">快递网点管理系统</span>
        </div>
      </a-layout-header>
      <a-layout-content class="content">
        <router-view />
      </a-layout-content>
      <a-layout-footer class="footer">
        Express Station Management System ©2026
      </a-layout-footer>
    </a-layout>
  </div>
</template>

<style scoped>
#userLayout {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #f0f2f5;
}

#userLayout .header {
  height: 64px;
  line-height: 64px;
  background: #fff;
  padding: 0 24px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

#userLayout .logo {
  display: flex;
  align-items: center;
  justify-content: center;
}

#userLayout .logo img {
  height: 32px;
  margin-right: 16px;
}

#userLayout .title {
  font-size: 20px;
  font-weight: bold;
  color: #333;
}

#userLayout .content {
  flex: 1;
  padding: 32px 0;
  display: flex;
  justify-content: center;
  align-items: center;
}

#userLayout .footer {
  padding: 16px;
  text-align: center;
  color: #999;
}
</style>