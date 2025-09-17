package com.tcmarket.websocket.component;

import com.tcmarket.websocket.config.QueueEntry;
import com.tcmarket.websocket.dto.TradingViewData;

public class UpdatePriceInQueuePendingOrder extends Thread {
    private final TradingViewData data;
    private final QueueEntry queueEntry;

    public UpdatePriceInQueuePendingOrder(TradingViewData data, QueueEntry queueEntry) {
        this.data = data;
        this.queueEntry = queueEntry;
    }


    @Override
    public void run() {

        if (data.getBid() != null) {
            //  logger.warn("[UpdatePriceInQueuePendingOrder] [run] data price received : " + data.toString());
            queueEntry.updatePricePendingOrder(data.getExchange() + ":" + data.getSymbol(), data.getBid());
        }

        try {
            Thread.sleep(200);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }
    }

}
