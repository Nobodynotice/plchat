<template>
  <div class="main">
    <div class="left-sider">
      <div>
        <Avatar :userId="userInfoStore.getInfo().userId" :width="35" :showDetail="false"></Avatar>
      </div>
      <div class="menu-list">
        <template v-for="item in menuList">
          <div
            :class="['tab-item iconfont', item.icon,item.path === currentMenu.path ? 'active' : '']" 
            v-if="item.position === 'top'" 
            @click="changeMenu(item)">
            <template v-if="item.name == 'chat' || item.name == 'contact'">
              <Badge :count="messageCountStore.getCount(item.countKey)" :top="3" :left="15"></Badge>
            </template>
            <template v-if="item.name == 'contact'">
              <Badge :count="messageCountStore.getCount(item.countKey)" :top="3" :left="15"></Badge>
            </template>
          </div>
        </template>
      </div>
      <div class="menu-list menu-button">
        <template v-for="item in menuList">
          <div 
          :class="['tab-item iconfont', item.icon,item.path === currentMenu.path ? 'active' : '']" 
          v-if="item.position === 'bottom'"
          @click="changeMenu(item)">
        </div>
        </template>
      </div>
    </div>
    <div class="right-container">
      <router-view v-slot="{Component}">
        <keep-alive include="chat">
          <component :is="Component" ref="componentRef" ></component>
        </keep-alive>
      </router-view>
    </div>
  </div>
  <WinOp></WinOp>
  <Update></Update>
</template>

<script setup>
import Update from '../Update.vue'  
import {ref,reactive,getCurrentInstance,nextTick, onMounted,watch} from 'vue'
const { proxy } = getCurrentInstance();
import { useRouter,useRoute } from 'vue-router';
import { useUserInfoStore } from '@/stores/UserInfoStore'
import { useGlobalInfoStore } from '@/stores/GlobalInfoStore'
import { useSysSettingStore } from '@/stores/SysSettingStore';
import { useMessageCountStore } from '@/stores/MessageCountStore'
import Update from './Update.vue';
const messageCountStore = useMessageCountStore()
const sysSettingStore =useSysSettingStore;
const globalInfoStore = useGlobalInfoStore()
const userInfoStore = useUserInfoStore();
const route = useRoute();
const router = useRouter();

const menuList = ref([
  { 
    name: 'chat',
    icon: 'icon-chat',
    path: '/chat',
    countKey: 'chatCount',
    position: 'top'
  },
  { 
    name: 'contact',
    icon: 'icon-user',
    path: '/contact',
    countKey: 'contactApplyCount',
    position: 'top'
  },
  { 
    name: 'mysetting',
    icon: 'icon-more2',
    path: '/settings',
    position: 'bottom'
  }
]);

const currentMenu = ref(menuList.value[0]);

const changeMenu = (item) => {
  currentMenu.value = item;
  route.push(item.path);
}


const getLoginInfo = async() => {
  let result = await proxy.Request({
    url: proxy.Api.getUserInfo,
    
  })
  if(!result){
    proxy.Message.error('获取登录信息失败');
    return;
  }
  userInfoStore.setInfo(result.data);
  window.ipcRenderer.send("getLocalStore",result.data.userId+"localServerPort")
}

const getSysSetting= async()=>{
  let result =await proxy.Request({
    url:proxy.Api.getSysSetting,
  })
  if(!result){
    return;
  }
  sysSettingStore.setSysSetting(result.data);
}

onMounted(() => {
  getSysSetting();
  getLoginInfo();
  window.ipcRenderer.on("getLocalStoreCallback",(e,serverPort) =>{
    globalInfoStore.setInfo('localServerPort',serverPort);
  });

  window.ipcRenderer.on("reLogin",(e) =>{
    route.push('/login')
  });

})

const menuSelect = (path) => {
  currentMenu.value = menuList.value.find((item) => {
    return path.includes(item.path)
  })
}

watch(
  () => route.path,
  (newVal) => {
    if (newVal) {
      menuSelect(newVal)
    }
  },
  { immediate: true, deep: true }
)


</script>

<style lang="scss" scoped>
.main {
  background: #ddd;
  display: flex;
  height: 100vh;
  border-radius: 0px 3px 3px 0px;
  overflow: hidden;

  .left-sider {
    width: 55px;
    background: #2e2e2e;
    text-align: center;
    display: flex;
    flex-direction: column;
    align-items: center;
    padding-top: 35px;
    border: 1px solid #2e2e2e;
    border-right: none;
    padding-bottom: 10px;

    .menu-list {
      width: 100%;
      flex: 1;

      .tab-item {
        color: #d3d3d3;
        font-size: 20px;
        height: 40px;
        display: flex;
        align-items: center;
        justify-content: center;
        margin-top: 10px;
        cursor: pointer;
        font-size: 22px;
        position: relative;

        &.active {
          color: #07c160;
        }
      }
    }
  }

  .right-container {
    flex: 1;
    overflow: hidden;
    border: 1px solid #ddd;
    border-left: none;
  }

  .popover-user-panel {
    padding: 10px;

    .popover-user {
      display: flex;
      border-bottom: 1px solid #ddd;
      padding-bottom: 20px;
    }

    .send-message {
      margin-top: 10px;
      text-align: center;
      padding: 20px 0px 0px 0px;
    }
  }
}

.menu-button {
  display: flex;
  flex-direction: column;
  justify-content: flex-end;
}
</style>