package com.tcmarket.api.resource;

import com.tcmarket.api.common.BaseResponse;
import com.tcmarket.api.dto.request.*;
import com.tcmarket.api.entity.IB;
import com.tcmarket.api.entity.UserProfile;
import com.tcmarket.api.service.IbService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.LinkedList;

@RestController
@RequestMapping("api/ib")
public class IbResource {
    private final IbService ibService;

    public IbResource(IbService ibService) {
        this.ibService = ibService;
    }
    @RequestMapping(value="/request-ib",method =  RequestMethod.PUT)
    public ResponseEntity<BaseResponse<?>> requestIb(HttpServletRequest httpServletRequest){
        return ResponseEntity.ok(ibService.requestIb(httpServletRequest));
    }
    @RequestMapping(value="/get-link-ib",method =  RequestMethod.GET)
    public ResponseEntity<BaseResponse<LinkedList<UserProfile>>> getLinkIb(HttpServletRequest request) {
        return ResponseEntity.ok(ibService.getLinkIb(request));
    }

    @RequestMapping(value="/get-link-client",method =  RequestMethod.GET)
    public ResponseEntity<BaseResponse<LinkedList<UserProfile>>> getLinkClient(HttpServletRequest request) {
        return ResponseEntity.ok(ibService.getLinkClient(request));
    }

    @RequestMapping(value="/get-case-ib",method =  RequestMethod.GET)
    public ResponseEntity<BaseResponse<LinkedList<IB>>> getCaseIb(HttpServletRequest request) {
        return ResponseEntity.ok(ibService.getCaseIb(request));
    }
    @RequestMapping(value="/get-list-tree-ib",method =  RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> getListTreeIb(HttpServletRequest request) {
        return ResponseEntity.ok(ibService.getListTreeIb(request));
    }
    @RequestMapping(value="/add-register-ib",method =  RequestMethod.POST)
    public ResponseEntity<BaseResponse<?>> addRegisterIb(@RequestBody IbRegisterRequest request){
        return ResponseEntity.ok(ibService.addRegisterIb(request));
    }
    @RequestMapping(value="/verify-ib",method =  RequestMethod.GET)
    public ResponseEntity<BaseResponse<?>> verifyIb(@RequestParam String userId, @RequestParam String userGenId) {
        return ResponseEntity.ok(ibService.verifyIb(userId, userGenId));
    }
}
