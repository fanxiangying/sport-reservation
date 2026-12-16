<template>
  <div>
    <el-card shadow="never" class="card">
      <div class="header-row">
        <div>
          <div class="title">评价管理</div>
          <div class="sub">分页查看评价，支持筛选与逻辑删除</div>
        </div>
        <el-button size="mini" @click="fetchList" :loading="loading">刷新</el-button>
      </div>
    </el-card>

    <el-card shadow="never" class="card" style="margin-top:16px;">
      <el-form :inline="true" size="small">
        <el-form-item label="关键字">
          <el-input v-model="query.keyword" placeholder="内容/用户/场馆/场地" clearable style="width:220px"
            @keyup.enter.native="onFilterChange"/>
        </el-form-item>

        <el-form-item label="评分">
          <el-select v-model="query.rating" placeholder="全部" clearable style="width:120px" @change="onFilterChange">
            <el-option v-for="n in 5" :key="n" :label="n+'星'" :value="n" />
          </el-select>
        </el-form-item>

        <el-form-item label="排序">
          <el-select v-model="query.sort" style="width:140px" @change="onFilterChange">
            <el-option label="最新" value="timeDesc"/>
            <el-option label="最早" value="timeAsc"/>
            <el-option label="评分高→低" value="ratingDesc"/>
            <el-option label="评分低→高" value="ratingAsc"/>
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

      <el-table :data="list" border stripe v-loading="loading" style="width:100%;">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="venueName" label="场馆" min-width="140" />
        <el-table-column prop="courtName" label="场地" min-width="140" />
        <el-table-column label="用户" min-width="160">
          <template slot-scope="scope">
            <div>{{ scope.row.nickname || ('用户' + scope.row.userId) }}</div>
            <div style="color:#909399;font-size:12px;">{{ scope.row.phone || '-' }}</div>
          </template>
        </el-table-column>
        <el-table-column label="评分" width="160">
          <template slot-scope="scope">
            <el-rate :value="parseInt(scope.row.rating || 0)" :max="5" disabled />
          </template>
        </el-table-column>
        <el-table-column prop="content" label="评价内容" min-width="260" show-overflow-tooltip />
        <el-table-column prop="createTime" label="时间" min-width="160" />
        <el-table-column label="操作" width="120" fixed="right">
          <template slot-scope="scope">
            <el-button type="text" size="mini" style="color:#F56C6C;"
              @click="confirmDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="pager">
        <el-pagination background layout="total, prev, pager, next, jumper"
          :total="total" :current-page="query.currentPage" :page-size="query.pageSize"
          @current-change="onPageChange"/>
      </div>
    </el-card>
  </div>
</template>

<script>
export default {
  name: 'AdminReview',
  data() {
    return {
      loading: false,
      list: [],
      total: 0,
      query: {
        keyword: '',
        rating: null,
        sort: 'timeDesc',
        currentPage: 1,
        pageSize: 10
      }
    }
  },
  created() {
    this.fetchList()
  },
  methods: {
    async fetchList() {
      this.loading = true
      try {
        const res = await this.$axios.get('/review/admin/page', { params: this.query })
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
    },
    reset() {
      this.query.keyword = ''
      this.query.rating = null
      this.query.sort = 'timeDesc'
      this.query.currentPage = 1
      this.query.pageSize = 10
      this.fetchList()
    },
    confirmDelete(row) {
      this.$confirm('确认删除该评价？（逻辑删除）', '提示', { type: 'warning' })
        .then(() => this.doDelete(row))
        .catch(() => {})
    },
    async doDelete(row) {
      if (!row || !row.id) return
      try {
        const res = await this.$axios.get('/review/admin/delete', { params: { id: row.id } })
        const body = res.data
        if (body && body.code === 1) {
          this.$message.success('删除成功')
          // 如果当前页删空，回退一页更友好
          if (this.list.length === 1 && this.query.currentPage > 1) {
            this.query.currentPage -= 1
          }
          this.fetchList()
        } else {
          this.$message.error(body.msg || '删除失败')
        }
      } catch (e) {
        this.$message.error('删除失败：网络异常')
      }
    }
  }
}
</script>

<style scoped>
.card { border-radius: 10px; }
.header-row { display:flex; align-items:center; justify-content:space-between; }
.title { font-size:16px; font-weight:700; color:#303133; }
.sub { margin-top:6px; font-size:12px; color:#909399; }
.pager { margin-top:14px; display:flex; justify-content:flex-end; }
</style>
