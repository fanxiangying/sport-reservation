<template>
  <div>
    <!-- 查询区 -->
    <el-card style="margin-bottom: 12px;">
      <el-form :inline="true" size="small">
        <el-form-item label="用户ID">
          <el-input v-model="query.userId" placeholder="用户ID" style="width:120px" />
        </el-form-item>

        <el-form-item label="场馆ID">
          <el-input v-model="query.venueId" placeholder="场馆ID" style="width:120px" />
        </el-form-item>

        <el-form-item label="场地ID">
          <el-input v-model="query.courtId" placeholder="场地ID" style="width:120px" />
        </el-form-item>

        <el-form-item label="预约日期">
          <el-date-picker
            v-model="query.slotDate"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
            style="width:150px"
          />
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="query.status" clearable placeholder="全部" style="width:140px">
            <el-option label="待支付" :value="0" />
            <el-option label="已预约" :value="1" />
            <el-option label="已完成" :value="2" />
            <el-option label="已取消" :value="3" />
            <el-option label="已过期" :value="4" />
          </el-select>
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="fetchList(1)">查询</el-button>
          <el-button @click="reset">重置</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区 -->
    <el-card>
      <el-table :data="list" border stripe>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="reservationNo" label="预约单号" width="200" />
        <el-table-column prop="userId" label="用户ID" width="90" />
        <el-table-column prop="venueName" label="场馆" min-width="140" />
        <el-table-column prop="courtName" label="场地" min-width="120" />
        <el-table-column prop="slotDate" label="预约日期" width="110" />
        <el-table-column prop="totalAmount" label="金额" width="90" />

        <el-table-column label="状态" width="110">
          <template slot-scope="scope">
            <el-tag :type="statusTagType(scope.row.status)">
              {{ statusLabel(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="220" fixed="right">
          <template slot-scope="scope">
            <el-button type="primary" size="mini" @click="openDetail(scope.row.id)">详情</el-button>
            <el-button
              v-if="canForceCancel(scope.row.status)"
              type="danger"
              size="mini"
              @click="forceCancel(scope.row.id)"
            >强制取消</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 12px; text-align: right;">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :total="total"
          :current-page="page.currentPage"
          :page-sizes="[10,20,30,50]"
          :page-size="page.pageSize"
          @current-change="fetchList"
          @size-change="changeSize"
        />
      </div>
    </el-card>

    <!-- 详情弹窗 -->
    <el-dialog title="预约详情" :visible.sync="detailVisible" width="720px">
      <el-descriptions :column="2" border v-if="detail">
        <el-descriptions-item label="预约ID">{{ detail.id }}</el-descriptions-item>
        <el-descriptions-item label="预约单号">{{ detail.reservationNo }}</el-descriptions-item>
        <el-descriptions-item label="场馆">{{ detail.venueName }}</el-descriptions-item>
        <el-descriptions-item label="地址">{{ detail.venueAddress }}</el-descriptions-item>
        <el-descriptions-item label="场地">{{ detail.courtName }}</el-descriptions-item>
        <el-descriptions-item label="预约日期">{{ detail.slotDate }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ statusLabel(detail.status) }}</el-descriptions-item>
        <el-descriptions-item label="备注">{{ detail.remark || '-' }}</el-descriptions-item>
      </el-descriptions>

      <div style="margin-top: 12px;" v-if="detail && detail.slotList">
        <h4 style="margin: 0 0 8px;">时间段</h4>
        <el-table :data="detail.slotList" border size="small">
          <el-table-column prop="startTime" label="开始" />
          <el-table-column prop="endTime" label="结束" />
          <el-table-column prop="price" label="价格" />
          <el-table-column prop="slotStatus" label="slot状态" />
        </el-table>
      </div>

      <span slot="footer">
        <el-button @click="detailVisible=false">关闭</el-button>
      </span>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      query: {
        userId: '',
        venueId: '',
        courtId: '',
        slotDate: '',
        status: null
      },
      page: { currentPage: 1, pageSize: 10 },
      total: 0,
      list: [],
      detailVisible: false,
      detail: null
    }
  },
  created() {
    this.fetchList(1)
  },
  methods: {
    async fetchList(pageNo) {
      if (pageNo) this.page.currentPage = pageNo
      const params = {
        ...this.query,
        currentPage: this.page.currentPage,
        pageSize: this.page.pageSize
      }
      const res = await this.$axios.get('/admin/reservation/page', { params })
      const body = res.data
      if (body.code !== 1) return this.$message.error(body.msg || '查询失败')
      // 按你项目分页结构：data.total + data.list
      this.total = body.data.total
      this.list = body.data.list
    },
    changeSize(size) {
      this.page.pageSize = size
      this.fetchList(1)
    },
    reset() {
      this.query = { userId:'', venueId:'', courtId:'', slotDate:'', status:null }
      this.fetchList(1)
    },
    statusLabel(s) {
      const map = { 0:'待支付', 1:'已预约', 2:'已完成', 3:'已取消', 4:'已过期' }
      return map[s] || '-'
    },
    statusTagType(s) {
      if (s === 1) return 'success'
      if (s === 0) return 'warning'
      if (s === 2) return 'info'
      if (s === 3) return ''
      if (s === 4) return 'danger'
      return ''
    },
    canForceCancel(status) {
      // 管理端一般只对 “待支付/已预约” 做强制取消更合理
      return status === 0 || status === 1
    },
    async openDetail(id) {
      const res = await this.$axios.get('/admin/reservation/detail', { params: { id } })
      const body = res.data
      if (body.code !== 1) return this.$message.error(body.msg || '详情获取失败')
      this.detail = body.data
      this.detailVisible = true
    },
    forceCancel(id) {
      this.$prompt('请输入取消原因（可选）', '强制取消', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        inputPlaceholder: '例如：场馆维护、管理端取消等'
      }).then(async ({ value }) => {
        const res = await this.$axios.get('/admin/reservation/forceCancel', {
          params: { id, reason: value || '' }
        })
        const body = res.data
        if (body.code !== 1) return this.$message.error(body.msg || '取消失败')
        this.$message.success('已取消')
        this.fetchList()
      }).catch(() => {})
    }
  }
}
</script>
