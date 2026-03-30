<template>
  <div class="profile-container">
    <h2>个人中心</h2>
    
    <!-- 用户基本信息 -->
    <div class="profile-info">
      <div class="avatar-section">
          <img 
            :src="(userInfo.avatar ? userInfo.avatar + '?t=' + new Date().getTime() : defaultAvatar.value)" 
            alt="用户头像" 
            class="avatar"
            @error="handleAvatarError"
          >
          <button class="upload-btn" @click="triggerFileInput">上传头像</button>
        <input 
          type="file" 
          ref="fileInput" 
          accept="image/*" 
          style="display: none" 
          @change="handleFileChange"
        >
      </div>
      
      <div class="info-section">
        <div class="info-item">
          <label>用户名:</label>
          <span>{{ userInfo.username || '未设置' }}</span>
        </div>
        <div class="info-item">
          <label>姓名:</label>
          <span>{{ userInfo.name || '未设置' }}</span>
        </div>
        <div class="info-item">
          <label>性别:</label>
          <span>{{ userInfo.gender === 1 ? '男' : userInfo.gender === 2 ? '女' : '未知' }}</span>
        </div>
        <div class="info-item">
          <label>年龄:</label>
          <span>{{ userInfo.age || '未设置' }}</span>
        </div>
        <div class="info-item">
          <label>手机号:</label>
          <span>{{ userInfo.phone || '未设置' }}</span>
        </div>
        <div class="info-item">
          <label>志愿者经验:</label>
          <span>{{ userInfo.experience || '暂无' }}</span>
        </div>
      </div>
    </div>
    
    <!-- 修改信息按钮 -->
    <div class="action-buttons">
      <button @click="openEditModal" class="edit-btn" id="edit-personal-info-btn">编辑个人信息</button>
      <button @click="showChangePasswordModal = true" class="password-btn">修改密码</button>
    </div>
    
    <!-- 编辑信息弹窗 -->
    <div v-if="showEditModal" class="modal-overlay">
      <div class="modal-content">
        <h3>编辑个人信息</h3>
        <div class="form-group">
          <label>姓名:</label>
          <input v-model="editForm.name" type="text" placeholder="请输入姓名">
        </div>
        <div class="form-group">
          <label>性别:</label>
          <select v-model="editForm.gender">
            <option value="0">未知</option>
            <option value="1">男</option>
            <option value="2">女</option>
          </select>
        </div>
        <div class="form-group">
          <label>年龄:</label>
          <input v-model.number="editForm.age" type="number" placeholder="请输入年龄">
        </div>
        <div class="form-group">
          <label>手机号:</label>
          <input v-model="editForm.phone" type="tel" placeholder="请输入手机号">
        </div>
        <div class="form-group">
          <label>志愿者经验:</label>
          <textarea v-model="editForm.experience" placeholder="请输入志愿者经验"></textarea>
        </div>
        <div class="modal-buttons">
          <button @click="cancelEdit" class="cancel-btn">取消</button>
          <button @click="saveEdit" class="save-btn">保存</button>
        </div>
      </div>
    </div>
    
    <!-- 修改密码弹窗 -->
    <div v-if="showChangePasswordModal" class="modal-overlay">
      <div class="modal-content">
        <h3>修改密码</h3>
        <div class="form-group">
          <label>旧密码:</label>
          <div class="password-input-container">
            <input 
              v-model="passwordForm.oldPassword" 
              :type="showOldPassword ? 'text' : 'password'" 
              placeholder="请输入旧密码"
            >
            <span 
              class="password-toggle" 
              @click="showOldPassword = !showOldPassword"
            >
              {{ showOldPassword ? '👁' : '🔒' }}
            </span>
          </div>
        </div>
        <div class="form-group">
          <label>新密码:</label>
          <div class="password-input-container">
            <input 
              v-model="passwordForm.newPassword" 
              :type="showNewPassword ? 'text' : 'password'" 
              placeholder="请输入新密码"
            >
            <span 
              class="password-toggle" 
              @click="showNewPassword = !showNewPassword"
            >
              {{ showNewPassword ? '👁' : '🔒' }}
            </span>
          </div>
        </div>
        <div class="form-group">
          <label>确认新密码:</label>
          <div class="password-input-container">
            <input 
              v-model="passwordForm.confirmPassword" 
              :type="showConfirmPassword ? 'text' : 'password'" 
              placeholder="请确认新密码"
            >
            <span 
              class="password-toggle" 
              @click="showConfirmPassword = !showConfirmPassword"
            >
              {{ showConfirmPassword ? '👁' : '🔒' }}
            </span>
          </div>
        </div>
        <div v-if="passwordError" class="error-message">{{ passwordError }}</div>
        <div class="modal-buttons">
          <button @click="cancelChangePassword" class="cancel-btn">取消</button>
          <button @click="changePassword" class="save-btn">保存</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, onMounted } from 'vue'
