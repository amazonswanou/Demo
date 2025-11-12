<template>
  <div class="login-page">
    <!-- 背景粒子效果 -->
    <div class="particles" id="particles"></div>

    <!-- 登录容器 -->
    <div class="login-container">
      <!-- 左侧装饰区域 -->
      <div class="login-decoration">
        <div class="decoration-circle circle-1"></div>
        <div class="decoration-circle circle-2"></div>
        <div class="decoration-circle circle-3"></div>
        
        <div class="decoration-content">
          <div class="decoration-icon">
            <el-icon size="140"><Lock /></el-icon>
          </div>
          <h1 class="decoration-title">欢迎回来</h1>
          <p class="decoration-subtitle">
            登录您的账户，开启全新体验<br>
            安全、快速、便捷的登录方式
          </p>
        </div>
      </div>

      <!-- 右侧登录表单 -->
      <div class="login-form-container">
        <div class="login-header">
          <h2 class="login-title">用户登录</h2>
          <p class="login-subtitle">请选择登录方式</p>
        </div>

        <!-- 登录方式切换 -->
        <div class="login-tabs">
          <div 
            class="tab-item" 
            :class="{ active: activeTab === 'account' }"
            @click="switchTab('account')"
          >
            <el-icon><User /></el-icon> 账号登录
          </div>
          <div 
            class="tab-item" 
            :class="{ active: activeTab === 'phone' }"
            @click="switchTab('phone')"
          >
            <el-icon><Phone /></el-icon> 手机登录
          </div>
        </div>

        <!-- 表单内容区域 - 固定高度容器 -->
        <div class="form-content-wrapper">
          <!-- 账号登录表单 -->
          <transition name="fade" mode="out-in">
            <div v-if="activeTab === 'account'" class="login-form account-form" key="account">
              <div class="form-item">
                <el-input 
                  v-model="accountForm.username"
                  placeholder="请输入用户名/邮箱"
                  size="large"
                  clearable>
                  <template #prefix>
                    <el-icon class="input-icon"><User /></el-icon>
                  </template>
                </el-input>
              </div>

              <div class="form-item">
                <el-input 
                  v-model="accountForm.password"
                  type="password"
                  placeholder="请输入密码"
                  size="large"
                  show-password
                  clearable>
                  <template #prefix>
                    <el-icon class="input-icon"><Lock /></el-icon>
                  </template>
                </el-input>
              </div>

              <!-- 验证码输入框 -->
              <div class="form-item">
                <div class="captcha-wrapper">
                  <el-input 
                    v-model="accountForm.captcha"
                    placeholder="请输入验证码"
                    size="large"
                    maxlength="4"
                    clearable
                    @keyup.enter="handleAccountLogin">
                    <template #prefix>
                      <el-icon class="input-icon"><Picture /></el-icon>
                    </template>
                  </el-input>
                  <div class="captcha-canvas" @click="refreshCaptcha" title="点击刷新验证码">
                    <canvas ref="captchaCanvas" width="120" height="52"></canvas>
                  </div>
                </div>
              </div>

              <div class="form-options">
                <el-checkbox v-model="accountForm.remember">记住密码</el-checkbox>
                <a href="#" class="forget-password" @click.prevent="handleForgetPassword">忘记密码？</a>
              </div>

              <button type="button" class="login-btn" @click="handleAccountLogin">
                登录
              </button>
            </div>

            <!-- 手机号登录表单 -->
            <div v-else class="login-form phone-form" key="phone">
              <div class="form-item">
                <el-input 
                  v-model="phoneForm.phone"
                  placeholder="请输入手机号"
                  size="large"
                  maxlength="11"
                  clearable>
                  <template #prefix>
                    <el-icon class="input-icon"><Phone /></el-icon>
                  </template>
                </el-input>
              </div>

              <div class="form-item">
                <div class="code-input-group">
                  <el-input 
                    v-model="phoneForm.code"
                    placeholder="请输入验证码"
                    size="large"
                    maxlength="6">
                    <template #prefix>
                      <el-icon class="input-icon"><Message /></el-icon>
                    </template>
                  </el-input>
                  <button 
                    type="button" 
                    class="code-btn" 
                    :disabled="codeButtonDisabled"
                    @click="sendCode"
                  >
                    {{ codeButtonText }}
                  </button>
                </div>
              </div>

              <!-- 占位元素，保持高度一致 -->
              <div class="form-placeholder"></div>

              <button type="button" class="login-btn" @click="handlePhoneLogin">
                登录
              </button>
            </div>
          </transition>
        </div>

        <!-- 分割线 -->
        <div class="divider">
          <span>其他登录方式</span>
        </div>

        <!-- 第三方登录 -->
        <div class="social-login">
          <div class="social-btn wechat" title="微信登录" @click="handleSocialLogin('wechat')">
            <el-icon><ChatDotRound /></el-icon>
          </div>
          <div class="social-btn qq" title="QQ登录" @click="handleSocialLogin('qq')">
            <el-icon><Message /></el-icon>
          </div>
          <div class="social-btn github" title="GitHub登录" @click="handleSocialLogin('github')">
            <el-icon><Link /></el-icon>
          </div>
        </div>

        <!-- 注册链接 -->
        <div class="register-link">
          还没有账号？<a href="#" @click.prevent="handleRegister">立即注册</a>
        </div>
      </div>
    </div>

    <!-- 加载遮罩 -->
    <div class="loading-overlay" v-show="loading">
      <el-loading></el-loading>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted, nextTick } from 'vue'
