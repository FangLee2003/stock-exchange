package com.tcmarket.websocket.component;

import com.google.gson.Gson;
import com.tcmarket.websocket.config.QueueEntry;

import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.TotalBalance;
import com.tcmarket.websocket.reponsitory.AccountTransactionRepository;
import com.tcmarket.websocket.service.RedisService;
import com.tcmarket.websocket.service.WSService;
import com.tcmarket.websocket.service.imp.FirebaseService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.springframework.stereotype.Component;

import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.concurrent.*;
import java.util.stream.Collectors;


@Component
public class ThreadUpdateProfitInRedis extends Thread {


    private final QueueEntry queueEntry;


    private final RedisService redisService;
    private final FirebaseService firebaseService;

    private final AccountTransactionRepository accountTransactionRepository;
    private final WSService wsService;
    private final Logger LOG = LoggerFactory.getLogger(ThreadUpdateProfitInRedis.class);
    private int corePoolSize = 50;
    private int maximumPoolSize = 100;
    private long keepAliveTime = 500;
    private TimeUnit unit = TimeUnit.SECONDS;

    private ArrayBlockingQueue<Runnable> workQueue = new ArrayBlockingQueue<>(100);

    private RejectedExecutionHandler handler = new ThreadPoolExecutor.CallerRunsPolicy();
    private ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(corePoolSize,
            maximumPoolSize, keepAliveTime, unit, workQueue, handler);

    public ThreadUpdateProfitInRedis(QueueEntry queueEntry, RedisService redisService, FirebaseService firebaseService, AccountTransactionRepository accountTransactionRepository, WSService wsService) {
        this.queueEntry = queueEntry;
        this.redisService = redisService;
        this.firebaseService = firebaseService;
        this.accountTransactionRepository = accountTransactionRepository;
        this.wsService = wsService;
    }

    public void run() {

        LOG.info("[UpdateProfitInRedis] [run] tính tổng profit câp nhật lên redis");
        while (true) {

            while (this.queueEntry.queueMapOpenOder.size() > 0) {
                //Lay list Tai khoan giao dinh
                List<String> listTransIds = accountTransactionRepository.getListAccountTransaction();

                if (!listTransIds.isEmpty()) {
                    for (int i = 0; i < listTransIds.size(); i++) {
                        threadPoolExecutor.execute(new TotalProfit(listTransIds.get(i), this.queueEntry.queueMapOpenOder, this.queueEntry.clientConnections, wsService));
                    }
                }
//                listTransIds.parallelStream().forEach(transId -> {
//                    //  LOG.info("[UpdateProfitInRedis] [run] " + transId);
//                    TotalProfit totalProfit = new TotalProfit(transId, this.queueEntry.queueMapOpenOder, this.queueEntry.clientConnections, wsService);
//                    totalProfit.start();
//                });
//                LOG.info("[UpdateProfitInRedis] [run] -----------------------------------------------THE END------------------------------------------------------");
                try {
                    Thread.sleep(2000);
                } catch (Exception e) {
                    System.out.println(e.getMessage());
                }
            }

        }


    }


    public class TotalProfit extends Thread {
        private String transId;
        private Map<String, PriorityBlockingQueue<Order>> queueMap;
        //Lưu các kết nối với socket
        private Map<String, String> clientConnections = new ConcurrentHashMap<>();
        private WSService wsService;

        public TotalProfit(String transId, Map<String, PriorityBlockingQueue<Order>> queueMap, Map<String, String> clientConnections, WSService wsService) {
            this.transId = transId;
            this.queueMap = queueMap;
            this.clientConnections = clientConnections;
            this.wsService = wsService;
        }

        @Override
        public void run() {
            Double totalProfit = 0d;

            for (String key : queueMap.keySet()) {
                PriorityBlockingQueue<Order> priorityBlockingQueue = queueMap.get(key);
                if (priorityBlockingQueue.size() == 0) {
                    continue;
                }
                DoubleSummaryStatistics profit = priorityBlockingQueue.stream().filter(order -> order.getTransId().equals(transId)).mapToDouble((o) -> o.getProfit()).summaryStatistics();
                totalProfit += profit.getSum();

                ThreadSendOrderToClient threadSendOrderToClient = new ThreadSendOrderToClient(wsService, priorityBlockingQueue.stream().collect(Collectors.toList()), clientConnections, firebaseService, redisService, queueEntry);
                threadSendOrderToClient.start();

            }

            LOG.info("[UpdateProfitInRedis] [TotalProfit] transId : " + transId + " totalProfit: " + totalProfit);
            if (totalProfit != 0d) {
                Object jsonTotalProfit = redisService.getValue(MessageUtils.TOTAL_BALANCE_REDIS + ":" + transId);
                if (Objects.nonNull(jsonTotalProfit)) {
                    TotalBalance totalBalance = new Gson().fromJson((String) jsonTotalProfit.toString().replace(MessageUtils.TOTAL_BALANCE, ""), TotalBalance.class);
                    if (!totalBalance.getProfit().equals(totalProfit)) {
                        totalBalance.updateTotalProfit(totalProfit);

                        LOG.info("[UpdateProfitInRedis] [totalBalance] transId: " + transId + " totalBalance: " + totalBalance.toString());

                        ThreadSendTotalBalanceToClient threadSendTotalBalanceToClient = new ThreadSendTotalBalanceToClient(wsService, totalBalance, transId, clientConnections);
                        threadSendTotalBalanceToClient.start();

                        redisService.setValue(MessageUtils.TOTAL_BALANCE_REDIS + ":" + transId, totalBalance.toString());

                    }
                }
            }

//            try {
//                Thread.sleep(2000);
//            } catch (Exception e) {
//                System.out.println(e.getMessage());
//            }
        }
    }
}
