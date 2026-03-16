<template>
  <div class="send-panel">
    <div class="toolbar">
      <el-popover
        :visible="showEmojiPopover"
        trigger="click"
        placement="top"
        :teleported="false"
        @show="openPopover"
        @hide="closePopover"
        :popper-style="{
          padding: '0px 10px 10px 10px',
          width: '490px'
        }"
      >
        <template #default>
          <el-tabs v-model="activeEmoji" @click.stop>
            <el-tab-pane :label="emoji.name" :name="emoji.name" v-for="emoji in emojiList">
              <div class="emoji-list">
                <div class="emoji-item" v-for="item in emoji.emojiList" @click="sendEmoji(item)">
                  {{ item }}
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </template>
        <template #reference>
          <div class="iconfont icon-emoji" @click="showEmojiPopoverHandler"></div>
        </template>
      </el-popover>
      <el-upload
        ref="uploadRef"
        name="file"
        :show-file-list="false"
        :multiple="true"
        :limit="fileLimit"
        :http-request="uploadFile"
        :on-exceed="uploadExceed"
       >
        <div class="iconfont icon-folder"></div>
    </el-upload>
    </div>
    <div class="input-area" @drop="dropHandler" @dragover="dragOverHandler">
        <el-input
            rows="5"
            v-model="msgContent"
            type="textarea"
            resize="none"
            maxlength="500"
            show-word-limit
            spellcheck="false"
            input-style="background:#f5f5f5;border:none;"
            @keydown.enter="sendMessage"
            @paste="pasteFile"
        />
    </div>
    <div class="send-btn-panel">
        <el-popover
            trigger="click"
            :visible="showSendMsgPopover"
            :hide-after="1500"
            placement="top-end"
            :teleported="false"
            @show="openPopover"
            @hide="closePopover"
            :popper-style="{
            padding: '5px',
            'min-width': '0px',
            width: '120px'
            }"
        >
        <template #default>
        <span class="empty-msg">不能发送空白信息</span>
        </template>
        <template #reference>
        <span class="send-btn" @click="sendMessage">发送(S)</span>
        </template>
        </el-popover>
    </div>
    <SearchAdd ref="searchAddRef" ></SearchAdd>
  </div>
</template>

<script setup>
import { getFileType } from '../../utils/Constants'
import emojiList from '@/utils/emoji.js'
import SearchAdd from '@/components/SearchAdd.vue'
import { ref, reactive, getCurrentInstance, nextTick, onMounted,onUnmounted } from 'vue'
const { proxy } = getCurrentInstance()
import { useRoute, useRouter } from 'vue-router'
const route = useRouter()
const router = useRouter()
import { useUserInfoStore } from '@/stores/UserInfoStore'
const userInfoStore = useUserInfoStore()
import { useSysSettingStore } from '@/stores/SysSettingStore';


const sysSettingStore =useSysSettingStore;
const props = defineProps({
    currentChatSession:{
        type:Object,
        default:{}
    }
})
const activeEmoji=ref('笑脸')
const msgContent = ref('')

const showEmojiPopover = ref(false);
const showSendMsgPopover = ref(false);
const hidePopover = () => { 
    showSendMsgPopover.value = false;
    showEmojiPopover.value = false;
}
const sendMessage = (e) => {
  if (e.shiftKey && e.keyCode === 13) {
    return
  }
  e.preventDefault()

  const messageContent = msgContent.value ? msgContent.value.replace(/^\s*$/g, '') : ''
  if(messageContent===''){
    showSendMsgPopover.value = true;
    return;
    
  }
  sendMessageDo({
    messageContent,
    messageType:2,
  },true)
}

const emit = defineEmits(['sendMessage4Local'])

// 发送消息
const sendMessageDo = async (messageObj = {
  messageContent,
  messageType,
  localFilePath,
  fileSize,
  fileName,
  filePath,
  fileType
}, cleanMsgContent) => {
    if(checkFileSize(messageObj.fileType,messageObj.fileSize,messageObj.fileName)){
      return;
    }
    if (messageObj.fileSize == 0) {
    proxy.Confirm({
        message: `${messageObj.fileName}是一个空文件无法发送，请重新选择`,
        showCancelBtn: false
    })
    return
    }
    messageObj.sessionId = props.currentChatSession.sessionId
    messageObj.sendUserId = userInfoStore.getInfo().sendUserId

    let result = await proxy.Request({
    url: proxy.Api.sendMessage,
    showLoading:false,
    params: {
        messageContent:messageObj.messageContent,
        contactId:props.currentChatSession.contactId,
        messageType:messageObj.messageType,
        fileSize:messageObj.fileSize,
        fileName:messageObj.fileName,
        fileType:messageObj.fileType
    },
    showError:false,
    errorCallback: (responseData) => {
        proxy.Confirm({
            message: responseData.info,
            okfun: () => {
            addContact(props.currentChatSession.contactId, responseData.code)
            },
            okText: '重新申请'
        })
     }
    })
    if (!result) {
    return
    }
    if(cleanMsgContent){
        msgContent.value=''
    }
    Object.assign(messageObj, result.data)
    emit('sendMessage4Local', messageObj)
    // 保存消息in local
    window.ipcRenderer.send('addLocalMessage', messageObj)
}


