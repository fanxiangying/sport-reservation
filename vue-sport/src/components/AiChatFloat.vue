<template>
    <div>
        <!-- 悬浮按钮 -->
        <div class="ai-fab" @click="open = true">
            <i class="el-icon-chat-dot-round"></i>
        </div>

        <!-- 弹窗 -->
        <el-dialog title="AI 客服" :visible.sync="open" width="520px" top="10vh" :close-on-click-modal="false"
            class="ai-dialog">
            <div class="ai-chat">
                <div class="ai-msg-list" ref="list">
                    <div v-for="(m, idx) in messages" :key="idx" class="ai-msg-row" :class="m.role">
                        <div class="ai-bubble">
                            <div class="ai-text">{{ m.text }}</div>
                            <div class="ai-time">{{ m.time }}</div>
                        </div>
                    </div>
                </div>

                <div class="ai-input">
                    <el-input v-model="input" type="textarea" :rows="2" placeholder="请输入问题，如：如何预约？如何取消？"
                        @keydown.enter.native.exact.prevent="send" />
                    <el-button type="primary" :loading="sending" @click="send" style="margin-top:8px;width:100%;">
                        发送
                    </el-button>
                </div>
            </div>

            <span slot="footer" class="dialog-footer">
                <el-button @click="open = false">关闭</el-button>
            </span>
        </el-dialog>

    </div>
</template>

<script>
export default {
    name: 'AiChatFloat',
    data() {
        return {
            open: false,
            input: '',
            sending: false,
            messages: [
                { role: 'bot', text: '你好，我是AI客服～我可以帮你解答预约/取消/支付/评价相关问题。', time: this.now() }
            ]
        }
    },
    watch: {
        open(v) {
            if (v) this.$nextTick(this.scrollBottom)
        }
    },
    methods: {
        now() {
            const d = new Date()
            const pad = (n) => String(n).padStart(2, '0')
            return `${pad(d.getHours())}:${pad(d.getMinutes())}`
        },
        scrollBottom() {
            const el = this.$refs.list
            if (el) el.scrollTop = el.scrollHeight
        },
        async send() {
            const text = (this.input || '').trim()
            if (!text) return
            // 1) 追加用户消息
            this.messages.push({ role: 'user', text, time: this.now() })
            this.input = ''
            this.$nextTick(this.scrollBottom)
            // 2) 请求后端
            this.sending = true
            try {
                const res = await this.$axios.post('/ai/chat', { text })
                const body = res && res.data ? res.data : null
                let reply = ''
                if (body && body.code === 1) {
                    // 你的后端 ResponseDTO.success(reply) => data 就是字符串
                    reply = body.data || ''
                }
                // 后端没返回/返回空，走本地兜底
                if (!reply) {
                    reply = this.localReply(text)
                }
                this.messages.push({ role: 'bot', text: reply, time: this.now() })
            } catch (e) {
                // 网络异常：用本地兜底
                const reply = this.localReply(text)
                this.messages.push({ role: 'bot', text: reply || '网络异常，请稍后再试。', time: this.now() })
            } finally {
                this.sending = false
                this.$nextTick(this.scrollBottom)
            }
        },
        localReply(text) {
            // 你可以把这里当“FAQ规则”
            if (text.includes('预约')) return '去预约：进入【去预约】→选择场馆/场地/日期/时间段→提交生成预约并支付。'
            if (text.includes('取消')) return '取消预约：进入【我的预约】→找到订单→在开始前满足取消规则时可取消，系统会释放时间段。'
            if (text.includes('支付')) return '支付：在订单详情页点击【去支付】跳转支付页面，支付成功后状态会更新。'
            if (text.includes('评价')) return '评价：预约完成后进入订单详情或评价入口填写评分与内容。'
            return '我已收到你的问题～你可以告诉我：你卡在哪一步？（场馆选择/时间段/支付/取消/评价）'
        }
    }
}
</script>

<style scoped>
.ai-fab {
    position: fixed;
    right: 18px;
    bottom: 18px;
    width: 52px;
    height: 52px;
    border-radius: 50%;
    background: #409EFF;
    color: #fff;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 22px;
    cursor: pointer;
    box-shadow: 0 10px 22px rgba(64, 158, 255, 0.35);
    z-index: 9999;
}

.ai-chat {
    height: 100%;
    display: flex;
    flex-direction: column;
}

.ai-msg-list {
    flex: 1;
    overflow: auto;
    padding: 8px 0 12px;
}

.ai-msg-row {
    display: flex;
    padding: 6px 0;
}

.ai-msg-row.user {
    justify-content: flex-end;
}

.ai-msg-row.bot {
    justify-content: flex-start;
}

.ai-bubble {
    max-width: 86%;
    border-radius: 10px;
    padding: 10px 12px;
    line-height: 18px;
    font-size: 13px;
}

.ai-msg-row.user .ai-bubble {
    background: rgba(64, 158, 255, 0.12);
}

.ai-msg-row.bot .ai-bubble {
    background: #f5f7fa;
}

.ai-time {
    margin-top: 6px;
    font-size: 11px;
    color: #909399;
    text-align: right;
}

.ai-input {
    border-top: 1px solid #ebeef5;
    padding-top: 10px;
}

/* 让 dialog 内容区更像聊天窗口 */
.ai-chat {
    height: 520px;
    /* ⭐ 控制弹窗内聊天区域总高度 */
    display: flex;
    flex-direction: column;
}

/* 聊天消息区可滚动 */
.ai-msg-list {
    flex: 1;
    overflow: auto;
    padding: 8px 0 12px;
    border: 1px solid #ebeef5;
    border-radius: 10px;
    padding: 12px;
    background: #fff;
}

/* 输入区固定在下方 */
.ai-input {
    margin-top: 10px;
}
</style>
