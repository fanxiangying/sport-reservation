<template>
    <div>
        <h1>支付宝沙箱支付</h1> <br> <br>
        <div>
            <el-input style="width: 300px;" placeholder="请输入要支付的金额" v-model="pay.totalAmount" disabled>
                <template slot="prepend">支付金额</template>
            </el-input>
        </div>
        <div>
            <el-input style="width: 300px;" placeholder="请输入支付主题" v-model="pay.subject">
                <template slot="prepend">订单号</template>
            </el-input>
        </div>
        <el-button type="primary" @click="payHandler">点击支付</el-button>
        <div v-html="alipayForm"></div>
    </div>
</template>

<script>
export default {
    data() {
        return {
            pay: {
                orderNo: '',
                userId: null,
                totalAmount: 0,//总金额
                subject: '',//主题，我把订单号写入这个位置
                returnUrl: ''//回调地址 , 当前的地址
            },
            // 调用成功支付表的回调表单
            alipayForm: null
        }
    },
    methods: {
        //支付的接口
        payHandler() {
            if (!this.pay.orderNo || !this.pay.userId) {
                this.$message.error("缺少订单号或用户信息，请重新进入支付页");
                return;
            }
            this.$axios.post("/alipay/pay", {
                orderNo: this.pay.orderNo,
                userId: this.pay.userId
            }).then(res => {
                // 用户跳转到支付宝支付页面或显示支付二维码
                console.log(res.data);
                if (res.data.code == 1) {
                    console.log(res);
                    //创建一个窗口提交支付表单
                    const newWin = window.open("", "_blank");
                    newWin.document.write(res.data.data);
                    newWin.document.close();
                } else {
                    this.$message.error(res.data.msg || "拉起支付失败");
                }
            }).catch(() => {
                this.$message.error("网络异常");
            })
        }
    },
    created() {
        const { orderNo, amount } = this.$route.query;
        try {
            const u = JSON.parse(localStorage.getItem('user') || 'null')
            this.pay.userId = u && u.id ? u.id : null
        } catch (e) {
            this.pay.userId = null
        }
        if (orderNo) {
            this.pay.orderNo = orderNo;
            this.pay.totalAmount = amount || 0;
            this.pay.subject = `体育场馆预约订单-${orderNo}`;
        }
    }
}
</script>

<style></style>