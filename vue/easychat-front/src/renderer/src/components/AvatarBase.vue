<template>
  <div class="user-avatar" @click="showDetailHandler" :style="{width: width + 'px', height: width + 'px', borderRadius: borderRadius + 'px'}">
    <ShowLocalImage
      :width="width"
      :fileId="userId"
      partType="avatar"
      :forceGet="avatarInfoStore.getFocerReload(userId)"
    />
  </div>
</template>

<script setup>
import { ref, reactive, getCurrentInstance, nextTick } from 'vue'
import { useAvatarInfoStore } from '@/stores/AvatarUpdateStore'
const avatarInfoStore = useAvatarInfoStore()
const { proxy } = getCurrentInstance()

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
  showDetail: {
    type: Boolean,
    default: false
  }
})

const showDetailHandler = () => {
  if (!props.showDetail) {
    return;
  }
  // 显示用户详情
  window.ipcRenderer.send("newWindow",{
  windowId:"media",
  title:"图片查看",
  path:"/showMedia",
  data:{
    fileList:[
     { 
      fileId:props.userId,
      fileType:0,
      partType:"avatar",
      status:1,
      forceGet:true
    }
    ]
  }
})

}

</script>


<style lang="scss" scoped>
.user-avatar {
  background: #d3d3d3;
  display: flex;
  overflow: hidden;
  cursor: pointer;
  align-items: center;
  justify-content: center;
}
</style>