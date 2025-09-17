package com.tcmarket.websocket.component;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.tcmarket.websocket.config.QueueEntry;
import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.dto.TradingViewData;
import com.tcmarket.websocket.service.RedisService;
import com.tcmarket.websocket.service.WSService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.RejectedExecutionHandler;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

import io.socket.client.IO;
import io.socket.emitter.Emitter;
import org.springframework.web.util.HtmlUtils;

@Component
public class ThreadUpdatePriceRealTime extends Thread {
    private static final Logger logger = LoggerFactory.getLogger(ThreadUpdatePriceRealTime.class);
    @Value("${socket-trading-view.host}")
    private String host;
    static private io.socket.client.Socket socket;

    static final int PORT = 5555;

    private final QueueEntry queueEntry;
    private final RedisService redisService;
    private final WSService wsService;
    private int corePoolSize = 50;
    private int maximumPoolSize = 100;
    private long keepAliveTime = 500;
    private TimeUnit unit = TimeUnit.SECONDS;

    private ArrayBlockingQueue<Runnable> workQueue = new ArrayBlockingQueue<>(100);

    private RejectedExecutionHandler handler = new ThreadPoolExecutor.CallerRunsPolicy();
    private ThreadPoolExecutor threadPoolExecutor = new ThreadPoolExecutor(corePoolSize,
            maximumPoolSize, keepAliveTime, unit, workQueue, handler);

    public ThreadUpdatePriceRealTime(QueueEntry queueEntry, RedisService redisService, WSService wsService) {
        this.queueEntry = queueEntry;
        this.redisService = redisService;
        this.wsService = wsService;
    }

    public void run() {
        try {
            socket = IO.socket("http://68.183.236.131:" + PORT);

            socket.on("multiple_tasks", new Emitter.Listener() {
                @Override
                public void call(Object... args) {
                    System.out.println("[ThreadUpdatePriceRealTime] [run] data multiple_tasks received: " + args[0]);

                    ThreadForwardPriceMarketFromTradingViewToClient threadForwardPriceMarketFromTradingViewToClient = new ThreadForwardPriceMarketFromTradingViewToClient(args[0].toString(),wsService);
                    threadForwardPriceMarketFromTradingViewToClient.start();

                    List<TradingViewData> dataParse = new Gson().fromJson(
                            args[0].toString(), new TypeToken<ArrayList<TradingViewData>>() {
                            }.getType()
                    );

                    if (!dataParse.isEmpty()) {
                        for (int i = 0; i < dataParse.size(); i++) {
                            threadPoolExecutor.execute(new RunThreadDataFromTradingView(dataParse.get(i)));
                        }
                    }
                    try {
                        Thread.sleep(100);
                    } catch (InterruptedException e) {
                        throw new RuntimeException(e);
                    }

                }
            });
            socket.connect();

        } catch (URISyntaxException e) {
            e.printStackTrace();
        }
    }


    public class RunThreadDataFromTradingView extends Thread {
        public final TradingViewData data;

        public RunThreadDataFromTradingView(TradingViewData data) {
            this.data = data;
        }

        @Override
        public void run() {

            //update giá vào các lệnh đang chạy trade trạng thái open order (queueMapOpenOder)
            UpdatePriceInQueueOpenOrder updatePriceInQueueOpenOrder = new UpdatePriceInQueueOpenOrder(data, queueEntry);
            updatePriceInQueueOpenOrder.start();

            //update giá vào các lệnh đang chạy trade trạng thái pending order (queueMapOpenOder)
            UpdatePriceInQueuePendingOrder updatePriceInQueuePendingOrder = new UpdatePriceInQueuePendingOrder(data, queueEntry);
            updatePriceInQueuePendingOrder.start();

            //update price of Symbol to redis
            ThreadUpdatePriceToRedis threadUpdatePriceToRedis = new ThreadUpdatePriceToRedis(data, redisService);
            threadUpdatePriceToRedis.start();
//                });
        }
    }
    public class ThreadForwardPriceMarketFromTradingViewToClient extends Thread{
        public final String data;
        private final WSService wsService;


        public ThreadForwardPriceMarketFromTradingViewToClient(String data, WSService wsService) {
            this.data = data;
            this.wsService = wsService;
        }

        @Override
        public void run() {
            wsService.notifyPriceMarket(HtmlUtils.htmlEscape(MessageUtils.CODE_MARKET_IN_TRADING_VIEW + data));
        }
    }

}





