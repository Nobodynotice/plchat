<template>
  <Layout>
    <template #left-content>
      <div class="drag-panel drag"></div>
      <div class="top-search">
        <el-input
          clearable
          placeholder="搜索"
          v-model="searchKey"
          size="small"
          @keyup="search"
        >
          <template #suffix>
            <span class="iconfont icon-search"></span>
          </template>
        </el-input>
      </div>
      <div class="chat-session-list" v-if="!searchKey"> 
        <template v-for="item in chatSessionList" >
          <ChatSession 
          :data="item" @click="chatSessionClickHandler(item)" 
          @contextmenu.stop="onContextMenu(item,$event)"
          :currentSession="item.contactId==currentChatSession.contactId">
          </ChatSession>
        </template>
      </div>
      <div class="search-list" v-show="searchKey">
        <SearchResult :data="item" v-for="item in searchList" @click="searchClickHandler(item)"></SearchResult>
      </div>
    </template>
    <template #right-contet>
      <div class="title-panel drag" v-if="Object.keys(currentChatSession).length>0"> 
        <div class="title">
          <span>{{currentChatSession.contactName}}</span>
          <span v-if="currentChatSession.contactType == 1">
            {{ currentChatSession.memberCount }}
          </span>
        </div>
      </div>
      <div
        v-if="currentChatSession.contactType == 1"
        class="iconfont icon-more no-drag"
        @click="showGroupDetail"
      >
      </div>
      <div class="chat-panel" v-show="Object.keys(currentChatSession).length>0">
        <div class="message-panel" id="message-panel">
          <div
            class="message-item"
            v-for="(data, index) in messagelist"
            :id="'message' + data.messageId"
          >
          <!--展示时间-->
          <template v-it="index>1&&data.sendTime-messageList[index-1].sendTime>=300000&&(data.messageType==2||data.messageType==5)">
            <ChatMessageTime :data="data"></ChatMessageTime>
          </template>
          <!--消息
          3:群参加成功
          1：添加好友成功
          8：解散群聊
          9：好友加入群聊
          11：退出群聊
          12：踢出群聊-->
          <template v-if="
              data.messageType==3|| 
              data.messageType==1||
              data.messageType==9||
              data.messageType==8||
              data.messageType==11|| 
              data.messageType==12">
            <ChatMessageSys :data="data"></ChatMessageSys>
          </template>
            <template v-if="data.messageType==1|| data.messageType==2||data.messageType==5">
              <ChatMessage :data="data" :currentChatSession="currentChatSession" @showMediaDetail="showMediaDetailHandler"></ChatMessage> 
            </template> 
          </div>
        </div>
        <MessageSend :currentChatSession="currentChatSession" @sendMessage4Local="sendMessage4LocalHandler"></MessageSend>
      <div class="chat-blank" v-show="Object.keys(currentChatSession).length==0">
        <Blank></Blank>
      </div>
      </div>
    </template>
  </Layout>
  <ChatGroupDetail ref="chatGroupDetailRef" @delChatSessionCallback="delChatSession"></ChatGroupDetail>
</template>


<script>
import { useRoute, useRouter } from 'vue-router'
import '@imengyu/vue3-context-menu/libs/vue3-context-menu.css'
import MessageSend from './MessageSend.vue'
import ChatMessageSys from './ChatMessageSys.vue'
//消息数
import { useMessageCountStore } from '@/stores/MessageCountStore'
import { watch } from 'less'
export default {
  name: 'chat'
}
</script>
<script setup>
import SearchResult from './SearchResult.vue'
import ChatGroupDetail from './ChatGroupDetail.vue'
import ChatMessageSys from './ChatMessageSys.vue'
import Blank from './Blank.vue'
import ChatMessage from './ChatMessage.vue'
import ChatMessageTime from './ChatMessageTime.vue'
import { ContextMenu } from '@imengyu/vue3-context-menu'
import ChatSession from './ChatSession.vue'
import { ref, reactive, getCurrentInstance, nextTick ,onMounted,onUnmounted,watch} from 'vue'
const { proxy } = getCurrentInstance()

