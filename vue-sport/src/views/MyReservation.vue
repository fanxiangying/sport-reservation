<template>
  <div class="my-reservation-page">
    <el-card shadow="never" class="card">
      <div class="header-row">
        <div>
          <div class="title">我的预约</div>
          <div class="sub">按状态筛选、分页查看、查看详情、支持取消（开始前60分钟）</div>
        </div>
        <el-button size="mini" @click="fetchList" :loading="loading">刷新</el-button>
      </div>
    </el-card>
    <el-card shadow="never" class="card" style="margin-top:16px;">
      <!-- 筛选区 -->
      <el-form :inline="true" size="small" class="filter-form">
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width:160px" @change="onFilterChange">
            <el-option label="待支付" :value="0" />
            <el-option label="已预约" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
            <el-option label="已过期" :value="4" />
          </el-select>
        </el-form-item>
        <el-form-item label="每页">
          <el-select v-model="query.pageSize" style="width:120px" @change="onFilterChange">
            <el-option :label="10" :value="10" />
            <el-option :label="20" :value="20" />
            <el-option :label="30" :value="30" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="fetchList" :loading="loading">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
      <!-- 表格区 -->
      <el-table :data="list" border stripe v-loading="loading" element-loading-text="加载中..." style="width:100%;">
        <el-table-column prop="reservationNo" label="预约单号" min-width="180" />
        <el-table-column prop="venueName" label="场馆" min-width="140" />
        <el-table-column prop="courtName" label="场地" min-width="140" />
        <el-table-column prop="slotDate" label="预约日期" width="110" />
        <el-table-column label="状态" width="110">
          <template slot-scope="scope">
            <el-tag :type="statusTag(scope.row.status).type" size="mini">
              {{ statusTag(scope.row.status).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="220" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="mini" @click="openDetail(scope.row)">详情</el-button>
            <el-button v-if="canCancel(scope.row)" type="text" size="mini" style="color:#F56C6C;"
              @click="confirmCancel(scope.row)">取消</el-button>
            <el-button v-if="scope.row.status === 0" type="text" size="mini" @click="goPay(scope.row)">去支付</el-button>
            <el-button v-if="scope.row.status === 1 && !scope.row.reviewed" type="warning" size="mini"
              @click="openReviewDialog(scope.row)">
              去评价
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <!-- 分页 -->
      <div class="pager">
        <el-pagination background layout="total, prev, pager, next, jumper" :total="total"
          :current-page="query.currentPage" :page-size="query.pageSize" @current-change="onPageChange" />
      </div>
    </el-card>
    <!-- 详情弹窗 -->
    <el-dialog title="预约详情" :visible.sync="detailVisible" width="720px">
      <div v-if="detailLoading" style="padding:20px;">
        <el-skeleton :rows="6" animated />
      </div>
      <div v-else>
        <el-descriptions :column="2" border>
          <el-descriptions-item label="预约ID">{{ detail.id }}</el-descriptions-item>
          <el-descriptions-item label="预约单号">{{ detail.reservationNo }}</el-descriptions-item>
          <el-descriptions-item label="场馆">{{ detail.venueName }}</el-descriptions-item>
          <el-descriptions-item label="地址">{{ detail.venueAddress }}</el-descriptions-item>
          <el-descriptions-item label="场地">{{ detail.courtName }}</el-descriptions-item>
          <el-descriptions-item label="预约日期">{{ detail.slotDate }}</el-descriptions-item>
          <el-descriptions-item label="状态">
            <el-tag :type="statusTag(detail.status).type" size="mini">
              {{ statusTag(detail.status).text }}
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
        <div style="margin-top:12px;font-weight:700;">时间段</div>
        <el-table :data="detail.slotList || []" border size="mini" style="margin-top:8px;">
          <el-table-column prop="startTime" label="开始" width="120" />
          <el-table-column prop="endTime" label="结束" width="120" />
          <el-table-column prop="price" label="价格" width="120" />
          <el-table-column prop="status" label="slot状态" width="120" />
        </el-table>
      </div>
      <span slot="footer">
        <el-button @click="detailVisible = false">关闭</el-button>
      </span>
    </el-dialog>
    <!--提交评价弹窗-->
    <el-dialog title="提交评价" :visible.sync="reviewDialogVisible" width="520px" append-to-body>
      <el-form :model="reviewForm" label-width="90px">
        <el-form-item label="评分">
          <el-rate v-model="reviewForm.rating" show-score></el-rate>
        </el-form-item>

        <el-form-item label="评价内容">
          <el-input type="textarea" :rows="4" maxlength="500" show-word-limit v-model="reviewForm.content"
            placeholder="请填写评价（可选）" />
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="reviewDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="reviewSubmitting" @click="submitReview">
          提交
        </el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  name: 'MyReservation',
  data() {
    return {
      reviewDialogVisible: false,
      reviewSubmitting: false,
      currentReservationRow: null,
      //评价表单
      reviewForm: {
        reservationId: null,
        userId: null,   // 可不传，由后端从 session/登录态取更安全；你当前项目很多接口是传 userId 的，所以我也给上
        venueId: null,
        courtId: null,
        rating: 5,
        content: ''
      },
      userId: null,
      query: {
        status: null,
        currentPage: 1,
        pageSize: 10
      },
      loading: false,
      list: [],
      total: 0,
      detailVisible: false,
      detailLoading: false,
      detail: {}
    }
  },
  created() {
    this.initUser()
    this.fetchList()
  },
  methods: {
    initUser() {
      try {
        const user = JSON.parse(localStorage.getItem('user') || 'null')
        this.userId = user && user.id ? user.id : null
      } catch (e) {
        this.userId = null
      }
      if (!this.userId) {
        this.$message.warning('未获取到用户信息，请重新登录')
      }
    },
    statusTag(status) {
      // 0待支付/1已预约/2已完成/3已取消/4已过期
      if (status === 0) return { text: '待支付', type: 'warning' }
      if (status === 1) return { text: '已预约', type: 'success' }
      if (status === 2) return { text: '已完成', type: 'primary' }
      if (status === 3) return { text: '已取消', type: 'danger' }
      if (status === 4) return { text: '已过期', type: 'info' }
      return { text: '未知', type: 'info' }
    },
    canCancel(row) {
      // 你后端 cancel 允许 status in (0,1)，但前端只做显示层控制，最终由后端校验 minutes 规则
      return row && (row.status === 0 || row.status === 1)
    },
    async fetchList() {
      if (!this.userId) return
      this.loading = true
      try {
        const params = {
          userId: this.userId,
          status: this.query.status,
          currentPage: this.query.currentPage,
          pageSize: this.query.pageSize
        }
        const res = await this.$axios.get('/reservation/myPage', { params })
        const body = res.data
        if (body && body.code === 1) {
          // 方案A：只用 data.total 和 data.list
          const data = body.data || {}
          this.total = data.total || 0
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
    onPageChange(page) {
      this.query.currentPage = page
      this.fetchList()
    },
    reset() {
      this.query.status = null
      this.query.currentPage = 1
      this.query.pageSize = 10
      this.fetchList()
    },
    async openDetail(row) {
      if (!row || !row.id) return
      this.detailVisible = true
      this.detailLoading = true
      this.detail = {}
      try {
        const res = await this.$axios.get('/reservation/detail', {
          params: { id: row.id, userId: this.userId }
        })
        const body = res.data
        if (body && body.code === 1) {
          this.detail = body.data || {}
        } else {
          this.$message.error(body.msg || '获取详情失败')
        }
      } catch (e) {
        this.$message.error('获取详情失败：网络异常')
      } finally {
        this.detailLoading = false
      }
    },
    async goPay(row) {
      if (!row || !row.id) return
      try {
        const res = await this.$axios.get('/order/createByReservation', {
          params: { reservationId: row.id, userId: this.userId }
        })
        const body = res.data
        if (!body || body.code !== 1) {
          this.$message.error((body && body.msg) || '生成订单失败')
          return
        }
        const { orderNo, amount } = body.data || {}
        if (!orderNo) {
          this.$message.error('订单号为空')
          return
        }
        this.$router.push({ path: '/alipay', query: { orderNo, amount } })
      } catch (e) {
        this.$message.error('生成订单失败：网络异常')
      }
    },
    confirmCancel(row) {
      this.$confirm('确认取消该预约？取消后将释放时间段。', '提示', {
        type: 'warning'
      }).then(() => {
        this.doCancel(row)
      }).catch(() => { })
    },
    async doCancel(row) {
      if (!row || !row.id) return
      try {
        const res = await this.$axios.get('/reservation/cancel', {
          params: { id: row.id, userId: this.userId, minutes: 60 }
        })
        const body = res.data
        if (body && body.code === 1) {
          this.$message.success('取消成功')
          this.fetchList()
        } else {
          this.$message.error(body.msg || '取消失败')
        }
      } catch (e) {
        this.$message.error('取消失败：网络异常')
      }
    },
    openReviewDialog(row) {
      // row 里一般有 id(预约id)、venueId、courtId、userId
      const user = JSON.parse(localStorage.getItem('user') || 'null')

      this.currentReservationRow = row
      this.reviewForm = {
        reservationId: row.id,
        userId: user && user.id ? user.id : row.userId,
        venueId: row.venueId,
        courtId: row.courtId,
        rating: 5,
        content: ''
      }
      this.reviewDialogVisible = true
    },

    async submitReview() {
      if (!this.reviewForm.reservationId) {
        return this.$message.error('预约信息缺失，无法评价')
      }
      if (!this.reviewForm.rating || this.reviewForm.rating < 1 || this.reviewForm.rating > 5) {
        return this.$message.error('请先选择评分（1~5）')
      }
      // content 允许空，如果你要强制可在这里校验

      this.reviewSubmitting = true
      try {
        // 推荐 POST JSON（更规范）
        const res = await this.$axios.post('/review/submit', this.reviewForm)
        const body = res.data
        if (!body || body.code !== 1) {
          throw new Error((body && body.msg) ? body.msg : '提交失败')
        }

        this.$message.success('评价提交成功')
        this.reviewDialogVisible = false

        // 关键：刷新列表，后端会把 status 改为 2 已完成
        await this.fetchList()

      } catch (e) {
        this.$message.error(e.message || '提交失败')
      } finally {
        this.reviewSubmitting = false
      }
    }
  },
  watch: {
    '$route.query.orderNo': {
      handler() {
        this.fetchList()
      }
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

.filter-form {
  margin-bottom: 10px;
}

.pager {
  margin-top: 14px;
  display: flex;
  justify-content: flex-end;
}
</style>
