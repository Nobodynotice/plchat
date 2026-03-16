<template>
  <div class="login-panel">
    <div class="title drag">EasyChat</div>
    <div v-if="showLoading" class="loading-panel">
    <img src="../assets/img/loading.gif" />   
    </div>
    <div class="login-form" v-else>
      <div class="error-msg">{{ errorMsg }}</div>
      <el-form :model="formData"  ref="formDataRef" label-width="0px" @submit.prevent>
        <!-- 邮箱输入框 -->
        <el-form-item prop="email">
          <div class="email-panel">
          <el-input
            v-model.trim="formData.email"
            size="large"
            clearable
            placeholder="请输入邮箱"
            maxLength="30"
            @focus="clearVerify"
          >
            <template #prefix>
              <span class="iconfont icon-email"></span>
            </template>
          </el-input>
          <el-dropdown v-if="isLogin && localUserList.length >0" trigger="click">
            <span class="iconfont icon-down"></span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item v-for="item in localUserList">
                  <div class="email-select" @click="selectEmail(item.email)">
                    {{ item.email }}
                  </div>
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          </div>
        </el-form-item>
         <!-- 昵称输入框 -->
        <el-form-item prop="nickname" v-if="!isLogin">
          <el-input
            v-model.trim="formData.nickname"
            size="large"
            clearable
            placeholder="请输入昵称"
            maxLength="15"
            @focus="clearVerify"
          >
            <template #prefix>
              <span class="iconfont icon-user-nick"></span>
            </template>
          </el-input>
        </el-form-item>
        
        <!-- 密码输入框 -->
        <el-form-item prop="password">
          <el-input
            v-model.trim="formData.password"
            size="large"
            show-password
            clearable
            placeholder="请输入密码"
            type="password"
            @focus="clearVerify"
          >
            <template #prefix>
              <span class="iconfont icon-password"></span>
            </template>
          </el-input>
        </el-form-item>
        <!-- 重复密码输入框 -->
        <el-form-item prop="rePassword" v-if="!isLogin">
          <el-input
            v-model.trim="formData.rePassword"
            size="large"
            show-password
            clearable
            placeholder="请输入确认密码"
            type="password"
            @focus="clearVerify"
          >
            <template #prefix>
              <span class="iconfont icon-password"></span>
            </template>
          </el-input>
        </el-form-item>
        <!-- 验证码输入框 -->
        <el-form-item prop="checkCode">
          <div class="check-code-panel">
            <el-input
            v-model.trim="formData.checkCode"
            size="large"
            clearable
            placeholder="请输入验证码"
            @focus="clearVerify"
          >
            <template #prefix>
              <span class="iconfont icon-checkcode"></span>
            </template>
          </el-input>
          <img :src="checkCodeUrl" class="check-code" @click="changeCheckCode" title="点击刷新验证码" />
          </div>
        </el-form-item>
        <el-form-item>  
            <el-button type="primary" class="login-btn" @click="submit">{{isLogin ? '登录' : '注册'}}</el-button>
        </el-form-item>
        <div class="bottom-link">
            <span class="a-link" @click="changeOpType">{{isLogin ? '没有账号？' : '返回登录？'}}</span>
        </div>
      </el-form>
    </div>
  </div>
  <WinOp :showSetTop="false"  :showMin="false" :showMax="false" :closeType="0"></WinOp>
</template>


<script setup>
import { ref, getCurrentInstance, nextTick, onMounted ,onUnmounted} from 'vue'
import md5 from 'js-md5'
import { useUserInfoStore } from '@/stores/UserInfoStore.js'
import { useRouter } from 'vue-router'
import WinOp from '../components/WinOp.vue';
const route = useRouter();
const userInfoStore = useUserInfoStore();
const { proxy } = getCurrentInstance()
const formData = ref({})
const formDataRef = ref()
const rules = {
  title: [{ required: true, message: '请输入内容' }]
}

const isLogin = ref(true);
const changeOpType = () => {
  isLogin.value = !isLogin.value;
  window.ipcRenderer.send('loginOrRegister', isLogin.value);
  nextTick(() => {
    formDataRef.value.resetFields();
    formData.value = {};
    clearVerify();
    changeCheckCode();
  })
}
// 获取验证码
const checkCodeUrl = ref(null);
const changeCheckCode = async () => {
  let result = await proxy.Request({
    url: proxy.Api.checkCode,
  })
  if(!result){
    proxy.Message.error('获取验证码失败');
    return;
  }
  checkCodeUrl.value = result.data.checkCode;
  localStorage.setItem('checkCodeKey', result.data.checkCodeKey);
}

changeCheckCode();
const errorMsg = ref(null);

const checkValue = (type,vaule,msg) => {
    if(proxy.Utils.isEmpty(vaule)) {
        errorMsg.value = msg;
        return false;
    }
    if(type&&!proxy.Verify[type](vaule)) {
        errorMsg.value = msg;
        return false;
    }
    return true;
}

