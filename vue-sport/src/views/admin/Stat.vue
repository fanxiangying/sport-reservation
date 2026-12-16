<template>
    <div class="stat-page">
        <el-card shadow="never" class="card">
            <div class="header-row">
                <div>
                    <div class="title">数据统计与可视化</div>
                    <div class="sub">预约量 / Top 场馆 / 收入趋势 / 支付占比</div>
                </div>

                <div class="toolbar">
                    <el-select v-model="rangeType" size="mini" style="width:120px;" @change="reloadAll">
                        <el-option label="按日" value="day" />
                        <el-option label="按周" value="week" />
                        <el-option label="按月" value="month" />
                    </el-select>

                    <el-date-picker v-model="dateRange" type="daterange" size="mini" value-format="yyyy-MM-dd"
                        range-separator="至" start-placeholder="开始日期" end-placeholder="结束日期"
                        style="width: 280px; margin-left:8px;" @change="reloadAll" />
                    <el-button size="mini" style="margin-left:8px;" @click="reloadAll" :loading="loading">刷新</el-button>
                </div>
            </div>
        </el-card>

        <el-row :gutter="16" style="margin-top:16px;">
            <el-col :span="16">
                <el-card shadow="never" class="card">
                    <div class="block-title">预约次数趋势（{{ rangeTypeText }}）</div>
                    <div ref="bookingTrend" class="chart"></div>
                </el-card>
            </el-col>

            <el-col :span="8">
                <el-card shadow="never" class="card">
                    <div class="block-title">支付成功占比</div>
                    <div ref="payPie" class="chart"></div>
                </el-card>
            </el-col>
        </el-row>

        <el-row :gutter="16" style="margin-top:16px;">
            <el-col :span="12">
                <el-card shadow="never" class="card">
                    <div class="block-title">Top 场馆预约排行</div>
                    <div ref="topVenue" class="chart"></div>
                </el-card>
            </el-col>

            <el-col :span="12">
                <el-card shadow="never" class="card">
                    <div class="block-title">收入趋势（日/月）</div>
                    <div class="hint">没做支付也没关系：接口返回 0 就能先跑通</div>
                    <div ref="revenueTrend" class="chart"></div>
                </el-card>
            </el-col>
        </el-row>
    </div>
</template>

<script>
import * as echarts from 'echarts'

