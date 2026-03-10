<template>
  <div id="app">
    <template v-if="route.path.startsWith('/user')">
      <router-view />
    </template>
    <template v-else>
      <BasicLayout />
    </template>
  </div>
</template>
<script lang="ts" setup>

import BasicLayout from "@/layout/BasicLayout.vue";

import { useRoute } from "vue-router";

import { onMounted } from "vue";

/**
 * 全局初始化函数，全局单次调用的代码可以写到这里
 */
const doInit = () => {
  console.log("hello");
};

onMounted(() => {
  doInit();
});

const route = useRoute();
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
}
</style>
