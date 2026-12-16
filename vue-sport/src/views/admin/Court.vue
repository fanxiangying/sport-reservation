<template>
  <div>
    <!-- 查询区 -->
    <el-form inline>
      <el-form-item label="场馆ID">
        <el-input v-model="query.venueId" placeholder="venueId" style="width:160px" />
      </el-form-item>
      <el-form-item label="名称">
        <el-input v-model="query.name" placeholder="场地名称" style="width:160px" />
      </el-form-item>

      <el-button type="primary" @click="handleSearch">查询</el-button>
      <el-button @click="handleReset">重置</el-button>
      <el-button type="success" @click="openAdd">新增场地</el-button>
    </el-form>

    <!-- 表格 -->
    <el-table :data="tableData" border style="margin-top:12px;">
      <el-table-column prop="id" label="ID" width="80" />
      <el-table-column prop="venueId" label="场馆ID" width="90" />
      <el-table-column prop="venueName" label="场馆" min-width="140" />
      <el-table-column prop="name" label="场地名称" min-width="140" />
      <el-table-column prop="code" label="编码" width="120" />
      <el-table-column prop="type" label="类型" width="90" />
      <el-table-column prop="pricePerSlot" label="单价" width="100" />
      <el-table-column label="状态" width="110">
        <template slot-scope="scope">
          <!-- <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
            {{ scope.row.status === 1 ? '启用' : '停用' }}
          </el-tag> -->
          <el-tag :type="scope.row.status === 1 ? 'success' : scope.row.status === 2 ? 'info' : 'warning'">
            {{
              scope.row.status === 1
                ? '启用'
                : scope.row.status === 2
                  ? '停用'
            : '未知'
            }}
          </el-tag>
        </template>
      </el-table-column>

      <!-- 操作列 -->
      <el-table-column label="操作" width="220" fixed="right">
        <template slot-scope="scope">
          <el-button type="primary" size="mini" @click="openEdit(scope.row)">编辑</el-button>
          <el-button type="danger" size="mini" @click="handleDelete(scope.row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 分页 -->
    <el-pagination style="margin-top:12px;" :current-page="page" :page-size="pageSize" :total="total"
      layout="total, prev, pager, next, jumper" @current-change="p => { page = p; fetchList(); }" />

    <!-- 新增/编辑弹窗 -->
    <el-dialog :title="dialogTitle" :visible.sync="dialogVisible" width="520px" append-to-body>
      <el-form :model="form" :rules="rules" ref="formRef" label-width="90px">
        <el-form-item label="场馆ID" prop="venueId">
          <el-input v-model="form.venueId" placeholder="请输入场馆ID"></el-input>
        </el-form-item>

        <el-form-item label="场地编码" prop="code">
          <el-input v-model="form.code" placeholder="例如：BASKET-001"></el-input>
        </el-form-item>

        <el-form-item label="场地名称" prop="name">
          <el-input v-model="form.name" placeholder="例如：篮球1号场"></el-input>
        </el-form-item>

        <el-form-item label="类型" prop="type">
          <el-input v-model="form.type" placeholder="例如：1/2/3（按你字典）"></el-input>
        </el-form-item>

        <el-form-item label="单价" prop="pricePerSlot">
          <el-input v-model="form.pricePerSlot" placeholder="例如：50.00"></el-input>
        </el-form-item>

        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="2">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>

      <div slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submitForm">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      query: { venueId: '', name: '' },
      tableData: [],
      page: 1,
      pageSize: 10,
      total: 0,

      dialogVisible: false,
      dialogTitle: '新增场地',
      saving: false,

      // 表单：新增/编辑共用
      form: {
        id: null,
        venueId: '',
        code: '',
        name: '',
        type: '',
        pricePerSlot: '',
        status: 1
      },

      rules: {
        venueId: [{ required: true, message: '请输入场馆ID', trigger: 'blur' }],
        code: [{ required: true, message: '请输入场地编码', trigger: 'blur' }],
        name: [{ required: true, message: '请输入场地名称', trigger: 'blur' }],
        type: [{ required: true, message: '请输入类型', trigger: 'blur' }],
        pricePerSlot: [{ required: true, message: '请输入单价', trigger: 'blur' }],
        status: [{ required: true, message: '请选择状态', trigger: 'change' }]
      }
    }
  },
  created() {
    this.fetchList()
  },
  methods: {
    handleSearch() {
      this.page = 1
      this.fetchList()
    },
    handleReset() {
      this.query = { venueId: '', name: '' }
      this.page = 1
      this.fetchList()
    },

    async fetchList() {
      const res = await this.$axios.get('/court/list', {
        params: {
          currentPage: this.page,
          pageSize: this.pageSize,
          venueId: this.query.venueId || null,
          name: this.query.name || null
        }
      })
      if (res.data.code !== 1) return this.$message.error(res.data.msg || '查询失败')
      this.tableData = res.data.data.list || []
      this.total = res.data.data.total || 0
    },

    openAdd() {
      this.dialogTitle = '新增场地'
      this.dialogVisible = true
      this.resetForm()
      this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
    },

    openEdit(row) {
      this.dialogTitle = '编辑场地'
      this.dialogVisible = true
      // 注意：你后端 update 只更新 pricePerSlot/status，但前端这里仍然展示完整信息
      this.form = {
        id: row.id,
        venueId: row.venueId,
        code: row.code,
        name: row.name,
        type: row.type,
        pricePerSlot: row.pricePerSlot,
        status: row.status
      }
      this.$nextTick(() => this.$refs.formRef && this.$refs.formRef.clearValidate())
    },

    resetForm() {
      this.form = {
        id: null,
        venueId: '',
        code: '',
        name: '',
        type: '',
        pricePerSlot: '',
        status: 1
      }
    },

    submitForm() {
      this.$refs.formRef.validate(async (ok) => {
        if (!ok) return

        this.saving = true
        try {
          // 统一把数字字段转一下，避免后端类型问题
          const payload = {
            id: this.form.id,
            venueId: this.form.venueId ? Number(this.form.venueId) : null,
            code: (this.form.code || '').trim(),
            name: (this.form.name || '').trim(),
            type: this.form.type === '' ? null : Number(this.form.type),
            pricePerSlot: this.form.pricePerSlot === '' ? null : this.form.pricePerSlot,
            status: this.form.status
          }

          let res
          if (!payload.id) {
            // 新增
            res = await this.$axios.get('/court/add', { params: payload })
          } else {
            // 编辑
            res = await this.$axios.get('/court/update', { params: payload })
          }

          if (res.data.code !== 1) return this.$message.error(res.data.msg || '保存失败')
          this.$message.success('保存成功')
          this.dialogVisible = false
          this.fetchList()
        } finally {
          this.saving = false
        }
      })
    },

    handleDelete(row) {
      this.$confirm(`确认删除场地【${row.name}】吗？`, '提示', { type: 'warning' })
        .then(async () => {
          const res = await this.$axios.get('/court/delete', { params: { id: row.id } })
          if (res.data.code !== 1) return this.$message.error(res.data.msg || '删除失败')
          this.$message.success('删除成功')
          // 删除后如果当前页没数据了，回退一页（可选）
          if (this.tableData.length === 1 && this.page > 1) this.page--
          this.fetchList()
        })
        .catch(() => { })
    }
  }
}
</script>