export default {
    name: 'AdminStat',
    data() {
        return {
            loading: false,
            rangeType: 'day',
            dateRange: [],

            // chart instances
            bookingTrendChart: null,
            payPieChart: null,
            topVenueChart: null,
            revenueTrendChart: null
        }
    },
    computed: {
        rangeTypeText() {
            if (this.rangeType === 'day') return '按日'
            if (this.rangeType === 'week') return '按周'
            return '按月'
        }
    },
    mounted() {
        // 默认日期范围：最近 14 天（你也可以改 30 天）
        const end = new Date()
        const start = new Date()
        start.setDate(end.getDate() - 13)
        const fmt = (d) => {
            const y = d.getFullYear()
            const m = String(d.getMonth() + 1).padStart(2, '0')
            const dd = String(d.getDate()).padStart(2, '0')
            return `${y}-${m}-${dd}`
        }
        this.dateRange = [fmt(start), fmt(end)]
        this.$nextTick(() => {
            this.initCharts()
            this.reloadAll()
        })
        window.addEventListener('resize', this.handleResize)
    },
    beforeDestroy() {
        window.removeEventListener('resize', this.handleResize)
        this.disposeCharts()
    },
    methods: {
        initCharts() {
            this.bookingTrendChart = echarts.init(this.$refs.bookingTrend)
            this.payPieChart = echarts.init(this.$refs.payPie)
            this.topVenueChart = echarts.init(this.$refs.topVenue)
            this.revenueTrendChart = echarts.init(this.$refs.revenueTrend)

            // 先画占位（防止空白）
            this.renderBookingTrend({ x: [], y: [] })
            this.renderPayPie({ paid: 0, unpaid: 0 })
            this.renderTopVenue({ names: [], counts: [] })
            this.renderRevenueTrend({ x: [], y: [] })
        },
        disposeCharts() {
            this.bookingTrendChart && this.bookingTrendChart.dispose()
            this.payPieChart && this.payPieChart.dispose()
            this.topVenueChart && this.topVenueChart.dispose()
            this.revenueTrendChart && this.revenueTrendChart.dispose()
            this.bookingTrendChart = null
            this.payPieChart = null
            this.topVenueChart = null
            this.revenueTrendChart = null
        },
        handleResize() {
            this.bookingTrendChart && this.bookingTrendChart.resize()
            this.payPieChart && this.payPieChart.resize()
            this.topVenueChart && this.topVenueChart.resize()
            this.revenueTrendChart && this.revenueTrendChart.resize()
        },

        async reloadAll() {
            if (!this.dateRange || this.dateRange.length !== 2) return
            this.loading = true
            try {
                await Promise.all([
                    this.fetchBookingTrend(),
                    this.fetchTopVenue(),
                    this.fetchPayRatio(),
                    this.fetchRevenueTrend()
                ])
            } finally {
                this.loading = false
            }
        },

        // 1) 预约趋势
        async fetchBookingTrend() {
            const [startDate, endDate] = this.dateRange
            const res = await this.$axios.get('/stat/bookingTrend', {
                params: { rangeType: this.rangeType, startDate, endDate }
            })
            const body = res.data
            if (!body || body.code !== 1) {
                this.$message.error((body && body.msg) || '预约趋势加载失败')
                return
            }
            this.renderBookingTrend(body.data || { x: [], y: [] })
        },

        // 2) Top 场馆排行
        async fetchTopVenue() {
            const [startDate, endDate] = this.dateRange
            const res = await this.$axios.get('/stat/topVenue', {
                params: { startDate, endDate, topN: 10 }
            })
            const body = res.data
            if (!body || body.code !== 1) {
                this.$message.error((body && body.msg) || 'Top 场馆加载失败')
                return
            }
            this.renderTopVenue(body.data || { names: [], counts: [] })
        },

        // 3) 支付占比
        async fetchPayRatio() {
            const [startDate, endDate] = this.dateRange
            const res = await this.$axios.get('/stat/payRatio', {
                params: { startDate, endDate }
            })
            const body = res.data
            if (!body || body.code !== 1) {
                this.$message.error((body && body.msg) || '支付占比加载失败')
                return
            }
            this.renderPayPie(body.data || { paid: 0, unpaid: 0 })
        },

        //4) 收入趋势
        async fetchRevenueTrend() {
            const [startDate, endDate] = this.dateRange
            // 收入一般不做“按周”，这里简单：day/month 两种；week 就按 day 画也行
            const rt = (this.rangeType === 'month') ? 'month' : 'day'
            const res = await this.$axios.get('/stat/revenueTrend', {
                params: { rangeType: rt, startDate, endDate }
            })
            const body = res.data
            if (!body || body.code !== 1) {
                this.$message.error((body && body.msg) || '收入趋势加载失败')
                return
            }
            this.renderRevenueTrend(body.data || { x: [], y: [] })
        },

        // ====== render ======
        renderBookingTrend(data) {
            const x = Array.isArray(data.x) ? data.x : []
            const y = Array.isArray(data.y) ? data.y : []
            this.bookingTrendChart.setOption({
                tooltip: { trigger: 'axis' },
                grid: { left: 40, right: 20, top: 30, bottom: 40 },
                xAxis: { type: 'category', data: x },
                yAxis: { type: 'value' },
                series: [{ type: 'line', data: y, smooth: true }]
            })
        },

        renderTopVenue(data) {
            const names = Array.isArray(data.names) ? data.names : []
            const counts = Array.isArray(data.counts) ? data.counts : []
            this.topVenueChart.setOption({
                tooltip: { trigger: 'axis' },
                grid: { left: 90, right: 20, top: 30, bottom: 30 },
                xAxis: { type: 'value' },
                yAxis: { type: 'category', data: names, axisLabel: { interval: 0 } },
                series: [{ type: 'bar', data: counts }]
            })
        },

        renderPayPie(data) {
            const paid = Number(data.paid || 0)
            const unpaid = Number(data.unpaid || 0)
            this.payPieChart.setOption({
                tooltip: { trigger: 'item' },
                legend: { bottom: 0 },
                series: [
                    {
                        type: 'pie',
                        radius: ['35%', '60%'],
                        data: [
                            { name: '支付成功', value: paid },
                            { name: '未支付/失败', value: unpaid }
                        ]
                    }
                ]
            })
        },

        renderRevenueTrend(data) {
            const x = Array.isArray(data.x) ? data.x : []
            const y = Array.isArray(data.y) ? data.y : []
            this.revenueTrendChart.setOption({
                tooltip: { trigger: 'axis' },
                grid: { left: 50, right: 20, top: 30, bottom: 40 },
                xAxis: { type: 'category', data: x },
                yAxis: { type: 'value' },
                series: [{ type: 'line', data: y, smooth: true }]
            })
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

.toolbar {
    display: flex;
    align-items: center;
}

.block-title {
    font-size: 13px;
    font-weight: 700;
    color: #303133;
    margin-bottom: 10px;
}

.hint {
    color: #909399;
    font-size: 12px;
    margin: -6px 0 10px 0;
}

.chart {
    width: 100%;
    height: 320px;
}
</style>
