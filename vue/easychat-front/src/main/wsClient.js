import WebSocket from "ws"
const NODE_ENV = process.env.NODE_ENV

import store from "./store"
import { saveOrUpdateChatSessionBatch4Init,saveOrUpdate4Message,selectUserSessionByContactId,updateGruopName } from "./db/ChatSessionUserModel";
import { saveMessageBatch,saveMessage, updateMessage } from "./db/ChatMessageModel";
import {updateContactNoReadCount} from "./db/UserSettingModel";
let ws = null;
let maxReConnectTimes = null;
let lockReconnect = false;
let wsUrl = null;
let sender = null;
let needReconnect = null;
const initWs = (config, _sender) => {
    wsUrl = `${NODE_ENV === 'development' ? store.getData("prodWsDomain") : store.getData("devWsDomain")}?token=${config.token}`
    sender = _sender
    needReconnect= true
    maxReConnectTimes = 5
    createWs();
}

const closeWs = () => {
    needReconnect = false
    ws.close();
}

const createWs = () => { 
    if(wsUrl==null){
        return;
    }
    ws = new WebSocket(wsUrl);
    ws.onopen = function () { 
        console.log("websocket连接成功");
        ws.send("hear beat");
        maxReConnectTimes = 5
    };
    // 监听服务器返回信息
    ws.onmessage =async function (e) { 
        console.log("接收到服务器返回信息：" + e.data);
        const message = JSON.parse(e.data);
        const messageType = message.messageType;
        switch (messageType) { 
            case 0: //ws连接成功
                // 保存聊天记录
                await saveOrUpdateChatSessionBatch4Init(message.extendData.chatSessionList);
                //保存消息
                await saveMessageBatch(message.extendData.chatMessageList);
                //更新联系人申请数量
                await updateContactNoReadCount({ userId: store.getUserId, noReadCount: message.extendData.applyCount });
                //发信息
                console.log("开始发送消息")
                sender.send("reciveMessage",{messageType:message.messageType})
                break;
            case 4://好友申请
                await updateContactNoReadCount({ userId: store.getUserId(), noReadCount: 1 });   
                sender.send("reciveMessage",{messageType:message.messageType}); 
            case 6://文件上传完
                updateMessage({status:message.status},{messageId:message.messageId})
                sender.send("reciveMessage",message);
                break;   
            case 10://修改群名称
                updateGruopName(message.contactId,message.contactData);
                sender.send("reciveMessage",message);
                break;    
            case 7://强制下线
                sender.send("reciveMessage",message);
                closeWs();
                break;
            case 1://添加好友
            case 3://创建群成功
            case 8://解散群聊
            case 2://聊天消息
            case 5://图片，视频消息
            case 9://好友加入群组
            case 11://退出群组
            case 12://踢出群组
                if(message.sendUserId == store.getUserId()&&message.contactType==1){
                    break;
                }
                const sessionInfo={};
                if(message.extendData&&typeof message.extendData==="object"){
                    Object.assign(sessionInfo,message.extendData)
                }
                else{
                    Object.assign(sessionInfo,message);
                    if(message.contactType==0&&messageType !=1){
                        sessionInfo.cintactName=message.sendUserNickName;
                    };
                    sessionInfo.lastReceiveTime=message.sendTime;
                }
                //加入，退出群聊
                if(messageType==9||messageType==11||messageType==12){
                    sessionInfo.memberCount=message.memberCount;
                }
                await saveOrUpdate4Message(store.getUserData("currentSessionId"),sessionInfo);
                // 写入本地消息
                await saveMessage(message);
                const dbSessionInfo = await selectUserSessionByContactId(message.contactId);
                message.extendData = dbSessionInfo;
                // 退出群聊，当前用户不收到消息
                if (messageType == 11 && leaveGroupUserId == store.getUserId()) {
                    break;
                }
                sender.send("reciveMessage", message);
                break;
        }

    };
    ws.onclose = function () { 
        console.log("关闭客户端连接重连")
        reconnect();
    };
    ws.onerror = function () { 
        console.log("websocket连接失败准备重连");
        reconnect(); 
    };
    const reconnect = () => { 
        if(!needReconnect){
            console.log("不需要重连");
            return;
        }
        if(ws !=null){
            ws.close();
        }
        if(lockReconnect){
            return;
        }
        lockReconnect = true;
        if(maxReConnectTimes > 0){
            console.log("准备重连,剩余重连次数：" + maxReConnectTimes ,new Date().getTime() );
            maxReConnectTimes--;
            setTimeout( () => { 
                createWs();
                lockReconnect = false;
            }, 5000);
        }else{
            console.log("重连次数已用完，请检查网络！" ,new Date().getTime() );
        }
    }
    setInterval(() => { 
        if(ws!=null&&ws.readyState==1){
            ws.send("heart beat");
        }
    }, 5000);
}


export {
    initWs,
    closeWs
}