package com.tcmarket.websocket.controller;

import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.TransactionTradeRequest;
import com.tcmarket.websocket.service.TradeService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.UUID;


@RestController
@RequestMapping("/api/trade")
public class TradeController {

    private final   TradeService tradeService;

    public TradeController(TradeService tradeService) {
        this.tradeService = tradeService;
    }


    @RequestMapping(value="/add-transaction-trade",method =  RequestMethod.POST)
    public ResponseEntity<?> addTransactionTrade(@RequestBody Order request){
        return ResponseEntity.ok(tradeService.addTransactionTrade(request));
    }
    @RequestMapping(value="/update-transaction-trade",method =  RequestMethod.PUT)
    public ResponseEntity<?> updateTransactionTrade(@RequestBody Order request){
        return ResponseEntity.ok(tradeService.updateTransactionTrade(request));
    }
    @RequestMapping(value="/get-result-transaction_trade_exists",method =  RequestMethod.GET)
    public ResponseEntity<?> getResultTransactionTradeExists(@RequestParam String id) {
        return ResponseEntity.ok(tradeService.getResultTransactionTradeExists(id));
    }

    @RequestMapping(value="/get-result-id-account-transaction_exists",method =  RequestMethod.GET)
    public ResponseEntity<?> getResultIdAccountTransactionExists(@RequestParam UUID id) {
        return ResponseEntity.ok(tradeService.getResultIdAccountTransactionExists(id));
    }
//    @RequestMapping(value="/get-order-open-from-redis",method =  RequestMethod.GET)
//    public ResponseEntity<?> getOrderOpenFromRedis() {
//        return ResponseEntity.ok(tradeService.getOrderOpenFromRedis());
//    }
//    @RequestMapping(value="/get-order-pending-from-redi",method =  RequestMethod.GET)
//    public ResponseEntity<?> getOrderPendingFromRedis() {
//        return ResponseEntity.ok(tradeService.getOrderPendingFromRedis());
//    }
}