const messageCountStore = useMessageCountStore()
const route = useRoute()
const router = useRouter()

const chatSessionList = ref([])

const onReceiveMessage = () => { 
  window.ipcRenderer.on("receiveMessage", (e, message) => { 
    console.log("收到消息",message);
    //查询好友申请信息
    if(message.messageType==4){
      loadContactApply()
      return;
    }
    //强制下线
    if(message.messageType==7){
      proxy.Confirm({
        message: '您已被强制下线',
        okfun:()=>{
          setTimeout(()=>{
            window.ipcRenderer.send('reLogin')
          },200)
        },
        showCancelBtn:false
      })
      return;
    }
    //更新群昵称
    if(message.messageType==10){
      let curSession = chatSessionList.value.find(item=>{
        return item.contactId==message.contactId;
      })
      curSession.contactName = message.extendData
      return;
    }
    if(message.messageType==6){
    const localMessage =messageList.value.find(item=>{
      if (item.messageId == message.messageId) {
        return item
      }
    });
    if(localMessage != null){
      localMessage.status = 1
    }
    return;
  }       
    let curSession = chatSessionList.value.find(item=>
    {return item.sessionId==message.sessionId});
    if(curSession==null){
      chatSessionList.value.push(message.extendData);
    }else{
      Object.assign(curSession,message.extendData);
    }
    sortChatSessionList(chatSessionList.value);
    if(message.sessionId!=currentChatSession.value.sessionId){
      messageCountStore.setCount('chatCount',1,false);
    }else{
      Object.assign(currentChatSession.value,message.extendData);
      messageList.value.push(message);
      gotoBottom();
    }

  })
}

const onAddLocalMessage = () => {
    window.ipcRenderer.on('addLocalCallback', (e, { messageId, status }) => {
        const findMessage = messagelist.value.find((item) => {
            if (item.messageId == messageId) {
                return item
            }
        })
        if (findMessage != null) {
            findMessage.status = status
        }
    })
}
const onLoadSessionData =() =>{
  window.ipcRenderer.on("loadSessionDataCallback", (e, dataList) => { 
    
    let noReadCont = 0;
    dataList.forEach(element=>{ 
      noReadCont = noReadCont + element.noReadCount
    })
    messageCountStore.setCount('chatCount',noReadCont,true);
    sortChatSessionList(dataList);
    chatSessionList.value=dataList;

  })
}

const locadChatSession = () => { 
  window.ipcRenderer.send("loadSessionData")
}

// 排序
const sortChatSessionList =(dataList)=>{
  dataList.sort((a,b)=>{
    const topTypeResult = b["topType"] - a["topType"];
    if(topTypeResult == 0){
      return b["lastMessageTime"] - a["lastMessageTime"];
    }
    return topTypeResult;
  })
}

//删除聊天会话
const delChatSessionList = (contactId) => { 
  setTimeout(()=>{ 
    chatSessionList.value = chatSessionList.value.filter(item=>{
      return item.contactId !== contactId;
    })
  },100)


}

//当前会话
const currentChatSession =ref({})
const messageCountInfo= {
  totalPage:0,
  pageNo:0,
  maxMessageId:null,
  noData:false
}

//点击会话
const messageList = ref([])
//是否滚动到底部
let chatSessionClickHandler =0;

const chatSessionClickHandler = (item) => {
  distanceBottom = 0;
  currentChatSession.value = Object.assign({}, item)
  messageCountStore.setCount('chatCount',-item.noReadCount,false);
  item.noReadCount = 0;
  messageList.value = []
  messageCountInfo.pageNo = 0
  messageCountInfo.totalPage = 1
  messageCountInfo.maxMessageId = null
  messageCountInfo.noData = false
  loadChatMessage()
  //设置选中session
  setSessionSelect({contactId:item.contactId,sessionId:item.sessionId});
}

const setSessionSelect = ({ contactId, sessionId }) => {
  window.ipcRenderer.send('setSessionSelect', {
    contactId,
    sessionId
  })
}

