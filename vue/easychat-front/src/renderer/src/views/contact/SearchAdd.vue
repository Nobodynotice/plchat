<template>
  <div>
    <Dialog
      :show="dialogConfig.show"
      :title="dialogConfig.title"
      :buttons="dialogConfig.buttons"
      width="400px"
      :showCancel="false"
      @close="dialogConfig.show = false"
    >
      <el-form
        :model="formData"
        :rules="rules"
        ref="formDataRef"
        @submit.prevent
      >
        <!-- input输入 -->
        <el-form-item label="" prop="applyInfo">
            <el-input
            type="textarea"
            rows="5"
            clearable
            placeholder="输入申请信息，更容易被通过"
            v-model.trim="formData.applyInfo"
            resize="none"
            show-word-limit
            maxlength="100"
            ></el-input>
        </el-form-item>
      </el-form>
    </Dialog>
  </div>
</template>


<script setup>
import {ref,reactive,getCurrentInstance,nextTick} from 'vue'
import {useUserInfoStore} from '@/stores/UserInfoStore'
import { useContactStateStore } from '../../stores/ContactStateStore';
const { proxy } = getCurrentInstance();
const userInfoStore = useUserInfoStore();
const contactStateStore = useContactStateStore();


const formData = ref({})
const formDataRef = ref()
const rules = {
  title: [{ required: true, message: '请输入内容' }]
}

const dialogConfig = ref({
  show: false,
  title: '提交申请',
  buttons: [
    {
      type: 'primary',
      text: '确定',
      click: (e) => {
        submitApply()
      }
    }
  ]
})

const emit = defineEmits(['reload'])    

const submitApply = () => { 
    const { contactId, contactType, applyInfo } = formData.value;
    let result = await proxy.Request({
      url: proxy.Api.addContact,
      method: 'post',
      params: {
        contactId,
        applyInfo,
        contactType
      }   
    })
    if(!result){
      proxy.Message.error('申请失败');
      return;
    }
    if(result.data == 0){
      proxy.Message.success('申请成功');
    } else {
      proxy.Message.success('申请提交成功，请等待对方审核');
    }
    dialogConfig.value.show = false;
    emit('reload');

    if(result.data == 0){ 
      contactStateStore.setContactReload(contactType);

    }



}

const show =(data)=>{ 
  dialogConfig.value.show = true
  nextTick(() => {
    formDataRef.value.resetFields()
    formData.value =Object.assign({}, data)
    formData.value.applyInfo = "我是"+userInfoStore.getInfo().nickName+"，请求添加您为好友。"
  })

}

defineExpose({
  show
})

</script>

<style lang="scss" scoped>
</style>