import { message } from 'ant-design-vue'
import api from '../api'

export default {
  name: 'ProfileView',
  setup() {
    const userInfo = ref({})
    const defaultAvatar = ref('https://via.placeholder.com/150')
    const showEditModal = ref(false)
    const showChangePasswordModal = ref(false)
    const editForm = ref({})
    const fileInput = ref(null)
    const passwordForm = ref({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    const passwordError = ref('')
    // 密码可视状态
    const showOldPassword = ref(false)
    const showNewPassword = ref(false)
    const showConfirmPassword = ref(false)
    
    // 获取用户信息
    const getUserInfo = async () => {
      try {
        // 打印localStorage中的token，检查是否有有效token
        const token = localStorage.getItem('token')
        console.log('localStorage中的token:', token)
        
        // 打印请求前的配置
        console.log('准备调用api.getCurrentUser()...')
        
        // 使用Promise.race添加请求超时保护
        const timeoutPromise = new Promise((_, reject) => {
          setTimeout(() => reject(new Error('请求超时')), 5000)
        })
        
        // 注意：响应拦截器已经直接返回response.data
        const userData = await Promise.race([api.getCurrentUser(), timeoutPromise])
        console.log('获取到的用户信息:', userData)
        console.log('用户信息类型:', typeof userData)
        
        // 根据后端返回的实际数据格式处理：{ success: true, data: user }
        if (userData && userData.success) {
          userInfo.value = userData.data || {}
        } else {
          userInfo.value = {}
        }
        console.log('更新后的userInfo:', userInfo.value)
      } catch (error) {
        console.error('获取用户信息失败:', error)
        console.error('错误类型:', typeof error)
        console.error('错误对象:', error)
        console.error('错误消息:', error.message)
        console.error('错误响应:', error.response)
        if (error.response) {
          console.error('错误状态码:', error.response.status)
          console.error('错误数据:', error.response.data)
          console.error('错误头信息:', error.response.headers)
        }
        // 发生错误时，使用默认空对象，不显示错误消息
        userInfo.value = {}
        console.log('发生错误，使用默认空对象作为userInfo')
      }
    }
    
    // 打开编辑弹窗
    const openEditModal = () => {
      console.log('打开编辑弹窗')
      console.log('当前用户信息:', userInfo.value)
      
      // 检查用户ID是否存在
      if (!userInfo.value.id) {
        message.warning('当前用户信息不完整，无法编辑')
        return
      }
      
      // 复制用户信息到编辑表单
      editForm.value = { 
        ...userInfo.value,
        // 确保性别字段是数字类型，避免后端解析错误
        gender: Number(userInfo.value.gender || 0),
        // 确保年龄字段是数字类型，避免后端解析错误
        age: userInfo.value.age ? Number(userInfo.value.age) : null
      }
      
      console.log('编辑表单:', editForm.value)
      showEditModal.value = true
      console.log('showEditModal:', showEditModal.value)
    }
    
    // 取消编辑
    const cancelEdit = () => {
      showEditModal.value = false
    }
    
    // 保存编辑
    const saveEdit = async () => {
      try {
        // 确保ID存在
        if (!userInfo.value.id) {
          message.warning('用户ID不存在，无法更新信息')
          return
        }
        
        // 只发送后端需要的字段，避免包含多余字段导致问题
        const updateData = {
          name: editForm.value.name,
          gender: editForm.value.gender,
          age: editForm.value.age,
          phone: editForm.value.phone,
          experience: editForm.value.experience
        }
        
        console.log('编辑表单数据:', editForm.value)
        console.log('发送的更新数据:', updateData)
        
        // 使用Promise.race添加请求超时保护
        const timeoutPromise = new Promise((_, reject) => {
          setTimeout(() => reject(new Error('请求超时')), 5000)
        })
        
        // 使用api模块的updateCurrentUser方法更新用户信息
        const updatedUserInfo = await Promise.race([api.updateCurrentUser(userInfo.value.id, updateData), timeoutPromise])
        
        console.log('更新响应数据:', updatedUserInfo)
        
        // 更新用户信息，根据后端返回的实际格式处理
        if (updatedUserInfo) {
          userInfo.value = updatedUserInfo
        }
        showEditModal.value = false
        message.success('个人信息更新成功')
      } catch (error) {
        console.error('更新个人信息失败:', error)
        console.error('错误详情:', error.response?.data || error.message)
        console.error('错误状态:', error.response?.status)
        // 发生错误时，只在控制台打印，不向用户显示错误消息
        console.log('更新个人信息时发生错误，已在控制台记录')
      }
    }
    
    // 取消修改密码
    const cancelChangePassword = () => {
      showChangePasswordModal.value = false
      passwordForm.value = {
        oldPassword: '',
        newPassword: '',
        confirmPassword: ''
      }
      passwordError.value = ''
    }
    
    // 修改密码
    const changePassword = async () => {
      // 检查用户ID是否存在
      if (!userInfo.value.id) {
        passwordError.value = '当前用户信息不完整，无法修改密码'
        return
      }
      
      // 验证密码
      if (!passwordForm.value.oldPassword) {
        passwordError.value = '请输入旧密码'
        return
      }
      
      if (passwordForm.value.newPassword.length < 6) {
        passwordError.value = '新密码长度不能少于6位'
        return
      }
      
      if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
        passwordError.value = '两次输入的新密码不一致'
        return
      }
      
      try {
        // 使用Promise.race添加请求超时保护
        const timeoutPromise = new Promise((_, reject) => {
          setTimeout(() => reject(new Error('请求超时')), 5000)
        })
        
        // 使用api模块的updateUserPassword方法修改密码
        const response = await Promise.race([api.updateUserPassword(userInfo.value.id, passwordForm.value), timeoutPromise])
        
        console.log('修改密码响应:', response)
        // 直接使用返回的数据，不需要检查success
        cancelChangePassword()
        message.success('密码修改成功')
      } catch (error) {
        console.error('修改密码失败:', error)
        console.error('错误详情:', error.response?.data || error.message)
        passwordError.value = '修改密码失败，请检查旧密码是否正确'
        // 发生错误时，只在控制台打印，不向用户显示错误消息
        console.log('修改密码时发生错误，已在控制台记录')
      }
    }
    
    // 组件挂载时获取用户信息
    onMounted(() => {
      getUserInfo()
    })
    
    // 触发文件选择对话框
    const triggerFileInput = () => {
      fileInput.value.click()
    }
    
    // 处理头像加载错误
    const handleAvatarError = (event) => {
      console.error('头像加载失败:', event.target.src)
      console.log('当前用户信息:', userInfo.value)
      console.log('默认头像:', defaultAvatar.value)
      // 加载失败时使用默认头像
      event.target.src = defaultAvatar.value
    }

    // 处理文件选择
    const handleFileChange = async (event) => {
      const file = event.target.files[0]
      if (!file) return
      
      // 验证文件类型
      if (!file.type.startsWith('image/')) {
        message.warning('请选择图片文件')
        return
      }
      
      // 验证文件大小（5MB）
      if (file.size > 5 * 1024 * 1024) {
        message.warning('文件大小不能超过5MB')
        return
      }
      
      // 创建FormData对象
      const formData = new FormData()
      formData.append('file', file)
      
      try {
        // 使用Promise.race添加请求超时保护
        const timeoutPromise = new Promise((_, reject) => {
          setTimeout(() => reject(new Error('请求超时')), 5000)
        })
        
        // 发送文件上传请求
        // 使用api模块的uploadUserAvatar方法上传头像
        const response = await Promise.race([api.uploadUserAvatar(formData), timeoutPromise])
        
        console.log('头像上传响应:', response)
        // 根据后端返回的实际数据格式处理：{ success: true, avatarUrl: url }
        if (response && response.success && response.avatarUrl) {
          userInfo.value.avatar = response.avatarUrl
          message.success('头像上传成功')
        } else {
          console.log('头像上传失败，返回数据格式不正确')
        }
      } catch (error) {
        console.error('头像上传失败:', error)
        console.error('错误详情:', error.response?.data || error.message)
        // 发生错误时，只在控制台打印，不向用户显示错误消息
        console.log('头像上传时发生错误，已在控制台记录')
      } finally {
        // 清空文件输入
        event.target.value = ''
      }
    }
    
    return {
      userInfo,
      defaultAvatar,
      showEditModal,
      showChangePasswordModal,
      editForm,
      passwordForm,
      passwordError,
      showOldPassword,
      showNewPassword,
      showConfirmPassword,
      cancelEdit,
      saveEdit,
      cancelChangePassword,
      changePassword,
      triggerFileInput,
      handleFileChange,
      fileInput,
      openEditModal, // 添加这一行，确保模板能访问到openEditModal函数
      handleAvatarError // 添加这一行，确保模板能访问到handleAvatarError函数
    }
  }
}
</script>

<style scoped>
.profile-container {
  max-width: 800px;
  margin: 0 auto;
  padding: 20px;
  background-color: #f5f5f5;
  border-radius: 8px;
}

.profile-info {
  display: flex;
  gap: 30px;
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.avatar {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  object-fit: cover;
  margin-bottom: 10px;
}

.upload-btn {
  padding: 8px 16px;
  background-color: #409eff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

.upload-btn:hover {
  background-color: #66b1ff;
}

.info-section {
  flex: 1;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 15px;
}

.info-item {
  display: flex;
  flex-direction: column;
}

.info-item label {
  font-weight: bold;
  margin-bottom: 5px;
  color: #606266;
}

.info-item span {
  color: #303133;
}

.action-buttons {
  margin-top: 20px;
  display: flex;
  gap: 10px;
}

.edit-btn, .password-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.edit-btn {
  background-color: #409eff;
  color: white;
}

.edit-btn:hover {
  background-color: #66b1ff;
}

.password-btn {
  background-color: #67c23a;
  color: white;
}

.password-btn:hover {
  background-color: #85ce61;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.5);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
}

.modal-content {
  background-color: white;
  padding: 20px;
  border-radius: 8px;
  width: 90%;
  max-width: 500px;
}

.modal-content h3 {
  margin-top: 0;
  margin-bottom: 20px;
  text-align: center;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
  color: #606266;
}

.form-group input, .form-group select, .form-group textarea {
  width: 100%;
  padding: 8px;
  border: 1px solid #dcdfe6;
  border-radius: 4px;
  font-size: 14px;
}

.password-input-container {
  position: relative;
  display: flex;
  align-items: center;
}

.password-input-container input {
  padding-right: 30px;
}

.password-toggle {
  position: absolute;
  right: 10px;
  cursor: pointer;
  font-size: 16px;
  color: #909399;
  /* 保持全灰色简约风格，去除hover效果 */
}

.password-toggle:hover {
  color: #909399;
}

.form-group textarea {
  height: 80px;
  resize: vertical;
}

.modal-buttons {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  margin-top: 20px;
}

.cancel-btn, .save-btn {
  padding: 8px 16px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-size: 14px;
}

.cancel-btn {
  background-color: #909399;
  color: white;
}

.cancel-btn:hover {
  background-color: #a6a9ad;
}

.save-btn {
  background-color: #409eff;
  color: white;
}

.save-btn:hover {
  background-color: #66b1ff;
}

.error-message {
  color: #f56c6c;
  margin-bottom: 15px;
  text-align: center;
}
</style>