const loadChatMessage = () => {
  if (messageCountInfo.noData) {
    return
  }
  messageCountInfo.pageNo++
  window.ipcRenderer.send('loadChatMessage', {
    sessionId: currentChatSession.value.sessionId,
    pageNo: messageCountInfo.pageNo,
    maxMessageId: messageCountInfo.maxMessageId
  })
}

const onLoadChatMessage = () => {
  window.ipcRenderer.on('loadChatMessageCallback', (e, {datalist, pageTotal, pageNo}) => {
    if (pageNo == pageTotal) {
      messageCountInfo.noData = true
    }
    datalist.sort((a, b) => {
      return a.messageId - b.messageId
    })
    const lastMessage = messageList.value[0]
    messageList.value = datalist.concat(messageList.value)
    messageCountInfo.pageNo = pageNo
    messageCountInfo.pageTotal = pageTotal
    if (pageNo == 1) {
      messageCountInfo.maxMessageId =
        datalist.length > 0 ? datalist[datalist.length - 1].messageId : null  

      gotoBottom();

      }else{
        nextTick(()=>{
          document.querySelector('#message'+lastMessage.messageId).scrollIntoView();
        })
      }
  })
}

const sendMessage4LocalHandler = (messageObj) => { 
  messageList.value.push(messageObj);
  const chatSession = chatSessionList.value.find(item=>
  {return item.sessionId==messageObj.sessionId});
  if(chatSession){
    chatSession.lastMessage = messageObj.lastMessage;
    chatSession.lastReceiveTime = messageObj.sendTime;
  }
  sortChatSessionList(chatSessionList.value);
  gotoBottom();
}

//滚动到底部
const gotoBottom = () => { 
  nextTick(() => { 
    if(distanceBottom>200){
      return
    }
    const items =document.querySelectorAll('.message-item')
    if(items.length>0){
      setTimeout(() => { 
        items[items.length-1].scrollIntoView()
      }, 100)
    }
  })
}

const loadContactApply = () => { 
  window.ipcRenderer.send('loadContactApply')
}

const onLoadContactApply = () => { 
  window.ipcRenderer.on('loadContactApplyCallback', (e, contactNoRead) => { 
    messageCountStore.setCount("contactApplyCount",contactNoRead,true);
  })
}

const onReloadChatSession = () => {
  window.ipcRenderer.on('reloadChatSessionCallback', (e, { contactId, chatSessionList }) => {
    sortChatSessionList(chatSessionList)
    chatSessionList.value = chatSessionList
    sendMessage(contactId)
  })
}

onMounted(() => { 
  onReceiveMessage();
  onLoadSessionData();
  locadChatSession();
  onLoadChatMessage();
  onAddLocalMessage();
  onLoadContactApply();
  loadContactApply();
  onReloadChatSession();

  nextTick(() => { 
    const messagePanel = document.querySelector('#message-panel')
    messagePanel.addEventListener('scroll', (e) => { 
      const scrollTop = e.target.scrollTop
      //计算滚动距离
      distanceBottom = e.target.scrollHeight - e.target.clientHeight - scrollTop
      if (scrollTop ==0&&messageList.value.length>0) { 
        loadChatMessage()
      }
    })
  })
  setSessionSelect({});
})


const searchKey = ref()
const search = () => {
  // 搜索功能
}

onUnmounted(() => {
  window.ipcRenderer.removeAllListeners('loadSessionDataCallback')
  window.ipcRenderer.removeAllListeners('reciveMessage')
  window.ipcRenderer.removeAllListeners('loadChatMessage')
  window.ipcRenderer.removeAllListeners('addLocalCallback')
  window.ipcRenderer.removeAllListeners('loadContactApplyCallback')
  window.ipcRenderer.removeAllListeners('reloadChatSessionCallback')
})


//右键
const setTop = (data) => { 
  data.topType=data.topType==0?1:0;
  sortChatSessionList(chatSessionList.value);
  window.ipcRenderer.send("topChatSession",{contactId:data.contactId,topType:data.topType})
}
const delChatSession = (contactId,) => { 
  delChatSessionList(contactId);
  setSessionSelect({});
  currentChatSession.value={};
  //设置选中的会话
  window.ipcRenderer.send("delChatSession",contactId)  
}

