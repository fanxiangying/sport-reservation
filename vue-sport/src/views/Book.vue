<template>
    <div class="book-page">
        <!-- 顶部说明 -->
        <el-card shadow="never" class="card">
            <div class="header-row">
                <div>
                    <div class="title">去预约</div>
                    <div class="sub">
                        选择 场馆 → 场地 → 日期 → 时间段（可多选），提交后生成预约（待支付）并锁定时间段
                    </div>
                </div>
                <el-tag type="info" size="small">锁定时长：后端配置（示例15分钟）</el-tag>
            </div>
        </el-card>
        <el-row :gutter="16" style="margin-top: 16px;">
            <!-- 左侧：选择区 -->
            <el-col :span="8">
                <el-card shadow="never" class="card">
                    <div class="block-title">1. 选择场馆</div>
                    <el-select v-model="form.venueId" placeholder="请选择场馆" style="width: 100%;" filterable
                        @change="onVenueChange">
                        <el-option v-for="v in venueList" :key="v.id" :label="v.name" :value="v.id" />
                    </el-select>
                    <div class="block-title" style="margin-top: 16px;">2. 选择场地</div>
                    <el-select v-model="form.courtId" placeholder="请选择场地" style="width: 100%;" filterable
                        :disabled="!form.venueId" @change="onCourtChange">
                        <el-option v-for="c in courtList" :key="c.id" :label="c.name" :value="c.id" />
                    </el-select>
                    <div class="block-title" style="margin-top: 16px;">3. 选择日期</div>
                    <el-date-picker v-model="form.slotDate" type="date" placeholder="选择预约日期" style="width: 100%;"
                        value-format="yyyy-MM-dd" :disabled="!form.courtId" @change="fetchDaySlots"
                        :picker-options="pickerOptions" />
                    <el-divider />
                    <div class="block-title">4. 已选时间段</div>
                    <div v-if="selectedSlotIds.length === 0" class="empty-tip">
                        暂未选择时间段
                    </div>
                    <div v-else>
                        <el-tag v-for="s in selectedSlots" :key="s.id" closable style="margin: 4px 6px 0 0;"
                            @close="removeSelected(s.id)">
                            {{ s.startTime }} - {{ s.endTime }}
                        </el-tag>
                    </div>
                    <div class="summary" style="margin-top: 12px;">
                        <div class="summary-row">
                            <span>段数</span>
                            <b>{{ selectedSlotIds.length }}</b>
                        </div>
                        <div class="summary-row">
                            <span>费用</span>
                            <b>{{ totalAmountText }}</b>
                        </div>
                    </div>
                    <el-button type="primary" style="width: 100%; margin-top: 12px;" :disabled="!canSubmit"
                        :loading="submitting" @click="submitReservation">
                        发起预约
                    </el-button>
                    <div class="hint">
                        规则：预约创建后会锁定时间段；超时未支付会过期并释放（你已做闭环）。
                    </div>
                </el-card>
            </el-col>
            <!-- 右侧：时间段列表 -->
            <el-col :span="16">
                <el-card shadow="never" class="card">
                    <div class="block-title">当日时间段</div>
                    <div class="toolbar">
                        <el-button size="mini" @click="fetchDaySlots" :disabled="!canFetchSlots"
                            :loading="loadingSlots">
                            刷新
                        </el-button>
                        <el-button size="mini" @click="clearSelected" :disabled="selectedSlotIds.length === 0">
                            清空已选
                        </el-button>
                        <div class="toolbar-right">
                            <el-tag size="mini" type="success">可预约</el-tag>
                            <el-tag size="mini" type="info" style="margin-left:6px;">不可预约</el-tag>
                        </div>
                    </div>
                    <el-empty v-if="!canFetchSlots" description="请选择 场馆 / 场地 / 日期 后查看时间段" />
                    <el-row v-else :gutter="12">
                        <el-col v-for="s in daySlots" :key="s.id" :span="6" style="margin-bottom: 12px;">
                            <div class="slot-item" :class="slotClass(s)" @click="toggleSlot(s)">
                                <div class="slot-time">
                                    {{ s.startTime }} - {{ s.endTime }}
                                </div>
                                <div class="slot-status">
                                    <el-tag v-if="s.canBook === 1" size="mini" type="success">可预约</el-tag>
                                    <el-tag v-else size="mini" type="info">不可预约</el-tag>
                                    <el-tag v-if="isSelected(s.id)" size="mini" type="warning"
                                        style="margin-left:6px;">已选</el-tag>
                                </div>
                            </div>
                        </el-col>
                    </el-row>
                </el-card>
                <!-- 预约创建结果弹窗 -->
                <el-dialog title="预约已创建（待支付）" :visible.sync="resultDialogVisible" width="520px">
                    <el-descriptions :column="1" border>
                        <el-descriptions-item label="预约ID">{{ createResult.reservationId }}</el-descriptions-item>
                        <el-descriptions-item label="预约单号">{{ createResult.reservationNo }}</el-descriptions-item>
                        <el-descriptions-item label="锁定到期时间">{{ createResult.lockExpireTime }}</el-descriptions-item>
                        <el-descriptions-item label="时间段IDs">{{ createResult.slotIds }}</el-descriptions-item>
                    </el-descriptions>
                    <div style="margin-top: 12px; color:#909399; font-size:12px;">
                        后续你可以跳转到“我的预约”页查看详情并支付。
                    </div>
                    <span slot="footer">
                        <el-button @click="resultDialogVisible = false">关闭</el-button>
                        <el-button type="primary" @click="goMyReservation">去我的预约</el-button>
                        <el-button type="success" @click="goPayNow">立即支付</el-button>
                    </span>
                </el-dialog>
            </el-col>
        </el-row>
    </div>
