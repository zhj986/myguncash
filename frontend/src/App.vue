<template>
  <div id="app">
    <el-container>
      <el-aside width="200px">
        <el-menu
          :default-active="activeMenu"
          router
          class="el-menu-vertical"
        >
          <el-menu-item index="/company">
            <el-icon><OfficeBuilding /></el-icon>
            <span>企业初始化</span>
          </el-menu-item>
          
          <el-sub-menu index="ledger">
            <template #title>
              <el-icon><Document /></el-icon>
              <span>总账会计</span>
            </template>
            <el-menu-item index="/accounts">会计科目</el-menu-item>
            <el-menu-item index="/journal-entries">做分录</el-menu-item>
            <el-menu-item index="/reports">会计报表</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="purchase">
            <template #title>
              <el-icon><ShoppingBag /></el-icon>
              <span>采购管理</span>
            </template>
            <el-menu-item index="/suppliers">供应商管理</el-menu-item>
            <el-menu-item index="/purchase-orders">订单管理</el-menu-item>
            <el-menu-item index="/jobs">项目管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="sales">
            <template #title>
              <el-icon><ShoppingCart /></el-icon>
              <span>销售管理</span>
            </template>
            <el-menu-item index="/customers">客户管理</el-menu-item>
            <el-menu-item index="/sales-invoices">销售单管理</el-menu-item>
          </el-sub-menu>

          <el-sub-menu index="expense">
            <template #title>
              <el-icon><Money /></el-icon>
              <span>员工费用</span>
            </template>
            <el-menu-item index="/employees">员工管理</el-menu-item>
            <el-menu-item index="/expenses">费用管理</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </el-aside>
      
      <el-main>
        <router-view />
      </el-main>
    </el-container>
  </div>
</template>

<script>
import { computed } from 'vue'
import { useRoute } from 'vue-router'

export default {
  name: 'App',
  setup() {
    const route = useRoute()
    const activeMenu = computed(() => route.path)
    
    return {
      activeMenu
    }
  }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  height: 100vh;
}

.el-container {
  height: 100%;
}

.el-aside {
  background-color: #304156;
}

.el-menu {
  border-right: none;
}

.el-menu-vertical {
  height: 100%;
}
</style>

