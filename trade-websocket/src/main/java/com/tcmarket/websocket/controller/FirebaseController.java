package com.tcmarket.websocket.controller;

import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.service.imp.FirebaseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.PriorityBlockingQueue;

@RestController
@RequestMapping("/api/firebase")
public class FirebaseController {

    @Autowired
    FirebaseService firebaseService;

    @PostMapping("/create-order-firebase")
    public String createOrder(@RequestBody Order order ) throws InterruptedException, ExecutionException {
        return firebaseService.createOrder(order);
    }

    @PutMapping("/update-order-firebase")
    public String updateOrder(@RequestBody Order order  ) throws InterruptedException, ExecutionException {
        return firebaseService.updateOrder(order);
    }
    @RequestMapping(value="/save-transaction-trade-by-date",method =  RequestMethod.GET)
    public ResponseEntity<?> getTransactionTradeByDate(@RequestParam Date date) {
        return ResponseEntity.ok(firebaseService.getTransactionTradeByDate(date));
    }
    @RequestMapping(value="/get-orders-from-database",method =  RequestMethod.GET)
    public ResponseEntity<?> getOrdersFromDatabase(@RequestParam Date date) {
        return ResponseEntity.ok(firebaseService.getOrdersFromDatabase(date));
    }
    @GetMapping("/get-list-orders")
    public Map<String, PriorityBlockingQueue<Order>> getOrder() throws InterruptedException, ExecutionException{
        return firebaseService.getListOrders();
    }
    @GetMapping("/get-list-limit-orders")
    public List<Order> getListLimitOrders() throws InterruptedException, ExecutionException{
        return firebaseService.getListLimitOrders();
    }
}