import { ElMessage, ElLoading } from 'element-plus'
import { 
  User, 
  Lock, 
  Phone, 
  Message, 
  ChatDotRound, 
  Link,
  Picture
} from '@element-plus/icons-vue'

// 响应式数据
const activeTab = ref<'account' | 'phone'>('account')
const loading = ref(false)
const countdown = ref(0)

// 验证码相关
const captchaCanvas = ref<HTMLCanvasElement | null>(null)
const captchaText = ref('')

// 账号登录表单数据
const accountForm = reactive({
  username: '',
  password: '',
  captcha: '',
  remember: false
})

// 手机登录表单数据
const phoneForm = reactive({
  phone: '',
  code: ''
})

// 计算属性
const codeButtonDisabled = computed(() => {
  return !phoneForm.phone || !validatePhone(phoneForm.phone) || countdown.value > 0
})

const codeButtonText = computed(() => {
  if (countdown.value > 0) {
    return `${countdown.value}秒后重试`
  }
  return '获取验证码'
})

// 方法
const validatePhone = (phone: string) => {
  const phoneReg = /^1[3-9]\d{9}$/
  return phoneReg.test(phone)
}

const switchTab = (tab: 'account' | 'phone') => {
  activeTab.value = tab
  // 切换到账号登录时刷新验证码
  if (tab === 'account') {
    nextTick(() => {
      refreshCaptcha()
    })
  }
}

// 生成验证码
const generateCaptcha = (length = 4) => {
  const chars = 'ABCDEFGHJKLMNPQRSTUVWXYZabcdefghijkmnpqrstuvwxyz23456789'
  let result = ''
  for (let i = 0; i < length; i++) {
    result += chars.charAt(Math.floor(Math.random() * chars.length))
  }
  return result
}

// 绘制验证码
const drawCaptcha = () => {
  const canvas = captchaCanvas.value
  if (!canvas) return
  
  const ctx = canvas.getContext('2d')
  if (!ctx) return
  
  // 清空画布
  ctx.clearRect(0, 0, canvas.width, canvas.height)
  
  // 设置背景
  ctx.fillStyle = '#f8f9fa'
  ctx.fillRect(0, 0, canvas.width, canvas.height)
  
  // 绘制干扰线
  for (let i = 0; i < 4; i++) {
    ctx.beginPath()
    ctx.moveTo(Math.random() * canvas.width, Math.random() * canvas.height)
    ctx.lineTo(Math.random() * canvas.width, Math.random() * canvas.height)
    ctx.strokeStyle = `rgba(${Math.random() * 255}, ${Math.random() * 255}, ${Math.random() * 255}, 0.3)`
    ctx.lineWidth = 1
    ctx.stroke()
  }
  
  // 绘制干扰点
  for (let i = 0; i < 30; i++) {
    ctx.beginPath()
    ctx.arc(
      Math.random() * canvas.width,
      Math.random() * canvas.height,
      1,
      0,
      2 * Math.PI
    )
    ctx.fillStyle = `rgba(${Math.random() * 255}, ${Math.random() * 255}, ${Math.random() * 255}, 0.5)`
    ctx.fill()
  }
  
  // 绘制验证码文字
  ctx.font = 'bold 24px Arial'
  ctx.fillStyle = '#333'
  ctx.textAlign = 'center'
  ctx.textBaseline = 'middle'
  
  // 每个字符随机位置和颜色
  const chars = captchaText.value.split('')
  chars.forEach((char, index) => {
    const x = (canvas.width / (chars.length + 1)) * (index + 1)
    const y = canvas.height / 2 + (Math.random() - 0.5) * 10
    const rotation = (Math.random() - 0.5) * 0.4
    
    ctx.save()
    ctx.translate(x, y)
    ctx.rotate(rotation)
    ctx.fillStyle = `hsl(${Math.random() * 60 + 200}, 70%, 50%)`
    ctx.fillText(char, 0, 0)
    ctx.restore()
  })
}

