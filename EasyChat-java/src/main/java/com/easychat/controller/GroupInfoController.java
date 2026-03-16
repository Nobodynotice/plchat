package com.easychat.controller;

import com.easychat.annotation.Globallnterceptor;
import com.easychat.entity.dto.TokenUserInfoDto;
import com.easychat.entity.enums.GroupStatusEnum;
import com.easychat.entity.enums.MessageTypeEnum;
import com.easychat.entity.enums.UserContactStatusEnum;
import com.easychat.entity.po.GroupInfo;
import com.easychat.entity.po.UserContact;
import com.easychat.entity.query.GroupInfoQuery;
import com.easychat.entity.query.UserContactQuery;
import com.easychat.entity.vo.GroupInfoVO;
import com.easychat.entity.vo.ResponseVO;
import com.easychat.exception.BusinessException;
import com.easychat.service.GroupInfoService;
import com.easychat.service.UserContactService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.validation.constraints.NotEmpty;
import javax.validation.constraints.NotNull;
import java.io.IOException;
import java.util.List;

/**
 *  Controller
 */
@RestController("groupInfoController")
@RequestMapping("/group")
@Validated
public class GroupInfoController extends ABaseController{

	@Resource
	private GroupInfoService groupInfoService;

	@Resource
	private UserContactService userContactService;

	@RequestMapping("/saveGroup")
	@Globallnterceptor
	public ResponseVO saveGroup(HttpServletRequest request, String groupId,
								@NotEmpty String groupName,
								String groupNotice,
								@NotNull Integer joinType,
								MultipartFile avatarFile,
								MultipartFile avatarCover) throws IOException {
		TokenUserInfoDto tokenUserInfoDto=getTokenUserInfo(request);
		GroupInfo groupInfo=new GroupInfo();
		groupInfo.setGroupId(groupId);
		groupInfo.setGroupOwnerId(tokenUserInfoDto.getUserId());
		groupInfo.setGroupName(groupName);
		groupInfo.setGroupNotice(groupNotice);
		groupInfo.setJoinType(joinType);
		this.groupInfoService.saveGroup(groupInfo,avatarFile,avatarCover);
		return getSuccessResponseVO(null);
	}

	@RequestMapping("/loadMyGroup")
	@Globallnterceptor
	public ResponseVO loadMyGroup(HttpServletRequest request)  {
		TokenUserInfoDto tokenUserInfoDto=getTokenUserInfo(request);
		GroupInfoQuery groupInfoQuery=new GroupInfoQuery();
		groupInfoQuery.setGroupOwnerId(tokenUserInfoDto.getUserId());
		List<GroupInfo>groupInfoList=this.groupInfoService.findListByParam(groupInfoQuery);
		return getSuccessResponseVO(groupInfoList);
	}

	@RequestMapping("/getGroupInfo")
	@Globallnterceptor
	public ResponseVO getGroupInfo(HttpServletRequest request,@NotEmpty String groupId)  {
		GroupInfo groupInfo = getGroupDetailCommon(request,groupId);
		UserContactQuery userContactQuery =new UserContactQuery();
		userContactQuery.setContactId(groupId);
		Integer memberCount =this.userContactService.findCountByParam(userContactQuery);
		groupInfo.setMemberCount(memberCount);
		return getSuccessResponseVO(groupInfo);
	}

	private GroupInfo getGroupDetailCommon(HttpServletRequest request,String groupId){
		TokenUserInfoDto tokenUserInfoDto =getTokenUserInfo(request);
		UserContact userContact=this.userContactService.getUserContactByUserIdAndContactId(tokenUserInfoDto.getUserId(),groupId);
		if (null==userContact|| UserContactStatusEnum.FRIEND.getStatus().equals(userContact.getStatus())){
			throw new BusinessException("你不在群或者群不存在");
		}
		GroupInfo groupInfo =this.groupInfoService.getGroupInfoByGroupId(groupId);
		if (null==groupInfo||!GroupStatusEnum.NORMAL.getStatus().equals(groupInfo.getStatus())){
			throw new BusinessException("群不存在或者已经解散");
		}
		return groupInfo;
	}

	@RequestMapping("/getGroupInfo4Chat")
	@Globallnterceptor
	public ResponseVO getGroupInfo4Chat(HttpServletRequest request,@NotEmpty String groupId)  {
		GroupInfo groupInfo = getGroupDetailCommon(request,groupId);
		UserContactQuery userContactQuery =new UserContactQuery();
		userContactQuery.setContactId(groupId);
		userContactQuery.setQueryUserInfo(true);
		userContactQuery.setOrderBy("CREATE_TIME asc");
		userContactQuery.setStatus(UserContactStatusEnum.FRIEND.getStatus());
		List<UserContact> userContactsList=this.userContactService.findListByParam(userContactQuery);
		GroupInfoVO groupInfoVO =new GroupInfoVO();
		groupInfoVO.setGroupInfo(groupInfo);
		groupInfoVO.setUserContactList(userContactsList);
		return getSuccessResponseVO(groupInfoVO);
	}

	@RequestMapping("/addOrRemoveGroupUser")
	@Globallnterceptor
	public ResponseVO addOrRemoveGroupUser(HttpServletRequest request,
										   @NotEmpty String groupId,
										   @NotEmpty String selectContacts,
										   @NotNull Integer opType) {

		TokenUserInfoDto tokenUserInfoDto = getTokenUserInfo(request);
		groupInfoService.addOrRemoveGroupUser(tokenUserInfoDto, groupId, selectContacts, opType);
		return getSuccessResponseVO(null);
	}

	@RequestMapping("/leaveGroup")
	@Globallnterceptor
	public ResponseVO leaveGroup(HttpServletRequest request,
								 @NotEmpty String groupId) {
		TokenUserInfoDto tokenUserInfoDto = getTokenUserInfo(request);
		groupInfoService.leaveGroup(tokenUserInfoDto.getUserId(), groupId, MessageTypeEnum.LEAVE_GROUP);
		return getSuccessResponseVO(null);
	}

	@RequestMapping("/dissolutionGroup")
	@Globallnterceptor
	public ResponseVO dissolutionGroup(HttpServletRequest request,
									   @NotEmpty String groupId) {
		TokenUserInfoDto tokenUserInfoDto = getTokenUserInfo(request);
		groupInfoService.dissolutionGroup(tokenUserInfoDto.getUserId(), groupId);
		return getSuccessResponseVO(null);
	}



}