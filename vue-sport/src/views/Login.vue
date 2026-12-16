<template>
    <div class="login-container">
        <div class="login-box">
            <h2 class="title">体育场所预约系统</h2>
            <el-tabs v-model="activeRole" @tab-click="handleTabClick" stretch>
                <el-tab-pane label="用户登录" name="user"></el-tab-pane>
                <el-tab-pane label="管理员登录" name="admin"></el-tab-pane>
            </el-tabs>
            <el-form>
                <el-form-item>
                    <el-input v-model="account" :placeholder="activeRole === 'user' ? '手机号/账号' : '请输入账号'"
                        prefix-icon="el-icon-user"></el-input>
                </el-form-item>
                <el-form-item>
                    <el-input v-model="password" placeholder="请输入密码" type="password"
                        prefix-icon="el-icon-lock"></el-input>
                </el-form-item>
                <el-form-item v-if="activeRole == 'user'">
                    <el-row :gutter="10">
                        <el-col :span="14">
                            <el-input v-model="code" placeholder="验证码"></el-input>
                        </el-col>
                        <el-col :span="10">
                            <img :src="codeUrl" @click="refreshCode"
                                style="cursor:pointer; width:100%; height:40px; border-radius:4px;" />
                        </el-col>
                    </el-row>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" style="width: 100%;" @click="loginBtn">
                        登录
                    </el-button>
                </el-form-item>
                <el-form-item style="text-align: center; margin-bottom: 0;" v-if="activeRole == 'user'">
                    <div style="font-size: 13px; color: #999;">
                        还没有账号？
                        <el-link type="primary" :underline="false" @click="$router.push('/enroll')"
                            style="font-size: 13px; vertical-align: baseline;">
                            立即注册
                        </el-link>
                    </div>
                </el-form-item>
            </el-form>
        </div>
    </div>
</template>

<script>
export default {
    data() {
        return {
            account: null,
            password: null,
            activeRole: 'user',
            code: '',
            codeUrl: '/api/user/getCode'
        }
    },
    methods: {
        refreshCode() {
            this.codeUrl = '/api/user/getCode?t=' + new Date().getTime();
        },
        handleTabClick() {
            this.refreshCode(); // 切换角色时刷新验证码
        },
        loginBtn() {
  const url = this.activeRole === 'user'
    ? '/user/login'
    : '/admin/login'

  const params =
    this.activeRole === 'user'
      ? {
          loginKey: this.account,   // 用户：账号或手机号
          pwd: this.password,
          code: this.code
        }
      : {
          account: this.account,    // 管理员：账号
          pwd: this.password
        }

  this.$axios.get(url, { params }).then(res => {
    if (res.data.code === 1) {
      this.$message.success('登录成功')
      if (this.activeRole === 'user') {
        localStorage.setItem('user', JSON.stringify(res.data.data))
        localStorage.removeItem('admin')
        this.$router.push('/main')
      } else {
        localStorage.setItem('admin', JSON.stringify(res.data.data))
        localStorage.removeItem('user')
        this.$router.push('/admin')
      }
    } else {
      this.$message.error(res.data.msg || '登录失败')
      if (this.activeRole === 'user') this.refreshCode()
    }
  })
}

    }
}
</script>

<style scoped>
.login-container {
    height: 100vh;
    background-color: #f5f7fa;
    display: flex;
    justify-content: center;
    align-items: center;
    background-image: url('@/assets/sport.jpg');
    background-size: cover;
    /* 铺满 */
    background-position: center;
    /* 居中 */
    background-repeat: no-repeat;
}

.login-box {
    width: 360px;
    padding: 30px 40px;
    background-color: #fff;
    border-radius: 6px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
} 
.title {
    text-align: center;
    margin-bottom: 30px;
    color: #333;
}
</style>