<template>
  <div class="venue-review-page two-col">
    <!-- 左侧：封面 + 基本信息 -->
    <div class="left">
      <div class="left-sticky">
        <div class="left-top">
          <el-button size="mini" icon="el-icon-arrow-left" @click="goBack" plain>返回</el-button>
        </div>

        <div class="venue-name">{{ venueName || ('venueId=' + venueId) }}</div>

        <el-image v-if="coverUrl" class="venue-cover-img" :src="resolveImg(coverUrl)" fit="cover">
          <div slot="error" class="venue-cover-fallback">暂无图片</div>
        </el-image>
        <div v-else class="venue-cover-fallback">暂无图片</div>
      </div>
    </div>

    <!-- 右侧：评价列表 -->
    <div class="right">
      <el-card shadow="never" class="card">
        <el-form :inline="true" size="small">
          <el-form-item label="排序">
            <el-select v-model="query.sort" style="width:160px" @change="onFilterChange">
              <el-option label="最新" value="timeDesc" />
              <el-option label="最早" value="timeAsc" />
              <el-option label="评分高→低" value="ratingDesc" />
              <el-option label="评分低→高" value="ratingAsc" />
            </el-select>
          </el-form-item>
          <el-form-item label="每页">
            <el-select v-model="query.pageSize" style="width:120px" @change="onFilterChange">
              <el-option :label="5" :value="5" />
              <el-option :label="10" :value="10" />
              <el-option :label="20" :value="20" />
            </el-select>
          </el-form-item>
        </el-form>

        <el-empty v-if="!loading && list.length === 0" description="暂无评价" />

        <div v-for="r in list" :key="r.id" class="review-item">
          <div class="review-top">
            <div class="review-user">
              <el-avatar :size="32" :src="resolveImg(r.avatarUrl) || defaultAvatar"></el-avatar>
              <div class="review-user-meta">
                <div class="nickname">{{ r.nickname || ('用户' + r.userId) }}</div>
                <div class="time">{{ r.createTime }}</div>
              </div>
            </div>
            <el-rate :value="Number(r.rating || 0)" disabled></el-rate>
          </div>

          <div class="content">{{ r.content || '（用户未填写评价内容）' }}</div>
        </div>

        <div class="pager">
          <el-pagination background layout="total, prev, pager, next, jumper" :total="total"
            :current-page="query.currentPage" :page-size="query.pageSize" @current-change="onPageChange" />
        </div>
      </el-card>
    </div>
  </div>
</template>


<script>
export default {
  name: 'VenueReview',
  data() {
    return {
      defaultAvatar: 'https://cube.elemecdn.com/3/7c/3ea6beec64369c2642b92c6726f1epng.png',
      loading: false,
      list: [],
      total: 0,
      query: {
        currentPage: 1,
        pageSize: 10,
        sort: 'timeDesc'
      }
    }
  },
  computed: {
    venueId() {
      return this.$route.query.venueId
    },
    venueName() {
      return this.$route.query.venueName
    },
    coverUrl() {
      return this.$route.query.coverUrl
    }
  },
  created() {
    this.fetchList()
  },
  methods: {
    goBack() {
      this.$router.back()
    },
    resolveImg(url) {
      if (!url) return ''
      if (url.startsWith('http')) return url
      return 'http://127.0.0.1:7070' + url
    },
    async fetchList() {
      if (!this.venueId) return this.$message.error('缺少 venueId')
      this.loading = true
      try {
        const res = await this.$axios.get('/review/page', {
          params: {
            venueId: this.venueId,
            currentPage: this.query.currentPage,
            pageSize: this.query.pageSize,
            sort: this.query.sort
          }
        })
        const body = res.data
        if (body && body.code === 1) {
          const data = body.data || {}
          this.total = Number(data.total || 0)
          this.list = Array.isArray(data.list) ? data.list : []
        } else {
          this.$message.error(body.msg || '加载失败')
        }
      } catch (e) {
        this.$message.error('加载失败：网络异常')
      } finally {
        this.loading = false
      }
    },
    onFilterChange() {
      this.query.currentPage = 1
      this.fetchList()
    },
    onPageChange(p) {
      this.query.currentPage = p
      this.fetchList()
    }
  }
}
</script>

<style scoped>
.card {
  border-radius: 10px;
}

.header-row {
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

.review-item {
  border: 1px solid #ebeef5;
  border-radius: 10px;
  padding: 12px;
  margin-top: 12px;
}

.review-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.review-user {
  display: flex;
  align-items: center;
}

.review-user-meta {
  margin-left: 10px;
}

.nickname {
  font-weight: 700;
  color: #303133;
  line-height: 18px;
}

.time {
  margin-top: 3px;
  font-size: 12px;
  color: #909399;
}

.content {
  margin-top: 10px;
  font-size: 13px;
  color: #606266;
  line-height: 18px;
  white-space: pre-wrap;
}

.pager {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}

.header-left {
  display: flex;
  align-items: center;
}

.title-box {
  margin-left: 12px;
}

.venue-cover-img {
  width: 100%;
  aspect-ratio: 5 / 2;
  /* ⭐ 关键：比 16:9 矮 */
  border-radius: 12px;
  margin-top: 12px;
  overflow: hidden;
}

.venue-cover-fallback {
  width: 100%;
  aspect-ratio: 5 / 2;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #909399;
  font-size: 12px;
  border-radius: 12px;
}

.header-card {
  position: sticky;
  top: 0;
  z-index: 10;
  background: #fff;
}
.two-col {
  display: flex;
  gap: 50px; /* 稍微加一点间距 */
  align-items: flex-start;
  margin-left: 130px;
  justify-content: center;
}

/* 左侧宽度固定一些 */
.left {
  width: 400px;
  flex: 0 0 400px;
}

.right {
  flex: 1;
  min-width: 0;
  display: flex;
  justify-content: flex-start;   /* 或 center */
}

.right .card {
  width: 860px;      /* 你想多窄就写多少 */
  max-width: 100%;
}

/* 左侧内容吸顶（在当前滚动容器内） */
.left-sticky {
  position: sticky;
  top: 12px; /* 你也可以调成 0/8/16 */
}

/* 左侧顶部按钮行 */
.left-top {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.venue-name {
  margin-top: 10px;
  font-size: 16px;
  font-weight: 700;
  color: #303133;
}

/* 左侧封面图 */
.venue-cover-img,
.venue-cover-fallback {
  margin-top: 12px;
  width: 100%;
  aspect-ratio: 5 / 4; /* 左侧用更“方”的比例更协调 */
  border-radius: 12px;
  overflow: hidden;
}

.venue-cover-fallback {
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f5f7fa;
  color: #909399;
  font-size: 12px;
}
</style>
