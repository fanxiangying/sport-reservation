<template>
  <div>
    <!-- 查询区 -->
    <el-card style="margin-bottom: 12px;">
      <el-form :inline="true" :model="query">
        <el-form-item label="账号">
          <el-input v-model="query.account" placeholder="精确账号" clearable style="width: 180px;" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="query.phone" placeholder="精确手机号" clearable style="width: 180px;" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="query.nickname" placeholder="模糊昵称" clearable style="width: 180px;" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="query.status" placeholder="全部" clearable style="width: 120px;">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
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
        <el-table-column prop="account" label="账号" width="140" />
        <el-table-column prop="phone" label="手机号" width="140" />
        <el-table-column prop="realName" label="真实姓名" width="120" />
        <el-table-column prop="nickname" label="昵称" width="120" />
        <el-table-column prop="lastLoginTime" label="最近登录" width="170" />
        <el-table-column prop="createTime" label="创建时间" width="170" />
        <el-table-column label="状态" width="100">
          <template slot-scope="scope">
            <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
              {{ scope.row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column label="操作" width="260" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" @click="openEdit(scope.row)">编辑</el-button>
            <el-button
              size="mini"
              type="warning"
              @click="toggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '禁用' : '启用' }}
            </el-button>
            <el-button size="mini" type="danger" @click="remove(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div style="margin-top: 12px; text-align: right;">
        <el-pagination
          background
          layout="total, prev, pager, next, sizes"
          :total="total"
          :current-page="page.currentPage"
          :page-size="page.pageSize"
          :page-sizes="[5,10,20,50]"
          @current-change="fetchList"
          @size-change="changeSize"
        />
      </div>
    </el-card>

    <!-- 编辑弹窗 -->
    <el-dialog title="编辑用户" :visible.sync="editVisible" width="420px" append-to-body>
      <el-form :model="editForm" label-width="90px">
        <el-form-item label="账号">
          <el-input v-model="editForm.account" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="editForm.phone" />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="editForm.realName" />
        </el-form-item>
        <el-form-item label="昵称">
          <el-input v-model="editForm.nickname" />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="editForm.status" style="width: 100%;">
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>
        </el-form-item>
      </el-form>
      <div slot="footer">
        <el-button @click="editVisible=false">取消</el-button>
        <el-button type="primary" @click="submitEdit">保存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
export default {
  data() {
    return {
      query: { account: '', phone: '', nickname: '', status: null },
      page: { currentPage: 1, pageSize: 10 },
      total: 0,
      list: [],
      editVisible: false,
      editForm: {}
    };
  },
  created() {
    this.fetchList(1);
  },
  methods: {
    async fetchList(pageNo) {
      if (pageNo) this.page.currentPage = pageNo;
      const params = {
        ...this.query,
        currentPage: this.page.currentPage,
        pageSize: this.page.pageSize
      };
      const res = await this.$axios.get('/user/page', { params });
      const body = res.data;
      if (body.code !== 1) return this.$message.error(body.msg || '查询失败');

      this.total = body.data.total || 0;
      this.list = body.data.list || [];
    },
    changeSize(size) {
      this.page.pageSize = size;
      this.fetchList(1);
    },
    reset() {
      this.query = { account: '', phone: '', nickname: '', status: null };
      this.fetchList(1);
    },
    openEdit(row) {
      this.editForm = { ...row };
      this.editVisible = true;
    },
    async submitEdit() {
      const res = await this.$axios.post('/user/updateByAdmin', this.editForm);
      if (res.data.code !== 1) return this.$message.error(res.data.msg || '保存失败');
      this.$message.success('保存成功');
      this.editVisible = false;
      this.fetchList();
    },
    async toggleStatus(row) {
      const newStatus = row.status === 1 ? 0 : 1;
      const res = await this.$axios.get('/user/updateStatus', {
        params: { id: row.id, status: newStatus }
      });
      if (res.data.code !== 1) return this.$message.error(res.data.msg || '操作失败');
      this.$message.success('操作成功');
      this.fetchList();
    },
    remove(row) {
      this.$confirm('确认删除该用户？', '提示', { type: 'warning' })
        .then(async () => {
          const res = await this.$axios.get('/user/delete', { params: { id: row.id } });
          if (res.data.code !== 1) return this.$message.error(res.data.msg || '删除失败');
          this.$message.success('删除成功');
          this.fetchList(1);
        })
        .catch(() => {});
    }
  }
};
</script>
