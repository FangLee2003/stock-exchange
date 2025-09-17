package com.tcmarket.api.service;

import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.dto.request.IbLinkRequest;
import com.tcmarket.api.dto.request.IbRegisterRequest;
import com.tcmarket.api.entity.IB;
import com.tcmarket.api.entity.UserProfile;
import org.springframework.web.bind.annotation.RequestParam;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedList;

public interface IbService {
    BaseResponse<?> requestIb( HttpServletRequest httpServletRequest);

    BaseResponse<LinkedList<UserProfile>> getLinkIb(HttpServletRequest request);

    BaseResponse<LinkedList<UserProfile>> getLinkClient(HttpServletRequest request);

    BaseResponse<LinkedList<IB>> getCaseIb(HttpServletRequest request);

    BaseResponse<?> getListTreeIb(HttpServletRequest request);

    BaseResponse<?> addRegisterIb(IbRegisterRequest request);

    BaseResponse<?> verifyIb(String userId,String userGenId);
}
