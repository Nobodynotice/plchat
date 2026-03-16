<template>
  <div>
    <AvatarBase
      :userId="userId"
      :width="width"
      :borderRadius="borderRadius"
      :showDetail="false"
      v-if="userId === 'Urobot'"
    ></AvatarBase>
    <el-popover
      v-else
      :width="280"
      placement="right-start"
      :show-arrow="false"
      trigger="click"
      transition="none"
      :hide-after="0"
      @show="getContactInfo"
      ref="popoverRef"
    >
      <template #reference>
        <AvatarBase
          :userId="userId"
          :width="width"
          :borderRadius="borderRadius"
          :showDetail="false"
        ></AvatarBase>
      </template>
      <template #default>
        <div class="popover-content">
            <UserBaseInfo
                :userInfo="userInfo"
            ></UserBaseInfo>
            <div class="op-btn" v-if="userId !== userInfoStore.getInfo().userId">
                <el-button v-if="userInfo.contactStatus == 1" type="primary" @click="sendMessage">
                    发送消息
                </el-button>
                <el-button v-else type="primary" @click="addContact">加为好友</el-button>

            </div>
        </div>
      </template>
    </el-popover>
    <SearchAdd ref="searchAddRef" ></SearchAdd>
  </div>
</template>

<script setup>
import SearchAdd from './SearchAdd.vue'
import AvatarBase from './AvatarBase.vue'
import UserBaseInfo from './UserBaseInfo.vue'
import { ref, reactive, getCurrentInstance, nextTick } from 'vue'
import { useUserInfoStore } from '@/stores/UserInfoStore'

const { proxy } = getCurrentInstance()
const userInfoStore = useUserInfoStore()
const props = defineProps({
  userId: {
    type: String
  },
  width: {
    type: Number,
    default: 40
  },
  borderRadius: {
    type: Number,
    default: 0
  },
  groupId: {
    type: String
  }
})

const userInfo = ref({});
const getContactInfo = () => {
  userInfo.value.userId = props.userId;
  if(userInfoStore.getInfo().userId === props.userId){
    userInfo.value = userInfoStore.getInfo();
    return;
  }else{
    let result = proxy.Request({
      url: proxy.Api.getContactInfo,
      params: {
        contactId: props.userId
      },
      showLoading: false
    })
    if(!result){
      proxy.Message.error('获取用户信息失败');
      return;
    }
    userInfo.value = Object.assign({}, result.data);
  }
}

//  发消息
const emit =defineEmits(['closeDrawer'])
const popoverRef = ref();
const sendMessage = () => {
  popoverRef.value.hide();
  emit('closeDrawer')
  router.push({
    path:"/chat",
    query:{
      chatId: props.userId,
      timestamp: new Date().getTime()
    }
  })
}

// 加好友
const searchAddRef = ref()
const addContact = () => {
  popoverRef.value.hide();
  searchAddRef.value.show({
    contactId: props.userId,
    contactType: 'USER'
  })
}

</script>

<style lang="scss" scoped>
.op-btn {
  text-align: center;
  border-top: 1px solid #eaeaea;
  padding-top: 10px;
}
</style>