// 刷新验证码
const refreshCaptcha = () => {
  captchaText.value = generateCaptcha()
  nextTick(() => {
    drawCaptcha()
  })
}

const handleAccountLogin = async () => {
  if (!accountForm.username) {
    ElMessage.warning('请输入用户名或邮箱')
    return
  }
  if (!accountForm.password) {
    ElMessage.warning('请输入密码')
    return
  }
  if (!accountForm.captcha) {
    ElMessage.warning('请输入验证码')
    return
  }
  
  // 验证验证码
  if (accountForm.captcha.toLowerCase() !== captchaText.value.toLowerCase()) {
    ElMessage.error('验证码错误，请重新输入')
    refreshCaptcha()
    accountForm.captcha = ''
    return
  }

  loading.value = true
  
  // 模拟登录请求
  setTimeout(() => {
    loading.value = false
    ElMessage.success('登录成功！')
    console.log('账号登录数据:', accountForm)
    // 这里可以添加路由跳转逻辑
    // router.push('/dashboard')
  }, 1500)
}

const handlePhoneLogin = async () => {
  if (!validatePhone(phoneForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }
  if (!phoneForm.code || phoneForm.code.length !== 6) {
    ElMessage.warning('请输入6位验证码')
    return
  }

  loading.value = true

  setTimeout(() => {
    loading.value = false
    ElMessage.success('登录成功！')
    console.log('手机登录数据:', phoneForm)
    // 这里可以添加路由跳转逻辑
    // router.push('/dashboard')
  }, 1500)
}

const sendCode = () => {
  if (!validatePhone(phoneForm.phone)) {
    ElMessage.warning('请输入正确的手机号')
    return
  }

  // 开始倒计时
  countdown.value = 60
  const timer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(timer)
    }
  }, 1000)

  ElMessage.success('验证码已发送')
  console.log('验证码发送到:', phoneForm.phone)
}

const handleForgetPassword = () => {
  ElMessage.info('密码重置功能开发中...')
}

const handleSocialLogin = (platform: string) => {
  ElMessage.info(`${platform} 登录功能开发中...`)
}

const handleRegister = () => {
  ElMessage.info('注册功能开发中...')
}

// 生成背景粒子
const createParticles = () => {
  const particlesContainer = document.getElementById('particles')
  if (!particlesContainer) return
  
  const particleCount = 30 // 移动端减少粒子数量

  for (let i = 0; i < particleCount; i++) {
    const particle = document.createElement('div')
    particle.className = 'particle'
    particle.style.left = Math.random() * 100 + '%'
    particle.style.animationDelay = Math.random() * 15 + 's'
    particle.style.animationDuration = (15 + Math.random() * 10) + 's'
    particlesContainer.appendChild(particle)
  }
}

// 生命周期
onMounted(() => {
  createParticles()
  // 初始化验证码
  nextTick(() => {
    refreshCaptcha()
  })
})
</script>

<style scoped>
.login-page {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', 'Helvetica Neue', Helvetica, Arial, sans-serif;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  position: relative;
  padding: 15px; /* 移动端增加padding */
}

/* 背景动画粒子 */
.particles {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  overflow: hidden;
}

.particle {
  position: absolute;
  width: 4px;
  height: 4px;
  background: rgba(255, 255, 255, 0.5);
  border-radius: 50%;
  animation: float 15s infinite linear;
}

@keyframes float {
  0% {
    transform: translateY(100vh) translateX(0);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100vh) translateX(100px);
    opacity: 0;
  }
}

