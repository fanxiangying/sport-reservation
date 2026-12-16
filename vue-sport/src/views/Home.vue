<template>
  <div class="home">
    <!-- 顶部欢迎卡 -->
    <el-card class="welcome" shadow="never">
      <div class="welcome-row">
        <div>
          <div class="welcome-title">欢迎进入体育场馆预约系统</div>
        </div>
        <el-button type="primary" plain @click="goMainAction">
          {{ '立即预约' }}
        </el-button>
      </div>
    </el-card>

    <!-- 功能入口卡片 -->
    <el-row :gutter="16" style="margin-top: 16px;">
      <!-- 用户端入口 -->
      <template v-if="!isAdmin">
        <el-col :span="8">
          <el-card class="entry entry-compact" shadow="hover" @click.native="go('/main/book')">
            <div class="entry-top">
              <div class="entry-left">
                <i class="el-icon-date entry-icon"></i>
                <div>
                  <div class="entry-title">去预约</div>
                  <div class="entry-desc-one">选择场馆/场地/日期</div>
                </div>
              </div>
              <el-button type="primary" size="mini" plain>进入</el-button>
            </div>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card class="entry entry-compact" shadow="hover" @click.native="go('/main/my-reservation')">
            <div class="entry-top">
              <div class="entry-left">
                <i class="el-icon-document entry-icon"></i>
                <div>
                  <div class="entry-title">我的预约</div>
                  <div class="entry-desc-one">查看/筛选/详情</div>
                </div>
              </div>
              <el-button type="primary" size="mini" plain>进入</el-button>
            </div>
          </el-card>
        </el-col>

        <el-col :span="8">
          <el-card class="entry entry-compact" shadow="hover" @click.native="go('/main/profile')">
            <div class="entry-top">
              <div class="entry-left">
                <i class="el-icon-user entry-icon"></i>
                <div>
                  <div class="entry-title">个人中心</div>
                  <div class="entry-desc-one">头像/昵称/密码</div>
                </div>
              </div>
              <el-button type="primary" size="mini" plain>进入</el-button>
            </div>
          </el-card>
        </el-col>
      </template>
    </el-row>

    <!-- 场馆口碑 -->
    <el-card shadow="never" class="card venue-review-card" style="margin-top:16px;" v-if="!isAdmin">
      <div class="header-row">
        <div>
          <div class="title">口碑场馆</div>
          <div class="sub">来自用户评价的平均评分与评价数</div>
        </div>
        <el-button size="mini" @click="fetchVenueRatings" :loading="venueLoading">刷新</el-button>
      </div>

      <el-row :gutter="16" style="margin-top:12px;">
        <el-col :span="6" v-for="v in venueRatings" :key="v.venueId">
          <el-card shadow="hover" class="venue-review-item venue-card" @click.native="goVenue(v)">
            <!-- 封面图 -->
            <div class="venue-cover">
              <el-image class="venue-cover-img" :src="resolveImg(v.coverUrl)" fit="cover"
                :preview-src-list="[resolveImg(v.coverUrl || v.imageUrl || v.imgUrl)]">
                <div slot="error" class="venue-cover-fallback">
                  暂无图片
                </div>
              </el-image>
            </div>

            <!-- 信息区 -->
            <div class="venue-info">
              <div class="venue-name">{{ v.venueName }}</div>
              <div class="venue-addr">{{ v.address || '-' }}</div>

              <div class="venue-bottom">
                <el-rate :value="Number(v.avgRating || 0)" disabled show-score></el-rate>
                <div class="venue-count">{{ v.reviewCount || 0 }}条</div>
              </div>
            </div>
          </el-card>

        </el-col>
      </el-row>

      <div style="margin-top:12px; text-align:right;">
        <el-pagination background layout="prev, pager, next" :current-page="venueQuery.currentPage"
          :page-size="venueQuery.pageSize" :total="venueTotal" @current-change="onVenuePageChange" />
      </div>
    </el-card>
    <!-- 底部说明 -->
    <el-card class="footer" shadow="never" style="margin-top:16px;">
      <div class="footer-text">
        预约状态码：0待支付 / 1已预约 / 2已完成 / 3已取消 / 4已过期；并发一致性以 s_slot 锁为准（锁定/解锁闭环）。
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'Home',
  data() {
    return {
      venueLoading: false,
      venueRatings: [],
      venueTotal: 0,
      venueQuery: {
        currentPage: 1,
        pageSize: 4
      },
      statLoading: false,
      stat: {
        unpaid: 0,
        booked: 0,
        finished: 0,
        systemOk: true
      }
    }
  },
  computed: {
    isAdmin() {
      return !!localStorage.getItem('admin')
    },
    userId() {
      try {
        const u = JSON.parse(localStorage.getItem('user') || 'null')
        return u && u.id ? u.id : null
      } catch (e) {
        return null
      }
    }
  },
  created() {
    if (!this.isAdmin) {
      this.fetchUserStats()
      this.fetchVenueRatings()
    }
  },
  methods: {
    resolveImg(url) {
      if (!url) return ''
      if (url.startsWith('http')) return url
      return 'http://127.0.0.1:7070' + url
    },
    async fetchVenueRatings() {
      this.venueLoading = true
      try {
        const res = await this.$axios.get('/review/venueSummary', {
          params: {
            currentPage: this.venueQuery.currentPage,
            pageSize: this.venueQuery.pageSize
          }
        })
        const body = res.data
        if (body && body.code === 1) {
          const data = body.data || {}
          this.venueRatings = Array.isArray(data.list) ? data.list : []
          this.venueTotal = Number(data.total || 0)
        } else {
          this.$message.error(body.msg || '加载场馆评分失败')
        }
      } catch (e) {
        this.$message.error('加载场馆评分失败：网络异常')
      } finally {
        this.venueLoading = false
      }
    },
    onVenuePageChange(p) {
      this.venueQuery.currentPage = p
      this.fetchVenueRatings()
    },
    goVenue(v) {
      this.$router.push({
        path: '/main/review',
        query: {
          venueId: v.venueId,
          venueName: v.venueName,
          coverUrl: v.coverUrl
        }
      })
    },
    go(path) {
      this.$router.push(path)
    },
    goMainAction() {
      this.go(this.isAdmin ? '/main/admin-reservation' : '/main/book')
    },

    async fetchCountByStatus(status) {
      // 只取 total：pageSize=1
      // 注意：这里的 URL 你按你实际 Controller 改
      const res = await this.$axios.get('/reservation/myPage', {
        params: {
          userId: this.userId,
          status,
          currentPage: 1,
          pageSize: 1
        }
      })
      const body = res.data
      if (!body || body.code !== 1) {
        throw new Error(body && body.msg ? body.msg : '请求失败')
      }
      const data = body.data || {}
      return Number(data.total || 0)
    },

    async fetchUserStats() {
      if (!this.userId) {
        // 没登录就不拉
        this.stat.systemOk = false
        return
      }
      this.statLoading = true
      this.stat.systemOk = true
      try {
        const [unpaid, booked, finished] = await Promise.all([
          this.fetchCountByStatus(0),
          this.fetchCountByStatus(1),
          this.fetchCountByStatus(2)
        ])
        this.stat.unpaid = unpaid
        this.stat.booked = booked
        this.stat.finished = finished
      } catch (e) {
        // 任一失败，系统状态显示异常
        this.stat.systemOk = false
        // 你也可以提示一下
        // this.$message.error(e.message || '加载统计失败')
      } finally {
        this.statLoading = false
      }
    }
  }
}
</script>


