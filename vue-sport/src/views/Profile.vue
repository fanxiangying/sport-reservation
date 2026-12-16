<template>
  <div class="profile-page">
    <!-- 顶部 -->
    <el-card shadow="never" class="card top-card">
      <div class="top">
        <div class="top-left">
          <div class="title">个人中心</div>
          <div class="sub">查看与维护个人资料</div>
        </div>
        <div class="top-right">
          <el-button type="primary" @click="openPwdDialog">修改密码</el-button>
        </div>
      </div>
    </el-card>

    <el-row :gutter="16" style="margin-top:16px;">
      <!-- 左：个人信息 -->
      <el-col :span="10">
        <el-card shadow="never" class="card">
          <div class="section-title">个人信息</div>

          <div class="profile-head">
            <el-avatar :size="92" :src="previewAvatar" icon="el-icon-user-solid"></el-avatar>

            <div class="head-info">
              <div class="name-row">
                <span class="nickname">{{ form.nickname || '未设置昵称' }}</span>
                <el-tag size="mini" type="success" v-if="form.status === 1">正常</el-tag>
                <el-tag size="mini" type="info" v-else>未知</el-tag>
              </div>
              <div class="meta">
                <div>账号：{{ form.account || '-' }}</div>
                <div>手机号：{{ form.phone || '-' }}</div>
              </div>

              <el-upload class="upload" action="" :http-request="doUploadAvatar" :show-file-list="false"
                :before-upload="beforeUpload">
                <el-button size="mini">更换头像</el-button>
              </el-upload>

              <div class="tip">支持 jpg/jpeg/png/gif，≤ 2MB</div>
            </div>
          </div>

          <el-divider />

          <div class="section-title">编辑资料</div>

          <el-form :model="editForm" label-width="90px">
            <el-form-item label="真实姓名">
              <el-input v-model="editForm.realName" placeholder="请输入真实姓名"></el-input>
            </el-form-item>

            <el-form-item label="昵称">
              <el-input v-model="editForm.nickname" placeholder="请输入昵称"></el-input>
            </el-form-item>

            <el-form-item>
              <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
              <el-button @click="resetEdit">重置</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <!-- 右：只展示，不编辑 -->
      <el-col :span="14">
        <el-card shadow="never" class="card">
          <div class="section-title">资料概览</div>

          <el-descriptions :column="2" border>
            <el-descriptions-item label="用户ID">{{ form.id }}</el-descriptions-item>
            <el-descriptions-item label="账号">{{ form.account }}</el-descriptions-item>
            <el-descriptions-item label="手机号">{{ form.phone }}</el-descriptions-item>
            <el-descriptions-item label="真实姓名">{{ form.realName || '-' }}</el-descriptions-item>
            <el-descriptions-item label="昵称">{{ form.nickname || '-' }}</el-descriptions-item>
            <el-descriptions-item label="头像路径">{{ form.avatarUrl || '-' }}</el-descriptions-item>
          </el-descriptions>

          <el-alert style="margin-top:12px;" type="info" show-icon title="提示"
            description="修改密码后建议重新登录（后续可做强制退出或刷新用户信息）。" />
        </el-card>
      </el-col>
    </el-row>

    <!-- 修改密码弹窗 -->
    <el-dialog title="修改密码" :visible.sync="pwdDialogVisible" width="460px" :close-on-click-modal="false">
      <el-form :model="pwdForm" label-width="90px">
        <el-form-item label="旧密码">
          <el-input v-model="pwdForm.oldPwd" show-password placeholder="请输入旧密码"></el-input>
        </el-form-item>
        <el-form-item label="新密码">
          <el-input v-model="pwdForm.newPwd" show-password placeholder="请输入新密码"></el-input>
        </el-form-item>
        <el-form-item label="确认新密码">
          <el-input v-model="pwdForm.confirmPwd" show-password placeholder="请再次输入新密码"></el-input>
        </el-form-item>
      </el-form>

      <span slot="footer">
        <el-button @click="pwdDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="savingPwd" @click="updatePwd">确认修改</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'Profile',
  data() {
    return {
      form: {
        id: null,
        account: '',
        phone: '',
        avatarUrl: '',
        realName: '',
        nickname: '',
        status: 1
      },
      editForm: {
        id: null,
        realName: '',
        nickname: '',
        avatarUrl: ''
      },
      previewAvatar: '',
      saving: false,
      // 弹窗
      pwdDialogVisible: false,
      pwdForm: {
        oldPwd: '',
        newPwd: '',
        confirmPwd: ''
      },
      savingPwd: false
    }
  },
  created() {
    this.initUser()
  },
  methods: {
    initUser() {
      const user = JSON.parse(localStorage.getItem('user') || 'null')
      if (!user || !user.id) {
        this.$message.error('请先登录')
        this.$router.push('/login')
        return
      }
      this.form.id = user.id
      this.form.account = user.account || ''
      this.form.phone = user.phone || ''
      this.form.realName = user.realName || ''
      this.form.nickname = user.nickname || ''
      this.form.avatarUrl = user.avatarUrl || ''
      this.form.status = user.status != null ? user.status : 1
      this.editForm.id = user.id
      this.editForm.realName = user.realName || ''
      this.editForm.nickname = user.nickname || ''
      this.editForm.avatarUrl = user.avatarUrl || ''
      this.previewAvatar = this.form.avatarUrl ? this.resolveImg(this.form.avatarUrl) : ''
    },

    resolveImg(url) {
      if (!url) return ''
      if (url.startsWith('http')) return url
      // 你已经确认 7070 可访问
      return 'http://127.0.0.1:7070' + url
    },

    resetEdit() {
      this.editForm.realName = this.form.realName
      this.editForm.nickname = this.form.nickname
      this.editForm.avatarUrl = this.form.avatarUrl
      this.previewAvatar = this.form.avatarUrl ? this.resolveImg(this.form.avatarUrl) : ''
    },

    beforeUpload(file) {
      const okType = ['image/jpeg', 'image/png', 'image/gif'].includes(file.type)
      const okSize = file.size / 1024 / 1024 <= 2
      if (!okType) this.$message.error('仅支持 jpg/jpeg/png/gif')
      if (!okSize) this.$message.error('头像不能超过 2MB')
      return okType && okSize
    },

    async doUploadAvatar(req) {
      const fd = new FormData()
      fd.append('file', req.file)
      try {
        const res = await this.$axios.post('/user/uploadAvatar', fd, {
          headers: { 'Content-Type': 'multipart/form-data' }
        })
        const body = res.data
        if (body && body.code === 1) {
          const avatarUrl = body.data && body.data.avatarUrl ? body.data.avatarUrl : ''
          this.editForm.avatarUrl = avatarUrl
          this.previewAvatar = this.resolveImg(avatarUrl)
          this.$message.success('上传成功')
        } else {
          this.$message.error(body.msg || '上传失败')
        }
      } catch (e) {
        this.$message.error('上传失败：网络异常')
      }
    },

    async saveProfile() {
      if (!this.editForm.id) {
        this.$message.error('用户id不能为空，请重新登录')
        return
      }
      if (!this.editForm.realName && !this.editForm.nickname && !this.editForm.avatarUrl) {
        this.$message.warning('请至少修改一项资料')
        return
      }

      this.saving = true
      try {
        const res = await this.$axios.post('/user/updateProfile', this.editForm)
        const body = res.data
        if (body && body.code === 1) {
          const newest = body.data || {}
          const old = JSON.parse(localStorage.getItem('user') || '{}')
          const merged = { ...old, ...newest }
          localStorage.setItem('user', JSON.stringify(merged))
          this.form.realName = merged.realName || ''
          this.form.nickname = merged.nickname || ''
          this.form.avatarUrl = merged.avatarUrl || ''
          this.previewAvatar = this.form.avatarUrl ? this.resolveImg(this.form.avatarUrl) : ''
          this.$message.success('保存成功')
          window.location.reload()
        } else {
          this.$message.error(body.msg || '保存失败')
        }
      } catch (e) {
        this.$message.error('保存失败：网络异常')
      } finally {
        this.saving = false
      }
    },

    openPwdDialog() {
      this.resetPwd()
      this.pwdDialogVisible = true
    },

    async updatePwd() {
      if (!this.form.id) {
        this.$message.error('请先登录')
        return
      }
      if (!this.pwdForm.oldPwd || !this.pwdForm.newPwd) {
        this.$message.warning('请输入旧密码和新密码')
        return
      }
      if (this.pwdForm.newPwd !== this.pwdForm.confirmPwd) {
        this.$message.error('两次新密码不一致')
        return
      }

      this.savingPwd = true
      try {
        const res = await this.$axios.get('/user/updatePwd', {
          params: {
            id: this.form.id,
            oldPwd: this.pwdForm.oldPwd,
            newPwd: this.pwdForm.newPwd
          }
        })
        const body = res.data
        if (body && body.code === 1) {
          this.$message.success('密码修改成功，请重新登录')
          // ✅ 清除登录信息
          localStorage.removeItem('user')
          localStorage.removeItem('token')
          // ✅ 跳转登录页
          this.$router.replace('/login')
          //this.pwdDialogVisible = false
          //this.resetPwd()
        } else {
          this.$message.error(body.msg || '修改失败')
        }
      } catch (e) {
        this.$message.error('修改失败：网络异常')
      } finally {
        this.savingPwd = false
      }
    },

    resetPwd() {
      this.pwdForm.oldPwd = ''
      this.pwdForm.newPwd = ''
      this.pwdForm.confirmPwd = ''
    }
  }
}
</script>

<style scoped>
.card {
  border-radius: 10px;
}

.top-card {
  padding-bottom: 2px;
}

.top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.title {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}

.sub {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
}

.section-title {
  font-size: 13px;
  font-weight: 700;
  color: #303133;
  margin-bottom: 12px;
}

.profile-head {
  display: flex;
  align-items: flex-start;
}

.head-info {
  margin-left: 14px;
  flex: 1;
}

.name-row {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nickname {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}

.meta {
  margin-top: 8px;
  color: #606266;
  font-size: 12px;
  line-height: 18px;
}

.tip {
  margin-top: 8px;
  color: #909399;
  font-size: 12px;
}
</style>