/* 登录容器 */
.login-container {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 1200px;
  min-height: 650px;
  max-height: 90vh;
  background: rgba(255, 255, 255, 0.95);
  border-radius: 20px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.3);
  display: flex;
  overflow: hidden;
  backdrop-filter: blur(10px);
  animation: slideIn 0.6s ease-out;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 左侧装饰区域 */
.login-decoration {
  flex: 1.2;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: white;
  padding: 50px;
  position: relative;
  overflow: hidden;
}

.decoration-content {
  text-align: center;
  z-index: 2;
  max-width: 400px;
}

.decoration-title {
  font-size: 36px;
  font-weight: bold;
  margin-bottom: 25px;
  animation: fadeInUp 0.8s ease-out;
}

.decoration-subtitle {
  font-size: 18px;
  opacity: 0.9;
  line-height: 1.8;
  animation: fadeInUp 0.8s ease-out 0.2s both;
}

@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.decoration-icon {
  font-size: 140px;
  margin-bottom: 35px;
  opacity: 0.3;
  animation: pulse 3s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% {
    transform: scale(1);
  }
  50% {
    transform: scale(1.05);
  }
}

/* 装饰圆形 */
.decoration-circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 250px;
  height: 250px;
  top: -125px;
  right: -125px;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -100px;
  left: -100px;
}

.circle-3 {
  width: 120px;
  height: 120px;
  top: 50%;
  left: -60px;
}

/* 右侧登录表单区域 */
.login-form-container {
  flex: 1;
  padding: 50px 60px;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  max-height: 90vh;
  min-width: 450px;
}

.login-header {
  text-align: center;
  margin-bottom: 35px;
  flex-shrink: 0;
}

.login-title {
  font-size: 30px;
  font-weight: bold;
  color: #333;
  margin-bottom: 12px;
}

.login-subtitle {
  color: #666;
  font-size: 15px;
}

/* 登录方式切换 */
.login-tabs {
  display: flex;
  justify-content: center;
  margin-bottom: 35px;
  background: #f5f7fa;
  border-radius: 10px;
  padding: 4px;
  flex-shrink: 0;
}

.tab-item {
  flex: 1;
  padding: 12px;
  text-align: center;
  cursor: pointer;
  border-radius: 8px;
  transition: all 0.3s ease;
  font-weight: 500;
  color: #666;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 15px;
}

.tab-item.active {
  background: white;
  color: #667eea;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
}

/* 表单内容区域 */
.form-content-wrapper {
  flex: 1;
  min-height: 350px;
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
}

/* 表单样式 */
.login-form {
  width: 100%;
  position: absolute;
  top: 50%;
  left: 0;
  right: 0;
  transform: translateY(-50%);
}

.account-form {
  height: 310px;
}

.phone-form {
  height: 260px;
}

.form-item {
  margin-bottom: 24px;
}

.form-placeholder {
  height: 44px;
}

:deep(.el-input) {
  --el-input-height: 52px;
}

:deep(.el-input__wrapper) {
  border-radius: 10px;
  padding: 0 18px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.05);
  transition: all 0.3s ease;
}

:deep(.el-input__wrapper:hover) {
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

:deep(.el-input__wrapper.is-focus) {
  box-shadow: 0 0 0 2px rgba(102, 126, 234, 0.2);
}

.input-icon {
  color: #999;
  margin-right: 10px;
  font-size: 18px;
}

/* 验证码输入框组 */
.captcha-wrapper {
  display: flex;
  gap: 12px;
  align-items: center;
}

.captcha-wrapper :deep(.el-input) {
  flex: 1;
}

.captcha-canvas {
  border: 1px solid #dcdfe6;
  border-radius: 10px;
  cursor: pointer;
  height: 52px;
  display: flex;
  align-items: center;
  justify-content: center;
  min-width: 120px;
  transition: all 0.3s ease;
  background: #f8f9fa;
}

.captcha-canvas:hover {
  border-color: #667eea;
  box-shadow: 0 2px 8px rgba(102, 126, 234, 0.2);
  transform: translateY(-1px);
}

.captcha-canvas canvas {
  border-radius: 8px;
}

/* 验证码输入框组 */
.code-input-group {
  display: flex;
  gap: 12px;
}

.code-input-group :deep(.el-input) {
  flex: 1;
}

.code-btn {
  min-width: 130px;
  height: 52px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
  font-weight: 500;
  transition: all 0.3s ease;
  cursor: pointer;
  flex-shrink: 0;
  font-size: 15px;
}

.code-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.4);
}

