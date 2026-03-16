<template>
  <ContentPanel>
    <div class="search-form">
      <el-input
        clearable
        placeholder="请输入用户ID或群组ID"
        v-model="contactId"
        size="large"
        @keydown.enter="search"
      ></el-input>
      <div class="search-btn iconfont icon-search" @click="search"></div>
    </div>
    
    <div v-if="searchResult && Object.keys(searchResult).length > 0" class="search-result-panel">
      <div class="search-result">
        <span class="contact-type">{{ contactTypeName }}</span>
        <UserBaseInfo :userInfo="searchResult" :showArea="searchResult.contactType === 'USER'"></UserBaseInfo>
      </div>
      
      <div 
        class="op-btn" 
        v-if="searchResult.contactId != userInfoStore.getInfo().userId"
      >
        <el-button
          type="primary"
          v-if="
            searchResult.status == null ||
            searchResult.status == 0 ||
            searchResult.status == 2 ||
            searchResult.status == 3 ||
            searchResult.status == 4
          "
          @click="applyContact"
        >
          {{ searchResult.contactType == 'USER' ? '添加到联系人' : '申请加入群组' }}
        </el-button>
        <el-button type="primary" v-if="searchResult.status == 1" @click="sendMessage">发消息</el-button>
        <span v-if="searchResult.status ==5 || searchResult.status ==6"> 对方已经拉黑你了 </span>
      </div>
    </div>
    
    <div v-if="!searchResult" class="no-data">
      没有搜索到任何结果
    </div>
  </ContentPanel>
  <SearchAdd ref="searchAddRef" @reload="resetFrom"></SearchAdd>
</template>

<script setup>
import SearchAdd from './SearchAdd.vue'
import { ref, reactive, getCurrentInstance, nextTick, computed } from 'vue'
import { useUserInfoStore } from '@/stores/UserInfoStore'
import ContentPanel from './ContenPanel.vue'
import UserBaseInfo from '../../components/UserBaseInfo.vue'
import SearchAdd from './SearchAdd.vue'

const { proxy } = getCurrentInstance()
const userInfoStore = useUserInfoStore()

const contactTypeName = computed(() => {
  const currentUserId = userInfoStore.getInfo()?.userId;
  const resultContactId = searchResult.value?.contactId;
  // contactId 可能带前缀(如U21)，需要判断是否包含当前用户ID
  if(currentUserId && resultContactId && 
     (currentUserId === resultContactId || resultContactId.includes(currentUserId))){
    return '自己';
  }
  if(searchResult.value?.contactType === 'USER'){
    return '用户';
  } else if(searchResult.value?.contactType === 'GROUP'){
    return '群组';
  }
  return '';
})

const contactId = ref()
const searchResult = ref([]);
const search = async () => {
    if(!contactId.value){
      proxy.Message.warning('请输入搜索内容');
      return;
    }
    let result = await proxy.Request({
      url: proxy.Api.search,
      params: {
        contactId: contactId.value,
      }
    })
    if(!result){
      proxy.Message.error('搜索失败');
      return;
    }
    searchResult.value = result.data;
}

const applyContact =  () => { 
  searchAddRef.value.show(searchResult.value);
}

const searchAddRef = ref();

const resetFrom = () => {
  searchResult.value = {};
  contactId.value = undefined;
}

</script>

<style lang="scss" scoped>
.search-form {
  padding-top: 50px;
  display: flex;
  align-items: center;
  
  :deep(.el-input__wrapper) {
    border-radius: 4px 0px 0px 4px;
    border-right: none;
  }
  
  .search-btn {
    background: #07c160;
    color: #fff;
    line-height: 40px;
    width: 80px;
    text-align: center;
    border-radius: 0px 5px 5px 0px;
    cursor: pointer;
    
    &:hover {
      background: #0dd36c;
    }
  }
}

.no-data {
  padding: 30px 0px;
  text-align: center;
  color: #999;
}

.search-result-panel {
  .search-result {
    padding: 30px 20px 20px;
    background: #fff;
    border-radius: 5px;
    margin-top: 10px;
    position: relative;
    
    .contact-type {
      position: absolute;
      left: 0px;
      top: 0px;
      background: #2cb6fe;
      padding: 2px 5px;
      color: #fff;
      border-radius: 5px 0px 0px 0px;
      font-size: 12px;
    }
  }
  
  .op-btn {
    border-radius: 5px;
    margin-top: 10px;
    padding: 10px;
    background: #fff;
    text-align: center;
    border: 1px solid #ddd;
    cursor: pointer;
    
    &:hover {
      background: #f5f5f5;
    }
  }
}
</style>