<template>
  <div class="media-window">
    <div class="win-title drag"></div>
    <div class="media-op no-drag">
      <div>
        <div 
          :class="['iconfont icon-left', currentIndex != 0 ? 'not-allow' : '']"
          @dblclick.stop
          title="上一张"
          @click="next(-1)"
        ></div>
        <div 
          :class="['iconfont icon-right', currentIndex > allFilelist.length - 1 ? 'not-allow' : '']"
          @dblclick.stop
          title="下一张"
          @click="next(1)"
        ></div>
      </div>
      <template v-if="allFilelist[0].filetype != 0">
        <el-divider direction="vertical" />
        <div
          class="iconfont icon-enlarge"
          @click="changeSize(0.1)"
          @dblclick.stop
          title="放大"
        ></div>
        <div
          class="iconfont icon-narrow"
          @click="changeSize(-0.1)"
          @dblclick.stop
          title="缩小"
        ></div>
        <div 
          :class="['iconfont', isMoveZone ? 'icon-resize' : 'icon-source-size']"
          @dblclick.stop
          @click="resize"
          :title="isMoveZone ? '图片适应窗口大小' : '图片原始大小'"
        ></div>
        <el-divider direction="vertical" />
        <div class="iconfont icon-rotate" @dblclick.stop @click="rotate" title="旋转"></div>
        <el-divider direction="vertical" />
        <div class="iconfont icon-download" @dblclick.stop @click="save" title="另存为..."></div>
      </template>
    </div>
    <div class="media-panel">
    <viewer
        :options="options"
        @inited="inited"
        :images="fileList"
        v-if="fileList[0].fileType == 0 && fileList[0].status == 1"
    >
    <img :src="fileList[0].url">
    </viewer>
    <div
    ref="player"
    id="player"
    v-show="filelist[0].fileType == 1 && filelist[0].status == 1"
    style="width: 100%; height: 100%;"
    ></div>
    <div v-if="filelist[0].fileType == 2">
    <div>{{ filelist[0].fileName }}</div>
    <div>{{ formatSize(filelist[0].fileSize) }}</div>
        <el-button type="primary" @click="saveAs">下载文件</el-button>
    </div>
    <div class="loading" v-if="fileList[0].status !=1">加载中......</div>
    </div>
    <WinOp @closeCallback="closeWin"></WinOp>
  </div>
</template>





<script setup>
import { ref, reactive, getCurrentInstance, nextTick, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import DPlayer from 'dplayer'
import 'viewerjs/dist/viewer.css'

const { proxy } = getCurrentInstance()
const route = useRoute()
const router = useRouter()
const options = ref({
    inline:true,
    toolbar:false,
    navbar:false,
    button:false,
    title:false,
    zoomRatio:0.1,
    zoomOnWheel:false
})

const viewerMy = ref(null);
const inited =(e) =>{ 
    viewerMy.value=e
}

const changeSize =(zoomRatio)=>{
    if(!viewerMy.value){
        return;
    }
    viewerMy.value.zoom(zoomRatio,true)
}

const rotate =()=>{ 
    viewerMy.value.rotate(90,true)
}

const isOne2One = ref(false)

const resize =()=>{ 
    isOne2One.value =! isOne2One.value;
    if(!isOne2One){
        viewerMy.value.zoomTo(viewerMy.value.initlImageData.radio,true)
    }else{
        viewerMy.value.zoomTo(1,true);
    }
}

const onWheel = (e) =>{ 
    if(fileList.value[0].fileType !==0){
        return;
    }
    if(e.deltay<0){
        changeSize(0.1)
    }
    if(e.deltay>0){
        changeSize(-0.1)
    }
}

onMounted(()=>{ 
    window.addEventListener('wheel',onWheel)
    window.ipcRenderer.on("pageInitData",(e,data)=>{ 
        allFileList.value = data.allFileList;
    })

})

onUnmounted(()=>{ 
    window.ipcRenderer.removeAllListeners('initlImageData');
    window.removeEventListener('wheel',onWheel)
})

const player=   ref();
const dPlayer = ref();
const initPlay = ()=>{ 
    DPlayer.value=new DPlayer({
        element:player.value,
        theme:'#b7daff',
        screenshot:true,
        video:{
            url:'',
            type:'auto'
        }
    });
}


const localServerPort = ref()
const currentIndex = ref(0)
const allFileList = ref([])
const fileList = ref([{fileType:0,status:0}])
onMounted(() => { 
    initPlay();
    window.addEventListener('wheel',onWheel)
    window.ipcRenderer.on('pageInitData',(e,data) => { 
        localServerPort.value = data.localServerPort
        allFileList.value = data.fileList
        let index =0;
        if(data.CurrentFileId){
            index =data.fileList.findIndex(item=>item.fileId==data.currentFileId)
            index =index ==-1 ? 0:index
        }
        getCurrentFile();
    })
})

const getCurrentFile =()=>{ 

    if(dPlayer.value){
        dPlayer.value.pause();
    }
    const curFile = allFileList.value[currentIndex.value];
    const url =getUrl(curFile);
    fileList.value.splice(0,1,{
        url:url,
        fileType:curFile.fileType,
        status:1,
        fileSize:curFile.fileId,
        fileName:curFile.fileName
    })

    if(curFile.fileType == 1){
        dPlayer.value.switchVideo({
            url:url
        });
    }
}

const next = () => { 
    if(currentIndex.value<0||currentIndex.value + index>=allFileList.value.length){
        return;
    }
    currentIndex.value = currentIndex.value+index
    getCurrentFile();
}

const getUrl = (file) => { 
  return `http://127.0.0.1:${localServerPort.value}/file?fileId=${curFile.fileId}&partType=${
  curFile.partType
  }&fileType=${curFile.fileType}&forceGet=${curFile.forceGet}${new Date().getTime()}`
}

const saveAs = () => { 
    const curFile = allFileList.value[currentIndex.value];
    window.ipcRenderer.send("saveAs",{
        partType: curFile.partType,
        fileId: curFile.fileId,
        fileType: curFile.fileType,
        fileName: curFile.fileName,
        filePath: curFile.filePath,
        fileSize: curFile.fileSize,
        fileUrl: getUrl(curFile)
    })
}

const closeWin =()=>{
    dPlayer.value.pause();
}

</script>


<style lang="scss" scoped>
.media-window {
  padding: 0px;
  height: calc(100vh);
  border: 1px solid #ddd;
  background: #fff;
  position: relative;
  overflow: hidden;
  
  .win-title {
    height: 37px;
  }
  
  .media-op {
    position: absolute;
    left: 0px;
    top: 0px;
    height: 35px;
    line-height: 35px;
    display: flex;
    align-items: center;
    
    .iconfont {
      font-size: 18px;
      padding: 0px 10px;
      
      &:hover {
        background: #f3f3f3;
        cursor: pointer;
      }
    }
  }
  
  .not-allow {
    cursor: not-allowed;
    color: #ddd;
    text-decoration: none;
    
    &:hover {
      color: #ddd;
      cursor: not-allowed;
      background: none;
    }
  }
  
  .media-panel {
    height: calc(100vh - 37px);
    display: flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    
    :deep(.viewer-backdrop) {
      background: #f5f5f5;
    }
  }
  
  .file-panel {
    .file-item {
      margin-top: 5px;
    }
    
    .download {
      margin-top: 20px;
      text-align: center;
    }
  }
}
</style>