</template>

<script>
export default {
    name: 'Book',
    data() {
        return {
            // 表单
            form: {
                userId: null,     // 从 localStorage 读取
                venueId: null,
                courtId: null,
                slotDate: null
            },
            // 下拉数据
            venueList: [],
            courtList: [],
            // 当日时间段
            loadingSlots: false,
            daySlots: [],
            // 已选
            selectedSlotIds: [],
            //价格
            currentCourtPrice: 0,
            // 提交
            submitting: false,
            resultDialogVisible: false,
            createResult: {},
            pickerOptions: {
                disabledDate(time) {
                    const today = new Date()
                    const max = new Date()
                    max.setDate(today.getDate() + 7)

                    return time.getTime() < today.setHours(0, 0, 0, 0) ||
                        time.getTime() > max.getTime()
                }
            }
        }
    },
    computed: {
        canFetchSlots() {
            return !!(this.form.venueId && this.form.courtId && this.form.slotDate)
        },
        canSubmit() {
            return this.canFetchSlots && this.selectedSlotIds.length > 0 && !!this.form.userId
        },
        selectedSlots() {
            // 从 daySlots 中映射已选的
            const map = new Map(this.daySlots.map(s => [s.id, s]))
            return this.selectedSlotIds
                .map(id => map.get(id))
                .filter(Boolean)
                .sort((a, b) => (a.startTime > b.startTime ? 1 : -1))
        },
        totalAmountText() {
            if (!this.currentCourtPrice || this.selectedSlotIds.length === 0) {
                return '0.00'
            }
            const total = this.currentCourtPrice * this.selectedSlotIds.length
            return `${total.toFixed(2)} 元（${this.currentCourtPrice} × ${this.selectedSlotIds.length} 段）`
        }
    },
    created() {
        this.initUser()
        this.fetchVenues()
    },
    methods: {
        initUser() {
            try {
                const user = JSON.parse(localStorage.getItem('user') || 'null')
                this.form.userId = user && user.id ? user.id : null
            } catch (e) {
                this.form.userId = null
            }
        },
        // ====== 数据加载（你需要按你项目接口改 URL） ======
        async fetchVenues() {
            // 示例：GET /venue/list  (你按你后端实际接口替换)
            // 期望返回：data.list 或 data（数组）
            try {
                const res = await this.$axios.get('/venue/list', { params: { currentPage: 1, pageSize: 999 } })
                const body = res.data
                if (body && body.code === 1) {
                    // 兼容两种结构：data.list / data
                    const data = body.data
                    this.venueList = (data && data.list) ? data.list : (Array.isArray(data) ? data : [])
                } else {
                    this.$message.error(body.msg || '加载场馆失败')
                }
            } catch (e) {
                this.$message.error('加载场馆失败：网络异常')
            }
        },
        async fetchCourtsByVenue(venueId) {
            // 示例：GET /court/list?venueId=xx
            try {
                const res = await this.$axios.get('/court/list', { params: { venueId, currentPage: 1, pageSize: 999 } })
                const body = res.data
                if (body && body.code === 1) {
                    const data = body.data
                    this.courtList = (data && data.list) ? data.list : (Array.isArray(data) ? data : [])
                } else {
                    this.$message.error(body.msg || '加载场地失败')
                }
            } catch (e) {
                this.$message.error('加载场地失败：网络异常')
            }
        },
        async fetchDaySlots() {
            if (!this.canFetchSlots) return
            const today = new Date()
            const selected = new Date(this.form.slotDate)
            const max = new Date()
            max.setDate(today.getDate() + 7)

            if (selected > max) {
                this.$message.warning("只能预约未来7天内的时间")
                return
            }
            this.loadingSlots = true
            try {
                // 你后端是 /slot/availableList 返回 daySlotList（含 canBook）
                const res = await this.$axios.get('/slot/availableList', {
                    params: {
                        venueId: this.form.venueId,
                        courtId: this.form.courtId,
                        slotDate: this.form.slotDate
                    }
                })
                const body = res.data
                if (body && body.code === 1) {
                    // availableList 返回 data 是数组
                    this.daySlots = Array.isArray(body.data) ? body.data : []
                    // 刷新后，自动剔除不再存在的已选项
                    const idSet = new Set(this.daySlots.map(s => s.id))
                    this.selectedSlotIds = this.selectedSlotIds.filter(id => idSet.has(id))
                } else {
                    this.$message.error(body.msg || '加载时间段失败')
                }
            } catch (e) {
                this.$message.error('加载时间段失败：网络异常')
            } finally {
                this.loadingSlots = false
            }
        },
        // ====== 交互 ======
        onVenueChange() {
            // 清空依赖项
            this.form.courtId = null
            this.form.slotDate = null
            this.daySlots = []
            this.clearSelected()
            if (this.form.venueId) {
                this.fetchCourtsByVenue(this.form.venueId)
            } else {
                this.courtList = []
            }
        },
        onCourtChange(courtId) {
            this.form.slotDate = null
            this.daySlots = []
            this.clearSelected()
            const court = this.courtList.find(c => String(c.id) === String(courtId))
            this.currentCourtPrice = court ? Number(court.pricePerSlot) : 0
        },
        isSelected(id) {
            return this.selectedSlotIds.includes(id)
        },
        slotClass(s) {
            return {
                disabled: s.canBook !== 1,
                selected: this.isSelected(s.id)
            }
        },
        toggleSlot(s) {
            if (!s || s.canBook !== 1) return
            const id = s.id
            const idx = this.selectedSlotIds.indexOf(id)
            if (idx >= 0) {
                this.selectedSlotIds.splice(idx, 1)
            } else {
                this.selectedSlotIds.push(id)
            }
        },
        removeSelected(id) {
            const idx = this.selectedSlotIds.indexOf(id)
            if (idx >= 0) this.selectedSlotIds.splice(idx, 1)
        },
        clearSelected() {
            this.selectedSlotIds = []
        },
        // ====== 提交预约 ======
        async submitReservation() {
            if (!this.canSubmit) return
            this.submitting = true
            try {
                const params = {
                    userId: this.form.userId,
                    venueId: this.form.venueId,
                    courtId: this.form.courtId,
                    slotDate: this.form.slotDate,
                    // 后端 ReservationServiceImpl 解析的是逗号字符串
                    slotIds: this.selectedSlotIds.join(','),
                    remark: ''
                }
                const res = await this.$axios.get('/reservation/create', { params }) // 你当前 @RequestMapping 未限定 GET/POST，GET 也行
                const body = res.data
                if (body && body.code === 1) {
                    this.createResult = body.data || {}
                    this.resultDialogVisible = true
                    // 创建成功后，你也可以选择清空已选（看你想不想）
                    // this.clearSelected()
                    // this.fetchDaySlots()
                } else {
                    this.$message.error(body.msg || '创建预约失败')
                }
            } catch (e) {
                this.$message.error('创建预约失败：网络异常')
            } finally {
                this.submitting = false
            }
        },
        async goPayNow() {
            const reservationId = this.createResult && this.createResult.reservationId
            if (!reservationId) {
                this.$message.error('未获取到 reservationId')
                return
            }
            if (!this.form.userId) {
                this.$message.error('未获取到用户信息，请重新登录')
                return
            }
            try {
                const res = await this.$axios.get('/order/createByReservation', {
                    params: { reservationId, userId: this.form.userId }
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
                // 关闭弹窗并跳转支付页
                this.resultDialogVisible = false
                this.$router.push({ path: '/alipay', query: { orderNo, amount } })
            } catch (e) {
                this.$message.error('生成订单失败：网络异常')
            }
        },
        goMyReservation() {
            this.resultDialogVisible = false
            this.$router.push('/main/my-reservation')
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

.block-title {
    font-size: 13px;
    font-weight: 700;
    color: #303133;
    margin-bottom: 8px;
}

.empty-tip {
    color: #909399;
    font-size: 12px;
}

.summary {
    background: #f5f7fa;
    padding: 10px;
    border-radius: 8px;
    margin-top: 8px;
}

.summary-row {
    display: flex;
    justify-content: space-between;
    color: #606266;
    font-size: 13px;
    line-height: 22px;
}

.hint {
    margin-top: 10px;
    color: #909399;
    font-size: 12px;
    line-height: 18px;
}

.toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    margin: 10px 0 12px 0;
}

.toolbar-right {
    display: flex;
    align-items: center;
}

.slot-item {
    border: 1px solid #ebeef5;
    border-radius: 10px;
    padding: 10px;
    background: #fff;
    cursor: pointer;
    user-select: none;
    transition: all .15s;
}

.slot-item:hover {
    border-color: #c0c4cc;
}

.slot-item.disabled {
    background: #f5f7fa;
    cursor: not-allowed;
    opacity: .8;
}

.slot-item.selected {
    border-color: #409EFF;
    box-shadow: 0 0 0 2px rgba(64, 158, 255, 0.12);
}

.slot-time {
    font-weight: 700;
    color: #303133;
}

.slot-status {
    margin-top: 8px;
}
</style>