const clearVerify = async () => {
    errorMsg.value = null;
}

const showLoading = ref(false);

const submit = async () => { 
    clearVerify();
    if (!checkValue('checkEmail', formData.value.email, '请输入正确的邮箱')) {
        return;
    }
    if (!isLogin.value) {
        if (!checkValue(null, formData.value.nickname, '请输入昵称')) {
            return;
        }
        if (!checkValue('checkPassword', formData.value.password, '密码是数字、字母、特殊字符8~18位')) {
            return;
        }
        if (!checkValue(null, formData.value.rePassword, '请输入确认密码')) {
            return;
        }
        if (formData.value.password !== formData.value.rePassword) {
            errorMsg.value = '两次输入的密码不一致';
            return;
        }
        if (!checkValue(null, formData.value.checkCode, '请输入验证码')) {
            return;
        }
    }
    if (!checkValue(null, formData.value.checkCode, '请输入验证码')) {
        return;
    }
    if(isLogin.value) {
        showLoading.value = true;
    }

    let result = await proxy.Request({
        url: isLogin.value ? proxy.Api.login : proxy.Api.register,
        showLoading: isLogin.value ? false : true,
        showError: false,
        params: {
            email: formData.value.email,
            nickName: formData.value.nickname,
            password: formData.value.password ? md5(formData.value.password) : formData.value.password,
            checkCode: formData.value.checkCode,
            checkCodeKey: localStorage.getItem('checkCodeKey')
        },
        errorCallback: (response) => {
            showLoading.value = false;
            changeCheckCode();
            errorMsg.value = response.info || '登录失败';
        }
    })
    if(!result) {
        proxy.Message.error('登录失败');
        return;
    }
    if(isLogin.value) {
        userInfoStore.setInfo(result.data);
        localStorage.setItem('token', result.data.token);
        route.push('/main');
        const screenWidth = window.screen.width;
        const screenHeight = window.screen.height;

        window.ipcRenderer.send('openChat', {
            email: formData.value.email,
            token: result.data.token,
            userId: result.data.userId,
            nickname: result.data.nickname,
            admin: result.data.admin,
            screenWidth: screenWidth,
            screenHeight: screenHeight
        });
        window.ipcRenderer.send('setLocalStore', {key: 'devWsDomain', value: proxy.Api.devWsDomain});
     
        window.ipcRenderer.send('getLocalStore', 'devWsDomain');

    } else {
        proxy.Message.success('注册成功');
        changeOpType();
    }
}


const init = () => {
  window.ipcRenderer.send('setLocalStore', { key: 'prodDomain', value: proxy.Api.prodDomain })
  window.ipcRenderer.send('setLocalStore', { key: 'devDomain', value: proxy.Api.devDomain })
  window.ipcRenderer.send('setLocalStore', { key: 'prodWsDomain', value: proxy.Api.prodWsDomain })
  window.ipcRenderer.send('setLocalStore', { key: 'devWsDomain', value: proxy.Api.devWsDomain })
  window.ipcRenderer.send('loadLocalUser')
  
  window.ipcRenderer.on('loadLocalUserCallback', (e, userList) => {
    localUserList.value = userList;
  })

}

//本地用户列表
const localUserList = ref([]);

const selectEmail= (email) => { 
  formData.value.email = email;
}

onMounted(() => {
  init();
})

onUnmounted(() => { 
  window.ipcRenderer.removeAllListeners('loadLocalUserCallback');
})

</script>

<style lang="scss" scoped>
.login-panel {
  background: #fff;
  border-radius: 3px;
  border: 1px solid #ddd;

  .title {
    height: 30px;
    padding: 5px 0px 0px 10px;
  }
}

/* 如果后续需要添加“正在加载”等状态，可使用以下样式 */
.loading-panel {
  height: calc(100vh - 32px);
  display: flex;
  justify-content: center;
  align-items: center;
  overflow: hidden;

  img {
    width: 300px;
  }
}

/* 以下为登录表单相关样式，在需要时启用 */
.login-form {
  padding: 0px 15px 29px 15px;

  :deep(.el-input__wrapper) {
    box-shadow: none;
    border-radius: none;
  }

  .el-form-item {
    border-bottom: 1px solid #ddd;
  }

  .email-panel {
    align-items: center;
    width: 100%;
    display: flex;

    .input {
      flex: 1;
    }
  }

  .email-select {
    width: 250px;
  }

  .btn {
    border: none;
  }

  .error-msg {
    line-height: 30px;
    height: 30px;
    color: #fb7373;
  }

  .check-code-panel {
    display: flex;

    .check-code {
      cursor: pointer;
      width: 120px;
      margin-left: 5px;
    }
  }

  .login-btn {
    margin-top: 20px;
    width: 100%;
    background: #07c160;
    height: 36px;
    font-size: 16px;
  }

  .bottom-link {
    text-align: right;
  }
}
</style>