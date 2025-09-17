package com.tcmarket.api.utils;


import com.tcmarket.api.common.BaseResponseBankMsbVa;
import com.tcmarket.api.dto.request.CreateVABankMsbVaRequest;
import com.tcmarket.api.dto.request.DoAuthBankMsbVaRequest;
import com.tcmarket.api.dto.request.GenQrRequest;
import com.tcmarket.api.dto.response.CreateVABankMsbVaResponse;
import com.tcmarket.api.dto.response.DoAuthBankMsbVaResponse;
import com.tcmarket.api.dto.response.GenQrResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;

import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;


public class CallApiUtils {
    private static final Logger log = LoggerFactory.getLogger(CallApiUtils.class);

    public static BaseResponseBankMsbVa<DoAuthBankMsbVaResponse> doAuth(String url, DoAuthBankMsbVaRequest request) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<String> entity = new HttpEntity<>(request.toString(), headers);
        System.out.println(entity.getBody());
        RestTemplate restTemplate = new RestTemplate();
        log.info("[INFO] [CallApiUtils] [doAuth] request to url:" + url + " request: " + request.toString());
        try {
            BaseResponseBankMsbVa<DoAuthBankMsbVaResponse> response = restTemplate.exchange(url, HttpMethod.POST, entity, new ParameterizedTypeReference<BaseResponseBankMsbVa<DoAuthBankMsbVaResponse>>() {
            }).getBody();
            log.info("[INFO] [CallApiUtils] [doAuth] response :" + response.toString());
            return response;
        } catch (Exception e) {
            log.error("[ERROR] [CallApiUtils] [doAuth] : call thất bại " + e.getMessage());
            return null;
        }
    }
    public static BaseResponseBankMsbVa<CreateVABankMsbVaResponse> createVA(String url, CreateVABankMsbVaRequest request) {
        HttpHeaders headers = new HttpHeaders();
        HttpEntity<String> entity = new HttpEntity<>(request.toString(), headers);
        System.out.println(entity.getBody());
        RestTemplate restTemplate = new RestTemplate();
        log.info("[INFO] [CallApiUtils] [createVA] request to url:" + url + " request: " + request.toString());
        try {
            BaseResponseBankMsbVa<CreateVABankMsbVaResponse> response = restTemplate.exchange(url, HttpMethod.POST, entity, new ParameterizedTypeReference<BaseResponseBankMsbVa<CreateVABankMsbVaResponse>>() {
            }).getBody();
            log.info("[INFO] [CallApiUtils] [createVA] response :" + response.toString());
            return response;
        } catch (Exception e) {
            log.error("[ERROR] [CallApiUtils] [createVA] : call thất bại " + e.getMessage());
            return null;
        }


    }
    private GenQrResponse genQrCode(GenQrRequest request) {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("x-client-id", "69156325-436c-45b0-8d1a-c4625090902b");
        headers.set("x-api-key", "82543f5a-91ef-486c-a5f9-e1ce69b591e2");
        HttpEntity<GenQrRequest> entity = new HttpEntity<>(request, headers);

        RestTemplate restTemplate = new RestTemplate();
        log.info("[INFO] [AccountServiceImp] [genQrCode] request to VietQr:" + request.toString());
        try {
            GenQrResponse response = restTemplate.exchange("https://api.vietqr.io/v2/generate", HttpMethod.POST, entity, GenQrResponse.class).getBody();
            log.info("[INFO] [AccountServiceImp] [genQrCode] response to VietQr:" + response);
            return response;
        } catch (Exception e) {
            log.error("[ERROR] [AccountServiceImp] [genQrCode]: call sang VietQr thất bại " + e.getMessage());
            return null;
        }


    }
}