.code-btn:disabled {
  background: #ccc;
  cursor: not-allowed;
  transform: none;
}

/* 记住密码和忘记密码 */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
  height: 44px;
}

.forget-password {
  color: #667eea;
  text-decoration: none;
  font-size: 15px;
  transition: color 0.3s ease;
}

.forget-password:hover {
  color: #764ba2;
}

/* 登录按钮 */
.login-btn {
  width: 100%;
  height: 52px;
  border-radius: 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: white;
  font-size: 17px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  position: relative;
  overflow: hidden;
}

.login-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.4);
}

.login-btn:active {
  transform: translateY(0);
}

.login-btn::before {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  width: 0;
  height: 0;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.3);
  transform: translate(-50%, -50%);
  transition: width 0.6s, height 0.6s;
}

.login-btn:active::before {
  width: 300px;
  height: 300px;
}

/* 分割线 */
.divider {
  display: flex;
  align-items: center;
  margin: 30px 0;
  color: #999;
  font-size: 15px;
  flex-shrink: 0;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: #e0e0e0;
}

.divider span {
  padding: 0 20px;
}

/* 第三方登录 */
.social-login {
  display: flex;
  justify-content: center;
  gap: 25px;
  flex-shrink: 0;
}

.social-btn {
  width: 52px;
  height: 52px;
  border-radius: 50%;
  border: 1px solid #e0e0e0;
  background: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s ease;
  font-size: 22px;
}

.social-btn:hover {
  transform: translateY(-3px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.1);
}

.social-btn.wechat {
  color: #07c160;
}

.social-btn.qq {
  color: #12b7f5;
}

.social-btn.github {
  color: #333;
}

/* 注册链接 */
.register-link {
  text-align: center;
  margin-top: 25px;
  color: #666;
  font-size: 15px;
  flex-shrink: 0;
}

.register-link a {
  color: #667eea;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s ease;
}

.register-link a:hover {
  color: #764ba2;
}

/* 加载遮罩 */
.loading-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(255, 255, 255, 0.9);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9999;
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

/* 响应式设计 - 平板端 */
@media (max-width: 1024px) {
  .login-container {
    max-width: 900px;
  }
  
  .login-decoration {
    padding: 40px;
  }
  
  .login-form-container {
    padding: 40px 45px;
  }
}

/* 响应式设计 - 手机端 */
@media (max-width: 768px) {
  .login-page {
    padding: 10px;
  }

  .login-container {
    flex-direction: column;
    height: auto;
    max-height: none;
    max-width: 100%;
    width: 100%;
    min-height: auto;
    border-radius: 15px;
  }

  .login-decoration {
    display: none;
  }

  .login-form-container {
    padding: 30px 25px;
    max-height: none;
    min-width: auto;
    width: 100%;
  }

  .login-header {
    margin-bottom: 25px;
  }

  .login-title {
    font-size: 26px;
  }

  .login-subtitle {
    font-size: 14px;
  }

  .login-tabs {
    margin-bottom: 25px;
  }

  .tab-item {
    padding: 10px;
    font-size: 14px;
    gap: 6px;
  }

  .form-content-wrapper {
    min-height: auto;
    flex: none;
  }

  .account-form {
    height: auto;
    position: static;
    transform: none;
  }

  .phone-form {
    height: auto;
    position: static;
    transform: none;
  }

  .form-item {
    margin-bottom: 20px;
  }

  :deep(.el-input) {
    --el-input-height: 48px;
  }

  :deep(.el-input__wrapper) {
    padding: 0 15px;
  }

  .input-icon {
    font-size: 16px;
    margin-right: 8px;
  }

  .captcha-canvas {
    height: 48px;
    min-width: 100px;
  }

  .code-btn {
    height: 48px;
    font-size: 14px;
    min-width: 110px;
  }

  .login-btn {
    height: 48px;
    font-size: 16px;
  }

  .form-options {
    margin-bottom: 25px;
    font-size: 14px;
  }

  .forget-password {
    font-size: 14px;
  }

  .code-input-group {
    flex-direction: column;
    gap: 12px;
  }

  .code-btn {
    width: 100%;
  }

  .captcha-wrapper {
    flex-direction: column;
    gap: 12px;
  }

  .captcha-canvas {
    width: 100%;
    align-self: center;
  }

  .divider {
    margin: 25px 0;
    font-size: 14px;
  }

  .social-login {
    gap: 20px;
  }

  .social-btn {
    width: 48px;
    height: 48px;
    font-size: 20px;
  }

  .register-link {
    margin-top: 20px;
    font-size: 14px;
  }
}

