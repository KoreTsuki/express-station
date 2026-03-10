<template>
  <a-menu
    :default-selected-keys="selectedKeys"
    :selected-keys="selectedKeys"
    mode="inline"
    @menu-item-click="handleMenuClick"
  >
    <template v-for="route in menuRoutes" :key="route.path">
      <template v-if="route.children && route.children.length > 0">
        <a-sub-menu :key="route.path">
          <template #title>{{ route.name }}</template>
          <a-menu-item
            v-for="child in route.children"
            :key="route.path + '/' + child.path"
          >
            {{ child.name }}
          </a-menu-item>
        </a-sub-menu>
      </template>
      <template v-else>
        <a-menu-item :key="route.path">
          {{ route.name }}
        </a-menu-item>
      </template>
    </template>
  </a-menu>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from "vue";
import { useRouter } from "vue-router";
import { routes } from "@/router/routes";

const router = useRouter();

const selectedKeys = ref<string[]>(["/"]);

const menuRoutes = computed(() => {
  return routes.filter((route) => {
    return !route.meta?.hideInMenu;
  });
});

const handleMenuClick = (key: string) => {
  router.push(key);
};

router.afterEach((to) => {
  selectedKeys.value = [to.path];
});

onMounted(() => {
  selectedKeys.value = [router.currentRoute.value.path];
});
</script>

<style scoped></style>
