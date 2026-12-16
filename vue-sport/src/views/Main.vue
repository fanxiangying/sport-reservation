<template>
  <el-container class="main-layout top-layout">
    <!-- 顶部导航 -->
    <el-header height="56px" class="topbar">
      <!-- 左侧：logo + 系统名 -->
      <div class="topbar-left">
        <div class="brand" @click="go('/main/home')">
          <span class="brand-title">体育场馆预约系统</span>
        </div>

        <!-- 横向菜单 -->
        <el-menu mode="horizontal" :default-active="activeMenu" class="top-menu" background-color="transparent"
          text-color="#303133" active-text-color="#409EFF" :router="true">
          <el-menu-item index="/main/home">
            <i class="el-icon-s-home"></i>
            <span slot="title">首页</span>
          </el-menu-item>

          <el-menu-item index="/main/book">
            <i class="el-icon-date"></i>
            <span slot="title">去预约</span>
          </el-menu-item>

          <el-menu-item index="/main/my-reservation">
            <i class="el-icon-document"></i>
            <span slot="title">我的预约</span>
          </el-menu-item>

          <el-menu-item index="/main/profile">
            <i class="el-icon-user"></i>
            <span slot="title">个人中心</span>
          </el-menu-item>
        </el-menu>
      </div>

      <!-- 右侧：页面标题 + 用户下拉 -->
      <div class="topbar-right">
        <el-dropdown @command="handleCommand">
          <span class="dropdown-trigger">
            <el-avatar :size="28" :src="displayAvatar" icon="el-icon-user-solid" class="avatar" />
            <span class="name">{{ displayName }}</span>
            <i class="el-icon-arrow-down el-icon--right"></i>
          </span>

          <el-dropdown-menu slot="dropdown">
            <el-dropdown-item command="profile">个人中心</el-dropdown-item>
            <el-dropdown-item command="logout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </el-dropdown>
      </div>
    </el-header>

    <!-- 主内容 -->
    <el-main class="content">
      <router-view></router-view>
    </el-main>
    <AiChatFloat />
  </el-container>
</template>


<script>
import AiChatFloat from '@/components/AiChatFloat.vue'
export default {
  components: {
    AiChatFloat
  },
  name: 'Main',
  computed: {
    // main 只做用户端：固定 false
    isAdmin() {
      return false
    },
    activeMenu() {
      return this.$route.path
    },
    displayName() {
      try {
        const u = JSON.parse(localStorage.getItem('user') || '{}')
        return u.nickname || u.realName || u.phone || '用户'
      } catch (e) {
        return '用户'
      }
    },
    displayAvatar() {
      try {
        const u = JSON.parse(localStorage.getItem('user') || '{}')
        const url = u.avatarUrl || ''
        if (!url) return ''
        return this.resolveImg(url)
      } catch (e) {
        return ''
      }
    },
    pageTitle() {
      const map = {
        '/main/home': '首页',
        '/main/book': '去预约',
        '/main/my-reservation': '我的预约',
        '/main/profile': '个人中心'
      }
      return map[this.$route.path] || '控制台'
    }
  },
  created() {
    if (this.$route.path === '/main') {
      this.$router.replace('/main/home')
    }
  },
  methods: {
    resolveImg(url) {
      if (!url) return ''
      if (url.startsWith('http')) return url
      return 'http://127.0.0.1:7070' + url
    },
    handleCommand(cmd) {
      if (cmd === 'logout') {
        localStorage.removeItem('user')
        localStorage.removeItem('token')
        this.$router.replace('/login')
      }
      if (cmd === 'profile') {
        this.$router.replace('/main/profile')
      }
    }
  }
}
</script>

<style scoped>
.main-layout {
  height: 100vh;
}

/* 顶部导航条 */
.topbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background: linear-gradient(90deg, hsla(281, 93%, 72%, 0.507), lch(62.33% 63.75 27.44 / 0.279));
  border-bottom: 1px solid #ebeef5;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.04);
  padding: 0 32px;
}

/* 左侧：品牌 + 菜单 */
.topbar-left {
  display: flex;
  align-items: center;
  gap: 24px;
  min-width: 0;
}

.brand {
  cursor: pointer;
  display: flex;
  align-items: center;
  padding-right: 16px;
  border-right: 1px solid #ebeef5;
}

.brand-title {
  font-size: 15px;
  font-weight: 700;
  color: #303133;
  white-space: nowrap;
}

/* 横向菜单 */
.top-menu {
  border-bottom: none !important;
}

/* 让 menu item 高度对齐 header */
::v-deep .top-menu .el-menu-item {
  padding: 0 32px;
  margin: 0 4px;
  height: 56px;
  line-height: 56px;
}

/* 右侧：标题 + 用户信息 */
.topbar-right {
  display: inline-flex;
  align-items: center;
  gap: 14px;
  flex: 0 0 auto;
}

.page-title {
  font-size: 14px;
  font-weight: 600;
  color: #606266;
  white-space: nowrap;
}

/* 用户下拉 */
.dropdown-trigger {
  cursor: pointer;
  color: #303133;
  display: inline-flex;
  align-items: center;
  gap: 8px;
}

.avatar {
  flex: 0 0 auto;
}

.name {
  max-width: 120px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

/* 内容区 */
.content {
  background: #f5f7fa;
  min-height: calc(100vh - 56px);
  overflow: auto;
  padding: 16px;
}
</style>
