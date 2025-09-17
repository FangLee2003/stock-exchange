package com.tcmarket.websocket.config;


import com.tcmarket.websocket.component.*;
import com.tcmarket.websocket.reponsitory.AccountTransactionRepository;
import com.tcmarket.websocket.reponsitory.VolumeTotalRepository;
import com.tcmarket.websocket.service.RedisService;
import com.tcmarket.websocket.service.WSService;
import com.tcmarket.websocket.service.imp.FirebaseService;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.core.StringRedisTemplate;

import javax.annotation.PostConstruct;
import java.util.concurrent.ExecutionException;


@Configuration
public class ThreadConfig {
    private final QueueEntry queueEntry;
    private final RedisService redisService;
    private final WSService wsService;
    private final StringRedisTemplate redisTemplate;

    private final AccountTransactionRepository accountTransactionRepository;
    private final FirebaseService firebaseService;
    private final VolumeTotalRepository volumeTotalRepository;

    public ThreadConfig(QueueEntry queueEntry, RedisService redisService, WSService wsService, StringRedisTemplate redisTemplate, AccountTransactionRepository accountTransactionRepository, FirebaseService firebaseService, VolumeTotalRepository volumeTotalRepository) {
        this.queueEntry = queueEntry;
        this.redisService = redisService;
        this.wsService = wsService;
        this.redisTemplate = redisTemplate;
        this.accountTransactionRepository = accountTransactionRepository;
        this.firebaseService = firebaseService;
        this.volumeTotalRepository = volumeTotalRepository;
    }

    @PostConstruct
    public void init() throws ExecutionException, InterruptedException {
        //Start thread update profit in redis
        ThreadUpdateProfitInRedis threadUpdateProfitInRedis = new ThreadUpdateProfitInRedis(queueEntry, redisService, firebaseService, accountTransactionRepository, wsService);
        threadUpdateProfitInRedis.start();
//        //Start Thread Update real time price from Trading view
        ThreadUpdatePriceRealTime threadUpdatePriceRealTime = new ThreadUpdatePriceRealTime(queueEntry, redisService, wsService);
        threadUpdatePriceRealTime.start();
//        //Start Thread update change from trading view to redis
        ThreadChpToRedis threadChnToRedis = new ThreadChpToRedis(redisService, redisTemplate);
        threadChnToRedis.start();
//        //Start sent total balance to client online
        ThreadSendToClientOnline threadSendToClientOnline = new ThreadSendToClientOnline(redisService, wsService, queueEntry);
        threadSendToClientOnline.start();
        //Loading data to firebase
        this.queueEntry.loadingDataToFire();

        //Start Thread save VolumeTotal to database
        ThreadUpdateTotalVolumeToDatabase threadUpdateTotalVolumeToDatabase = new ThreadUpdateTotalVolumeToDatabase(queueEntry,volumeTotalRepository);
        threadUpdateTotalVolumeToDatabase.start();

        try {
            Thread.sleep(3000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

    }
}
