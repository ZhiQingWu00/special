<template>
  <div class="auth-page" :style="pageStyle">
    <div class="auth-overlay"></div>
    <div class="auth-shell">
      <section class="left-pane">
        <AuthEyeMascot class="mascot-scene" :mood="mascotMood" />
      </section>

      <section class="right-pane">
        <div class="auth-card register-card">
          <div class="auth-header">
            <h2>创建账号</h2>
            <p>使用邀请码开通后台管理账号</p>
          </div>

          <a-form :model="formState" name="register" :rules="rules" @finish="handleFinish">
            <a-form-item name="username" class="custom-form-item">
              <label class="field-label">账号</label>
              <a-input
                v-model:value="formState.username"
                placeholder="请输入后台登录用户名"
                class="line-input"
                @focus="activeField = 'username'"
                @blur="activeField = ''"
              />
            </a-form-item>

            <a-form-item name="inviteCode" class="custom-form-item">
              <label class="field-label">邀请码</label>
              <a-input
                v-model:value="formState.inviteCode"
                placeholder="请输入邀请码"
                class="line-input"
                @focus="activeField = 'inviteCode'"
                @blur="activeField = ''"
              />
            </a-form-item>

            <a-form-item name="password" class="custom-form-item">
              <label class="field-label">密码</label>
              <a-input
                v-model:value="formState.password"
                type="password"
                placeholder="请输入密码"
                class="line-input"
                @focus="activeField = 'password'"
                @blur="activeField = ''"
              />
            </a-form-item>

            <a-form-item name="confirmPassword" class="custom-form-item">
              <label class="field-label">确认密码</label>
              <a-input
                v-model:value="formState.confirmPassword"
                type="password"
                placeholder="请再次输入密码"
                class="line-input"
                @focus="activeField = 'confirmPassword'"
                @blur="activeField = ''"
              />
            </a-form-item>

            <a-form-item class="submit-item">
              <a-button type="primary" html-type="submit" block :loading="loading" class="auth-button">
                {{ loading ? '提交中...' : '立即开通后台账号  →' }}
              </a-button>
            </a-form-item>
          </a-form>

          <div class="switch-tip">
            <span>已有后台账号</span>
            <router-link to="/login" class="switch-link">去登录</router-link>
          </div>
        </div>
      </section>
    </div>
  </div>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { message } from 'ant-design-vue'
import { useRouter } from 'vue-router'
import request from '../utils/request'
import AuthEyeMascot from '../components/AuthEyeMascot.vue'
import authBg from './background.jpg'

const router = useRouter()

const formState = reactive({
  username: '',
  inviteCode: '',
  password: '',
  confirmPassword: ''
})

const activeField = ref('')
const loading = ref(false)

const pageStyle = computed(() => ({
  '--auth-bg-image': `url(${authBg})`
}))

