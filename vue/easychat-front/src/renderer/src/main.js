import { createApp } from 'vue'
import App from './App.vue'
import ElementPlus from 'element-plus'
import * as Pinia from 'pinia'
import 'element-plus/dist/index.css'
import '@/assets/cust-elementplus.scss'
import '@/assets/icon/iconfont.css'
import '@/assets/base.scss'

import Dialog from './components/Dialog.vue'
import Layout from './components/Layout.vue'
import WinOp from './components/WinOp.vue'
import ShowLocallmage from './components/ShowLocallmage.vue'
import UserBaseInfo from './components/UserBaseInfo.vue'
import Avatar from './components/Avatar.vue'
import AvatarUpload from './components/AvatarUpload.vue'
import Confirm from './utils/Confirm.js'
import Badge from './components/Badge.vue'
import Utils from '@/utils/Utils.js'
import Verify from './utils/Verify.js' 
import '@/utils/Api.js'
import Request from "@/utils/Request.js"
import Message from "@/utils/Message.js"
import Api from "@/utils/Api.js"
import ContenPanel from './views/contact/ContenPanel.vue'
import router from '@/router'
import Table from './components/Table.vue'
const app = createApp(App)
app.use(ElementPlus)
app.use(router)
app.use(Pinia.createPinia())
app.component('Layout', Layout)
app.component('WinOp', WinOp)
app.component('ContenPanel', ContenPanel)
app.component('ShowLocallmage', ShowLocallmage)
app.component('UserBaseInfo', UserBaseInfo)
app.component('Dialog', Dialog)
app.component('Avatar', Avatar)
app.component('AvatarUpload', AvatarUpload)
app.component('Badge', Badge)
app.component('Table', Table)
app.config.globalProperties.Utils = Utils;
app.config.globalProperties.Verify = Verify;
app.config.globalProperties.Request = Request;
app.config.globalProperties.Message = Message;
app.config.globalProperties.Api = Api;
app.config.globalProperties.Confirm = Confirm;
app.mount('#app')