const onContextMenu = (data, e) => {
  ContextMenu.showContextMenu({
    x: e.x,
    y: e.y,
    items: [
      {
        label: data.topType == 0 ? '置顶' : '取消置顶',
        onClick: () => { 
          setTop(data)
        }
      },
      {
        label: '删除聊天',
        onClick: () => {
          proxy.Confirm({
            message: `确定要删除聊天【${data.contactName}】吗？`,
            okfun: () => {
              delChatSession(data.contactId)
             }
          })
        }
      }
    ]
  })
}


const showMediaDetailHandler = (messageId)=>{
  let showFileList = messageList.value.filter(item=>{
    return item.messageType == 5;
  })
  showFileList =showFileList.map(item=>{ 
    return{
      partType:"chat",
      fileId:item.messageId,
      fileType:item.fileType,
      fileName:item.fileName,
      fileSize:item.fileSize,
      forceGet:false,

    }
})
    window.ipcRenderer.send("newWindow",{
      windowId:"media",
      title:"图片查看",
      path:"/showMedia",
      data:{
        currentFile:messageId,
        fileList:showFileList
      }
    })
}

//群详情
const chatGroupDetailRef = ref()
const showGroupDetail = (contactId) => { 
  chatGroupDetailRef.value.show(currentChatSession.value.contactId)
}

const sendMessage = (contactId) => { 
  let curSession =chatSessionList.value.find(item=>{
    return item.contactId==contactId
  })
  if(!curSession){
    window.ipcRenderer.send("reloadChatSession",{contactId})
    return
  }else {
    chatSessionClickHandler(curSession);
  }
}

watch(
  () => route.query.timestamp,
  (newVal, oldVal)=>{
    if(newVal&&route.query.chatId){
      sendMessage(route.query.chatId)
    }
  },
  { immediate: true,depp:true}
)


const searchKey = ref();
const searchList = ref([]);
const search = () => { 
  if(!searchKey.value){
    return;
  }
  searchList.value=[];
  const regex = new RegExp("("+searchKey.value+")",'gi');
  chatSessionList.value.forEach(item=>{ 
    if(item.contactName.includes(searchKey.value)||item.lastMessage.includes(searchKey.value)){
      let newData = Object.assign({},item);
      newData.searchContactName = newData.contactName.replace(
        regex,"<span class='highligh'>$1</span>"
      )
      newData.searchLastMessage = newData.lastMessage.replace(
        regex,"<span class='highligh'>$1</span>"
      )
      searchList.value.push(newData);
    }
  })
}

const searchClickHandler = (data)=>{ 
  searchKey.value=undefined;
  chatSessionClickHandler(data);
}

</script>

<style lang="scss" scoped>
.drag-panel {
  height: 25px;
  background: #f7f7f7;
}

.top-search {
  padding: 0px 10px 9px 10px;
  background: #f7f7f7;
  display: flex;
  align-items: center;
  .iconfont {
    font-size: 12px;
  }
}

.chat-session-list {
  height: calc(100vh - 62px);
  overflow: hidden;
  border-top: 1px solid #ddd;
  &:hover {
    overflow: auto;
  }
}

.search-list {
  height: calc(100vh - 62px);
  background: #f7f7f7;
  overflow: hidden;
  &:hover {
    overflow: auto;
  }
}

.title-panel {
  display: flex;
  align-items: center;
  .title {
    height: 60px;
    line-height: 60px;
    padding-left: 10px;
    font-size: 18px;
    color: #000000;
    flex: 1;
    overflow: hidden;
    text-overflow: ellipsis;
    white-space: nowrap;
  }
}

.icon-more {
  position: absolute;
  z-index: 1;
  top: 30px;
  right: 3px;
  width: 20px;
  font-size: 20px;
  margin-right: 5px;
  cursor: pointer;
}

.chat-panel {
  border-top: 1px solid #ddd;
  background: #f5f5f5;
  .message {
    padding: 10px 30px 0px 30px;
    height: calc(100vh - 200px - 62px);
    overflow-y: auto;
    .message-item {
      margin-bottom: 15px;
      text-align: center;
    }
  }
}
</style>

