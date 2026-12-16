<template>
    <div class="register-container">
        <div class="register-box">
            <h2 class="title">用户注册</h2>
            <el-form ref="registerForm" :model="form" :rules="rules" label-width="0">
                <el-form-item prop="phone">
                    <el-input v-model="form.phone" placeholder="请输入手机号" prefix-icon="el-icon-phone" />
                </el-form-item>
                <el-form-item>
                    <el-input v-model="form.account" placeholder="请输入账号" prefix-icon="el-icon-user" />
                </el-form-item>
                <el-form-item prop="pwd">
                    <el-input v-model="form.pwd" type="password" placeholder="请输入密码" prefix-icon="el-icon-lock" />
                </el-form-item>
                <el-form-item prop="confirmPwd">
                    <el-input v-model="form.confirmPwd" type="password" placeholder="请确认密码"
                        prefix-icon="el-icon-lock" />
                </el-form-item>
                <el-form-item>
                    <el-input v-model="form.realName" placeholder="请输入真实姓名" prefix-icon="el-icon-edit" />
                </el-form-item>
                <el-form-item>
                    <el-input v-model="form.nickname" placeholder="请输入昵称（可选）" prefix-icon="el-icon-edit" />
                </el-form-item>

                <!-- 验证码 -->
                <el-form-item prop="code">
                    <el-row :gutter="10">
                        <el-col :span="14">
                            <el-input v-model="form.code" placeholder="验证码" />
                        </el-col>
                        <el-col :span="10">
                            <img :src="codeUrl" @click="refreshCode"
                                style="cursor:pointer; width:100%; height:40px; border-radius:4px;" />
                        </el-col>
                    </el-row>
                </el-form-item>
                <el-form-item>
                    <el-button type="primary" style="width:100%;" @click="register">
                        注册
                    </el-button>
                </el-form-item>
                <el-form-item style="text-align:center; margin-bottom:0;">
                    <el-link type="primary" :underline="false" @click="$router.push('/login')">
                        已有账号？去登录
                    </el-link>
                </el-form-item>
            </el-form>
        </div>
    </div>
</template>

<script>
export default {
    data() {
        const validateConfirmPwd = (rule, value, callback) => {
            if (!value) {
                callback(new Error('请确认密码'));
            } else if (value !== this.form.pwd) {
                callback(new Error('两次输入的密码不一致'));
            } else {
                callback();
            }
        };
        return {
            form: {
                phone: '',
                account: '',
                pwd: '',
                confirmPwd: '',
                realName: '',
                nickname: '',
                code: ''
            },
            rules: {
                phone: [
                    { required: true, message: '请输入手机号', trigger: 'blur' },
                    { pattern: /^1[3-9]\d{9}$/, message: '手机号格式不正确', trigger: 'blur' }
                ],
                pwd: [
                    { required: true, message: '请输入密码', trigger: 'blur' },
                    { min: 6, max: 16, message: '密码长度为 6-16 位', trigger: 'change' }
                ],
                confirmPwd: [
                    { required: true, message: '请确认密码', trigger: 'blur' },
                    { validator: validateConfirmPwd, trigger: 'change' }
                ],
                code: [
                    { required: true, message: '请输入验证码', trigger: 'blur' }
                ]
            },
            codeUrl: '/api/user/getCode'
        }
    },
    methods: {
        refreshCode() {
            this.codeUrl = '/api/user/getCode?t=' + new Date().getTime();
        },
        register() {
            this.$refs.registerForm.validate(valid => {
                if (!valid) {
                    return;
                }
                this.$axios.get('/user/register', {
                    params: this.form
                }).then(res => {
                    if (res.data.code === 1) {
                        this.$message.success('注册成功，请登录');
                        this.$router.push('/login');
                    } else {
                        this.$message.error(res.data.msg || '注册失败');
                        this.refreshCode();
                    }
                });
            })
        }
    },
    mounted() {
        this.refreshCode();
    },
    watch: {
        'form.pwd'() {
            this.$nextTick(() => {
                this.$refs.registerForm && this.$refs.registerForm.validateField('confirmPwd');
            });
        }
    }
}
</script>

<style scoped>
.register-container {
    height: 100vh;
    background-color: #f5f7fa;
    display: flex;
    justify-content: center;
    align-items: center;
    background-image: url('@/assets/sport.jpg');
    background-size: cover;                 /* 背景图覆盖整个容器 */
    background-position: center;
}

.register-box {
    width: 380px;
    padding: 20px 30px;
    background-color: #fff;
    border-radius: 6px;
    box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.title {
    text-align: center;
    margin-bottom: 30px;
    color: #333;
}
</style>