const uploadExceed=(files)=>{
  checkFileLimit(files)
}


const uploadRef = ref();
const uploadFile =  (file) => { 
  uploadFileDo(file.file)
  uploadRef.value.clearFiles();
}

const getFileTypeByName = (fileName) => { 
  const fileSuffix = fileName.substr(fileName.lastIndexOf('.') + 1)
  return getFileType(fileSuffix);
}
const uploadFileDo = (file) => { 
  const fileType = getFileTypeByName(file.name)
  sendMessageDo({
    messageContent:'['+getFileType(fileType)+']',
    messageType:5,
    fileSize:file.size,
    fileName:file.name,
    filePath:file.path,
    fileType:fileType
  },false)
  
}

// 添加好友
const searchAddRef = ref()
const addContact = (contactId, code) => {
  searchAddRef.value.show({
    contactId,
    contactType: code == 902 ? 'USER' : 'GROUP'
  })
}

const showEmojiPopoverHandler = () => {
  showEmojiPopover.value = true
}

const sendEmoji = (emoji) => {
  msgContent.value = msgContent.value + emoji;
  showEmojiPopover.value = false;
}

const openPopover = () => {
  document.addEventListener('click', hidePopover, false)
}
const closePopover = () => {
  document.removeEventListener('click', hidePopover, false)
}

const checkFileType = (fileType,fileSize,fileName) => { 
  const SIZE_MB = 1024 * 1024;
  const settingArray = Object.values(sysSettingStore.getSetting())
  const fileSizeNumber = settingArray[fileType]
  if(fileSize>fileSizeNumber*SIZE_MB){
    proxy.Confirm({
      message: `${fileName}文件过大，请重新选择不大于${fileSizeNumber}M的文件`,
      showCancelBtn: false
    })
    return false;
  }
  return true;
}
//发送文件数量
const fileLimit = 10
const checkFileLimit =(files)=>{
  if(files.length>fileLimit){
    proxy.Confirm({
      message: `一次最多只能发送${fileLimit}个文件`,
      showCancelBtn: false
    })
    return false;
  }
  return true;
}

//拖入文件
const dragOverHandler = (e) => { 
  e.preventDefault()


}

const dropHandler = (e) => { 
  e.preventDefault()
  const files =event.dataTransfer.files
  if(!checkFileLimit(files)){
    return;
  }
  for(let i = 0; i < files.length; i++){
    uploadFileDo(files[i]);
  }
  
}

const pasteFile = async (event) => { 
  let items = event.clipboardData&&event.clipboardData.items;
  const fileData = {};
  for(const item of items){
    if(item.kind !='file'){
      break;
    }
    const file = await item.getAsFile();
    if(file,path !=''){
      uploadFileDo(file);
    }else{
      const imageFile =new File([file],'temp.jpg');
      let fileReader = new FileReader();
      fileReader.onloadend=function(){ 
        const byteArray=new Uint8Array(this.result);
        fileData.byteArray=byteArray;
        fileData.name=imageFile.name;
        window.ipcRenderer.send('saveClipboardImage',fileData)
      }
      fileReader.readAsArrayBuffer(imageFile);
    }
  }
}

onMounted(() => { 
  window.ipcRenderer.on('saveClipboardImage',(e,file)=>{
    const fileType = 0
    sendMessageDo({
      messageContent:'['+getFileType[0]+']',
      messageType:5,
      fileSize:file.byteArray.byteLength,
      fileName:file.name,
      filePath:file.path,
      fileType:fileType
    },false)    
  })
})

onUnmounted(() => { 
  window.ipcRenderer.removeAllListeners('saveClipboardImage')
})

</script>





<style lang="scss" scoped>
.emoji-list {
  .emoji-item {
    float: left;
    font-size: 23px;
    padding: 2px;
    text-align: center;
    border-radius: 3px;
    margin-left: 10px;
    margin-top: 5px;
    cursor: pointer;
    &:hover {
      background: #ddd;
    }
  }
}

.send-panel {
  height: 200px;
  border-top: 1px solid #ddd;
  .toolbar {
    height: 40px;
    display: flex;
    align-items: center;
    padding-left: 10px;
    .iconfont {
      color: #494949;
      font-size: 20px;
      margin-left: 10px;
      cursor: pointer;
    }
    :deep(.el-tabs__header) {
      margin-bottom: 0px;
    }
  }
  .input-area {
    padding: 0px 10px;
    outline: none;
    width: 100%;
    height: 115px;
    overflow: auto;
    word-wrap: break-word;
    word-break: break-all;
    :deep(.el-textarea__inner) {
      box-shadow: none;
    }
    :deep(.el-input__count) {
      background: none;
      right: 12px;
    }
  }
  .send-btn-panel {
    text-align: right;
    padding-top: 10px;
    margin-right: 22px;
    .send-btn {
      cursor: pointer;
      color: #07c160;
      background: #e9e9e9;
      border-radius: 5px;
      padding: 8px 25px;
      &:hover {
        background: #d2d2d2;
      }
    }
  }
  .empty-msg {
    font-size: 13px;
  }
}
</style>