<style scoped>
.welcome {
  border-radius: 8px;
}

.welcome-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.welcome-title {
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}

.welcome-sub {
  margin-top: 6px;
  color: #909399;
  font-size: 13px;
}

.stat {
  border-radius: 8px;
  text-align: center;
}

.stat-num {
  font-size: 20px;
  font-weight: 700;
  color: #303133;
  line-height: 30px;
}

.stat-label {
  margin-top: 6px;
  font-size: 12px;
  color: #909399;
}

.entry {
  border-radius: 10px;
  cursor: pointer;
  min-height: 150px;
}

.entry-title {
  font-size: 15px;
  font-weight: 700;
  color: #303133;
}

.entry-desc {
  margin-top: 8px;
  color: #606266;
  font-size: 13px;
  line-height: 18px;
}

.entry-action {
  margin-top: 12px;
}

.footer-text {
  font-size: 12px;
  color: #909399;
}

/* 入口卡片：精简版 */
.entry-compact {
  min-height: 92px;
  padding: 6px 2px;
}

.entry-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.entry-left {
  display: flex;
  align-items: center;
}

.entry-icon {
  font-size: 22px;
  color: #409EFF;
  margin-right: 10px;
}

.entry-desc-one {
  margin-top: 4px;
  color: #909399;
  font-size: 12px;
}

.venue-review-card {
  border-radius: 10px;
}

/* 场馆单卡 hover 细节增强 */
.venue-review-item {
  transition: all 0.2s ease;
  background-color: #fff;
}

.venue-review-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 18px rgba(0, 0, 0, 0.08);
}

/* 场馆名称（增强但不覆盖 inline） */
.venue-review-item>div:first-child {
  line-height: 20px;
}

/* 地址行 */
.venue-review-item>div:nth-child(2) {
  line-height: 16px;
}

/* 评分区域 */
.venue-review-item .el-rate {
  font-size: 14px;
}

/* 评价数量 */
.venue-review-item .el-rate+div {
  white-space: nowrap;
}

/* 分页区域统一对齐 */
.venue-review-card .el-pagination {
  padding-top: 6px;
}

.venue-review-card .header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.venue-review-card .title {
  font-size: 15px;
  font-weight: 700;
  color: #303133;
  line-height: 22px;
}

.venue-review-card .sub {
  margin-top: 4px;
  font-size: 12px;
  color: #909399;
  line-height: 16px;
}

/* 让“刷新”按钮在视觉上更弱一点 */
.venue-review-card .el-button {
  color: #606266;
}

/* 场馆卡片布局：封面图 + 信息 */
.venue-card {
  border-radius: 10px;
  cursor: pointer;
  padding: 0;
  /* 让封面贴边更好看 */
  overflow: hidden;
}

.venue-cover {
  width: 100%;
  height: 110px;
  background: #f5f7fa;
}

.venue-cover-img {
  width: 100%;
  height: 110px;
  display: block;
}

.venue-cover-fallback {
  width: 100%;
  height: 110px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 12px;
  background: #f5f7fa;
}

.venue-info {
  padding: 10px 12px 12px;
}

.venue-name {
  font-weight: 700;
  color: #303133;
  line-height: 20px;
}

.venue-addr {
  margin-top: 6px;
  color: #909399;
  font-size: 12px;
  line-height: 16px;
  min-height: 16px;
}

.venue-bottom {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.venue-count {
  color: #606266;
  font-size: 12px;
  white-space: nowrap;
}
</style>
