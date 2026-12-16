<template>
  <div class="page">
    <!-- 查询区 -->
    <el-card class="box">
      <el-form :inline="true" size="small">
        <el-form-item label="场馆名称">
          <el-input v-model="q.name" placeholder="模糊查询" clearable style="width: 220px" />
        </el-form-item>

        <el-form-item label="类型">
          <el-select v-model="q.type" placeholder="全部" clearable style="width: 140px">
            <el-option label="篮球馆" :value="1" />
            <el-option label="网球馆" :value="2" />
            <el-option label="羽毛球馆" :value="3" />
            <el-option label="综合馆" :value="4" />
          </el-select>
        </el-form-item>

        <el-form-item label="状态">
          <el-select v-model="q.status" placeholder="全部" clearable style="width: 120px">
            <el-option label="可用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
        </el-form-item>

        <el-form-item label="开放时间包含">
          <el-time-picker
            v-model="q.queryTime"
            placeholder="选择时间"
            value-format="HH:mm:ss"
            format="HH:mm:ss"
            clearable
            style="width: 160px"
          />
        </el-form-item>

        <el-form-item>
          <el-button type="primary" @click="fetchList(1)">查询</el-button>
          <el-button @click="reset">重置</el-button>
          <el-button type="success" @click="openAdd">新增场馆</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <!-- 表格区 -->
    <el-card class="box">
      <el-table :data="list" stripe border>
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="name" label="场馆名称" min-width="160" />
        <!-- <el-table-column prop="type" label="类型" width="110">
          <template slot-scope="{row}">
            {{ typeText(row.type) }}
          </template>
        </el-table-column> -->
        <el-table-column prop="address" label="地址" min-width="200" show-overflow-tooltip />
        <el-table-column prop="openTime" label="开门" width="110" />
        <el-table-column prop="closeTime" label="关门" width="110" />
        <el-table-column prop="status" label="状态" width="110">
          <template slot-scope="{row}">
            <el-tag :type="row.status===1?'success':'info'">{{ row.status===1?'可用':'停用' }}</el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="220" fixed="right">
          <template slot-scope="{row}">
            <el-button type="primary" size="mini" @click="openEdit(row)">编辑</el-button>
            <el-button type="danger" size="mini" @click="remove(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 14px; text-align:right;">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :total="total"
          :page-size="pageSize"
          :current-page="currentPage"
          :page-sizes="[10,20,50]"
          @current-change="fetchList"
          @size-change="sizeChange"
        />
      </div>
    </el-card>

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dlgMode==='add'?'新增场馆':'编辑场馆'" :visible.sync="dlgVisible" width="520px" append-to-body>
      <el-form :model="form" label-width="90px" size="small">
        <el-form-item label="场馆名称" v-if="dlgMode==='add'">
          <el-input v-model="form.name" placeholder="必填" />
        </el-form-item>
        <el-form-item label="类型" v-if="dlgMode==='add'">
          <el-select v-model="form.type" placeholder="必选" style="width: 100%">
            <el-option label="篮球馆" :value="1" />
            <el-option label="网球馆" :value="2" />
            <el-option label="羽毛球馆" :value="3" />
            <el-option label="综合馆" :value="4" />
          </el-select>
        </el-form-item>

        <el-form-item label="地址">
          <el-input v-model="form.address" placeholder="必填" />
        </el-form-item>

        <el-form-item label="开门时间">
          <el-time-picker v-model="form.openTime" value-format="HH:mm:ss" format="HH:mm:ss" placeholder="必填" style="width: 100%" />
        </el-form-item>
        <el-form-item label="关门时间">
          <el-time-picker v-model="form.closeTime" value-format="HH:mm:ss" format="HH:mm:ss" placeholder="必填" style="width: 100%" />
        </el-form-item>

        <el-form-item label="简介" v-if="dlgMode==='add'">
          <el-input type="textarea" :rows="3" v-model="form.intro" placeholder="可选" />
        </el-form-item>

        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">可用</el-radio>
            <el-radio :label="2">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="dlgVisible=false">取消</el-button>
        <el-button type="primary" @click="submit">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      q: { name: '', type: null, status: null, queryTime: '' },
      list: [],
      total: 0,
      currentPage: 1,
      pageSize: 10,

      dlgVisible: false,
      dlgMode: 'add',
      form: { id: null, name: '', type: null, address: '', openTime: '', closeTime: '', intro: '', status: 1 }
    }
  },
  created() { this.fetchList(1) },
  methods: {
    typeText(t) {
      const m = {1:'篮球馆',2:'网球馆',3:'羽毛球馆',4:'综合馆'}
      return m[t] || '-'
    },
    reset() {
      this.q = { name: '', type: null, status: null, queryTime: '' }
      this.fetchList(1)
    },
    sizeChange(s) {
      this.pageSize = s
      this.fetchList(1)
    },
    async fetchList(page) {
      this.currentPage = page
      const params = {
        ...this.q,
        currentPage: this.currentPage,
        pageSize: this.pageSize
      }
      const res = await this.$axios.get('/venue/list', { params })
      const body = res.data
      if (body.code === 1) {
        this.total = body.data.total || 0
        this.list = body.data.list || []
      } else {
        this.$message.error(body.msg || '查询失败')
      }
    },
    openAdd() {
      this.dlgMode = 'add'
      this.form = { id: null, name: '', type: null, address: '', openTime: '', closeTime: '', intro: '', status: 1 }
      this.dlgVisible = true
    },
    openEdit(row) {
      this.dlgMode = 'edit'
      // 你的 VenueMapper.update 只更新 address/open/close，所以这里只带这几个字段
      this.form = { id: row.id, address: row.address, openTime: row.openTime, closeTime: row.closeTime ,status: row.status}
      this.dlgVisible = true
    },
    async submit() {
      if (this.dlgMode === 'add') {
        if (!this.form.name || !this.form.type || !this.form.address || !this.form.openTime || !this.form.closeTime) {
          return this.$message.error('请把必填项补全')
        }
        const res = await this.$axios.get('/venue/add', { params: this.form })
        if (res.data.code === 1) {
          this.$message.success('新增成功')
          this.dlgVisible = false
          this.fetchList(1)
        } else this.$message.error(res.data.msg || '新增失败')
      } else {
        if (!this.form.id) return
        if (!this.form.address || !this.form.openTime || !this.form.closeTime) {
          return this.$message.error('请把必填项补全')
        }
        const res = await this.$axios.get('/venue/update', { params: this.form })
        if (res.data.code === 1) {
          this.$message.success('修改成功')
          this.dlgVisible = false
          this.fetchList(this.currentPage)
        } else this.$message.error(res.data.msg || '修改失败')
      }
    },
    async remove(row) {
      this.$confirm('确认删除该场馆？', '提示', { type: 'warning' })
        .then(async () => {
          const res = await this.$axios.get('/venue/delete', { params: { id: row.id } })
          if (res.data.code === 1) {
            this.$message.success('删除成功')
            this.fetchList(1)
          } else this.$message.error(res.data.msg || '删除失败')
        })
        .catch(() => {})
    }
  }
}
</script>

<style scoped>
.page { padding: 12px; }
.box { margin-bottom: 12px; }
</style>