/* 响应式设计 - 小屏手机 */
@media (max-width: 480px) {
  .login-page {
    padding: 8px;
  }

  .login-container {
    border-radius: 12px;
  }

  .login-form-container {
    padding: 25px 20px;
  }

  .login-title {
    font-size: 24px;
  }

  .login-subtitle {
    font-size: 13px;
  }

  .login-header {
    margin-bottom: 20px;
  }

  .login-tabs {
    margin-bottom: 20px;
  }

  .tab-item {
    padding: 8px;
    font-size: 13px;
  }

  .form-item {
    margin-bottom: 18px;
  }

  :deep(.el-input) {
    --el-input-height: 44px;
  }

  :deep(.el-input__wrapper) {
    padding: 0 12px;
  }

  .input-icon {
    font-size: 15px;
    margin-right: 6px;
  }

  .captcha-canvas {
    height: 44px;
    min-width: 90px;
  }

  .captcha-canvas canvas {
    width: 90px !important;
    height: 44px !important;
  }

  .code-btn {
    height: 44px;
    font-size: 13px;
    min-width: 100px;
  }

  .login-btn {
    height: 44px;
    font-size: 15px;
  }

  .form-options {
    margin-bottom: 20px;
    font-size: 13px;
  }

  .forget-password {
    font-size: 13px;
  }

  .divider {
    margin: 20px 0;
    font-size: 13px;
  }

  .divider span {
    padding: 0 15px;
  }

  .social-login {
    gap: 15px;
  }

  .social-btn {
    width: 44px;
    height: 44px;
    font-size: 18px;
  }

  .register-link {
    margin-top: 18px;
    font-size: 13px;
  }
}

/* 响应式设计 - 超小屏手机 */
@media (max-width: 360px) {
  .login-page {
    padding: 5px;
  }

  .login-form-container {
    padding: 20px 15px;
  }

  .login-title {
    font-size: 22px;
  }

  .form-item {
    margin-bottom: 15px;
  }

  :deep(.el-input) {
    --el-input-height: 42px;
  }

  .captcha-canvas {
    height: 42px;
    min-width: 80px;
  }

  .captcha-canvas canvas {
    width: 80px !important;
    height: 42px !important;
  }

  .code-btn {
    height: 42px;
    font-size: 12px;
    min-width: 90px;
  }

  .login-btn {
    height: 42px;
    font-size: 14px;
  }

  .social-btn {
    width: 40px;
    height: 40px;
    font-size: 16px;
  }
}

/* 横屏手机适配 */
@media screen and (max-height: 600px) and (orientation: landscape) {
  .login-page {
    padding: 10px;
  }

  .login-container {
    min-height: auto;
    max-height: 95vh;
  }

  .login-form-container {
    padding: 20px 25px;
  }

  .login-header {
    margin-bottom: 15px;
  }

  .login-title {
    font-size: 22px;
    margin-bottom: 8px;
  }

  .form-content-wrapper {
    min-height: auto;
  }

  .form-item {
    margin-bottom: 15px;
  }

  :deep(.el-input) {
    --el-input-height: 40px;
  }

  .captcha-canvas {
    height: 40px;
  }

  .code-btn {
    height: 40px;
  }

  .login-btn {
    height: 40px;
  }

  .divider {
    margin: 15px 0;
  }

  .social-login {
    gap: 15px;
  }

  .social-btn {
    width: 40px;
    height: 40px;
  }
}

/* 滚动条样式 */
.login-form-container::-webkit-scrollbar {
  width: 4px;
}

.login-form-container::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 2px;
}

.login-form-container::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 2px;
}

.login-form-container::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}

/* 触摸设备优化 */
@media (hover: none) and (pointer: coarse) {
  .captcha-canvas:hover {
    transform: none;
  }

  .social-btn:hover {
    transform: none;
  }

  .login-btn:hover {
    transform: none;
  }

  .code-btn:hover {
    transform: none;
  }
}
</style>