const mascotMood = computed(() => {
  if (activeField.value === 'password' || activeField.value === 'confirmPassword') {
    return 'alert'
  }
  if (activeField.value) {
    return 'smile'
  }
  return 'idle'
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  inviteCode: [{ required: true, message: '请输入邀请码', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }, { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    ({ getFieldValue }) => ({
      validator(_, value) {
        if (!value || getFieldValue('password') === value) {
          return Promise.resolve()
        }
        return Promise.reject(new Error('两次输入的密码不一致'))
      },
      trigger: 'blur'
    })
  ]
}

const handleFinish = async (values) => {
  loading.value = true
  try {
    const response = await request.post('/api/admin/auth/register-invite', {
      username: values.username,
      password: values.password,
      inviteCode: values.inviteCode
    })
    if (response.success) {
      message.success('后台账号开通成功，请登录')
      router.push('/login')
    } else {
      message.error(response.message || '开通失败')
    }
  } catch (error) {
    message.error('开通失败，请稍后重试')
    console.error('邀请码注册错误:', error)
  } finally {
    loading.value = false
    activeField.value = ''
  }
}
</script>

<style scoped>
.auth-page {
  --text-main: #ffffff;
  --text-muted: rgba(255, 255, 255, 0.72);
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 20px;
  position: relative;
  overflow: hidden;
  background-image: var(--auth-bg-image);
  background-size: cover;
  background-position: center;
  background-repeat: no-repeat;
  font-family: 'PingFang SC', 'Microsoft YaHei', sans-serif;
}

.auth-overlay {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(circle at 20% 20%, rgba(41, 58, 82, 0.22), transparent 42%),
    linear-gradient(120deg, rgba(5, 12, 22, 0.56), rgba(8, 16, 28, 0.68));
}

.auth-shell {
  position: relative;
  z-index: 1;
  width: min(1380px, 100%);
  min-height: min(760px, calc(100vh - 44px));
  display: grid;
  grid-template-columns: minmax(520px, 1fr) minmax(420px, 500px);
  column-gap: clamp(48px, 7vw, 140px);
  align-items: center;
  border-radius: 18px;
  overflow: hidden;
}

.left-pane {
  position: relative;
  display: flex;
  align-items: stretch;
  justify-content: flex-start;
  padding: 10px 0 10px clamp(12px, 2.2vw, 34px);
}

.mascot-scene {
  width: 100%;
  height: 100%;
  transform: scale(1.58) translateX(-24%);
  transform-origin: left center;
}

.right-pane {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  padding: 24px clamp(24px, 3.8vw, 58px) 24px 0;
}

.auth-card {
  width: min(500px, 100%);
  position: relative;
  padding: 42px 34px 30px;
  border-radius: 18px;
  border: 1px solid rgba(255, 255, 255, 0.28);
  background: rgba(15, 23, 36, 0.52);
  backdrop-filter: blur(8px);
  box-shadow: 0 24px 42px rgba(0, 0, 0, 0.32);
}

.auth-header {
  text-align: center;
  margin-bottom: 30px;
}

.auth-header h2 {
  margin: 0;
  color: var(--text-main);
  font-size: 38px;
  letter-spacing: 1px;
  font-weight: 700;
}

.auth-header p {
  margin: 10px 0 0;
  font-size: 14px;
  color: var(--text-muted);
}

.custom-form-item {
  margin-bottom: 14px;
}

.field-label {
  display: block;
  margin-bottom: 8px;
  color: rgba(255, 255, 255, 0.9);
  font-size: 14px;
  font-weight: 500;
}

:deep(.line-input.ant-input),
:deep(.line-input .ant-input) {
  border: none !important;
  border-radius: 10px !important;
  border: 1px solid rgba(255, 255, 255, 0.26) !important;
  box-shadow: none !important;
  background: rgba(255, 255, 255, 0.08) !important;
  height: 44px;
  padding: 0 12px;
  font-size: 15px;
  color: #ffffff;
}

:deep(.line-input.ant-input::placeholder),
:deep(.line-input .ant-input::placeholder) {
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
}

:deep(.line-input.ant-input:focus),
:deep(.line-input .ant-input:focus) {
  border-color: rgba(113, 176, 255, 0.95) !important;
  background: rgba(255, 255, 255, 0.14) !important;
}

.submit-item {
  margin-top: 8px;
  margin-bottom: 18px;
}

.auth-button {
  height: 46px;
  border: none;
  border-radius: 10px;
  background: linear-gradient(90deg, #071226, #153362);
  font-size: 16px;
  letter-spacing: 1px;
}

.auth-button:hover,
.auth-button:focus {
  background: linear-gradient(90deg, #0c2041, #1b4481);
}

.switch-tip {
  text-align: center;
  color: rgba(255, 255, 255, 0.86);
  font-size: 14px;
}

.switch-link {
  color: #a9d0ff;
  margin-left: 8px;
  font-weight: 600;
  text-decoration: none;
}

.switch-link:hover {
  color: #d3e7ff;
}

@media (max-width: 980px) {
  .auth-shell {
    grid-template-columns: minmax(400px, 1fr) minmax(360px, 460px);
    column-gap: clamp(28px, 4vw, 52px);
  }

  .left-pane,
  .right-pane {
    padding: 12px;
  }

  .mascot-scene {
    transform: scale(1.4) translateX(-16%);
  }

  .right-pane {
    justify-content: flex-end;
  }
}

@media (max-width: 760px) {
  .auth-page {
    padding: 12px;
  }

  .auth-shell {
    grid-template-columns: 1fr;
    min-height: auto;
    gap: 8px;
  }

  .left-pane {
    min-height: 280px;
    padding: 8px;
  }

  .mascot-scene {
    transform: scale(1.2) translateX(-8%);
  }

  .right-pane {
    padding: 8px;
    justify-content: center;
  }

  .auth-card {
    width: 100%;
    padding: 28px 20px 22px;
  }

  .auth-header h2 {
    font-size: 32px;
  }
}

:deep(.ant-form-item-explain-error) {
  margin-top: 6px;
}
</style>
