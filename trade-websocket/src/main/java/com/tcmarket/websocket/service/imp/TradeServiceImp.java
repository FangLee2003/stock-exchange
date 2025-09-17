package com.tcmarket.websocket.service.imp;

import com.google.gson.Gson;
import com.tcmarket.websocket.component.RedisData;
import com.tcmarket.websocket.config.QueueEntry;
import com.tcmarket.websocket.constants.MessageUtils;
import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.dto.TotalBalance;
import com.tcmarket.websocket.dto.VolumeTotal;
import com.tcmarket.websocket.entity.AccountTransaction;
import com.tcmarket.websocket.entity.TransactionTrade;
import com.tcmarket.websocket.enums.TransactionTradeSideEnum;
import com.tcmarket.websocket.reponsitory.AccountTransactionRepository;
import com.tcmarket.websocket.reponsitory.TransactionTradeRepository;
import com.tcmarket.websocket.service.RedisService;
import com.tcmarket.websocket.service.TradeService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Timestamp;
import java.util.*;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.PriorityBlockingQueue;
import java.util.stream.Collectors;

@Service
public class TradeServiceImp implements TradeService {
    private final Logger LOG = LoggerFactory.getLogger(TradeServiceImp.class);
    private final TransactionTradeRepository transactionTradeRepository;
    private final AccountTransactionRepository accountTransactionRepository;
    private final JdbcTemplate jdbcTemplate;
    private final RedisService redisService;
    private final QueueEntry queueEntry;

    private final StringRedisTemplate stringRedisTemplate;

    public TradeServiceImp(TransactionTradeRepository transactionTradeRepository, AccountTransactionRepository accountTransactionRepository, JdbcTemplate jdbcTemplate, RedisService redisService, QueueEntry queueEntry, StringRedisTemplate stringRedisTemplate) {
        this.transactionTradeRepository = transactionTradeRepository;
        this.accountTransactionRepository = accountTransactionRepository;
        this.jdbcTemplate = jdbcTemplate;
        this.redisService = redisService;
        this.queueEntry = queueEntry;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Transactional
    @Override
    public TransactionTrade addTransactionTrade(Order request) {
        try {
            TransactionTrade transactionTrade = new TransactionTrade();
            transactionTrade.setId(request.getId());
            transactionTrade.setTransId(UUID.fromString(request.getTransId()));
            transactionTrade.setSymbol(request.getSymbol());
            transactionTrade.setVolume(request.getVolume());
            if (TransactionTradeSideEnum.BUY.getSide().equals(request.getSide())) {
                transactionTrade.setSide(TransactionTradeSideEnum.BUY);
            }
            if (TransactionTradeSideEnum.SELL.getSide().equals(request.getSide())) {
                transactionTrade.setSide(TransactionTradeSideEnum.SELL);
            }
            if (TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(request.getSide())) {
                transactionTrade.setSide(TransactionTradeSideEnum.BUY_LIMIT);
            }
            if (TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(request.getSide())) {
                transactionTrade.setSide(TransactionTradeSideEnum.SELL_LIMIT);
            }
            transactionTrade.setOpenPrice(request.getOpenPrice());
            transactionTrade.setCurrentPrice(request.getCurrentPrice());
            transactionTrade.setStopLoss(request.getStopLoss());
            transactionTrade.setTakeProfit(request.getTakeProfit());
            transactionTrade.setSwap(request.getSwap());
            transactionTrade.setCommission(request.getCommission());
            transactionTrade.setProfit(request.getProfit());
            transactionTrade.setCreatedDate(new Timestamp(System.currentTimeMillis()));
            transactionTrade.setActivationPrice(request.getActivationPrice());
            if (request.getOpenTime() != null) {
                transactionTrade.setOpenTime(new Timestamp(request.getOpenTime()));
            }
            if (request.getCloseTime() != null) {
                transactionTrade.setCloseTime(new Timestamp(request.getCloseTime()));
            }

            transactionTrade.setReason(request.getReason());
            if (TransactionTradeSideEnum.BUY.getSide().equals(request.getSideBefore())) {
                transactionTrade.setSideBefore(TransactionTradeSideEnum.BUY);
            }
            if (TransactionTradeSideEnum.SELL.getSide().equals(request.getSideBefore())) {
                transactionTrade.setSideBefore(TransactionTradeSideEnum.SELL);
            }
            if (TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(request.getSideBefore())) {
                transactionTrade.setSideBefore(TransactionTradeSideEnum.BUY_LIMIT);
            }
            if (TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(request.getSideBefore())) {
                transactionTrade.setSideBefore(TransactionTradeSideEnum.SELL_LIMIT);
            }
            transactionTradeRepository.save(transactionTrade);
            return transactionTrade;
        } catch (Exception e) {
            LOG.error("[ERROR] [TradeServiceImp] [addTransactionTrade] exception: " + e.getMessage());
        }
        return null;
    }

    @Transactional
    @Override
    public Object updateTransactionTrade(Order request) {
        try {
            TransactionTrade transactionTrade = transactionTradeRepository.getTransactionTrade(request.getId());
            if (TransactionTradeSideEnum.CANCEL.getSide().equals(request.getSide().toUpperCase()) && (TransactionTradeSideEnum.BUY.getSide().equals(request.getSideBefore().toUpperCase()) || TransactionTradeSideEnum.SELL.getSide().equals(request.getSideBefore().toUpperCase()))) {
                //Cập nhât lại ví
                AccountTransaction accountTransaction = accountTransactionRepository.getById(UUID.fromString(request.getTransId()));
                Double beforeAmount = accountTransaction.getBalance();
                Double afterAmount = accountTransaction.getBalance() + request.getProfit();
                accountTransaction.setBalance(afterAmount);
                accountTransaction.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                accountTransactionRepository.save(accountTransaction);
                LOG.info("[INFO] [TradeServiceImp] [updateTransactionTrade]: " + "Lưu biến động số dư tài khoản");
                insertTransactionHistory(accountTransaction.getId(), request.getProfit(), beforeAmount, afterAmount, 0.0, "USD", "GO-TRADE", "User Cancel");
                RedisData redisData = new RedisData(redisService, queueEntry, MessageUtils.TOTAL_BALANCE_REDIS + ":" + request.getTransId(), afterAmount, request);
                redisData.start();
            }
            if (Objects.nonNull(transactionTrade)) {
                transactionTrade.setSymbol(request.getSymbol());
                transactionTrade.setVolume(request.getVolume());
                if (TransactionTradeSideEnum.BUY.getSide().equals(request.getSide().toUpperCase())) {
                    transactionTrade.setSide(TransactionTradeSideEnum.BUY);
                }
                if (TransactionTradeSideEnum.SELL.getSide().equals(request.getSide().toUpperCase())) {
                    transactionTrade.setSide(TransactionTradeSideEnum.SELL);
                }
                if (TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(request.getSide().toUpperCase())) {
                    transactionTrade.setSide(TransactionTradeSideEnum.BUY_LIMIT);
                }
                if (TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(request.getSide().toUpperCase())) {
                    transactionTrade.setSide(TransactionTradeSideEnum.SELL_LIMIT);
                }
                if (TransactionTradeSideEnum.CANCEL.getSide().equals(request.getSide().toUpperCase())) {
                    transactionTrade.setSide(TransactionTradeSideEnum.CANCEL);
                }
                transactionTrade.setOpenPrice(request.getOpenPrice());
                transactionTrade.setCurrentPrice(request.getCurrentPrice());
                transactionTrade.setStopLoss(request.getStopLoss());
                transactionTrade.setTakeProfit(request.getTakeProfit());
                transactionTrade.setSwap(request.getSwap());
                transactionTrade.setCommission(request.getCommission());
                transactionTrade.setProfit(request.getProfit());
                transactionTrade.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                transactionTrade.setActivationPrice(request.getActivationPrice());
                if (request.getOpenTime() != null) {
                    transactionTrade.setOpenTime(new Timestamp(request.getOpenTime()));
                }
                if (request.getCloseTime() != null) {
                    transactionTrade.setCloseTime(new Timestamp(request.getCloseTime()));
                }

                transactionTrade.setReason(request.getReason());
                if (TransactionTradeSideEnum.BUY.getSide().equals(request.getSideBefore())) {
                    transactionTrade.setSideBefore(TransactionTradeSideEnum.BUY);
                }
                if (TransactionTradeSideEnum.SELL.getSide().equals(request.getSideBefore())) {
                    transactionTrade.setSideBefore(TransactionTradeSideEnum.SELL);
                }
                if (TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(request.getSideBefore())) {
                    transactionTrade.setSideBefore(TransactionTradeSideEnum.BUY_LIMIT);
                }
                if (TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(request.getSideBefore())) {
                    transactionTrade.setSideBefore(TransactionTradeSideEnum.SELL_LIMIT);
                }
                transactionTradeRepository.saveAndFlush(transactionTrade);
                return transactionTrade;
            }
        } catch (Exception e) {
            LOG.error("[ERROR] [TradeServiceImp] [updateTransactionTrade] exception: " + e.getMessage());
        }
        return null;
    }

    @Override
    public Object getResultTransactionTradeExists(String id) {
        boolean isCheckTransactionTradeId = false;
        String result = "00"; // Không tồn tại bản ghi
        String error = "01"; // Đã tồn tại bản ghi
        String sql = "SELECT check_id_transaction_trade_exists('" + id + "')";
        isCheckTransactionTradeId = jdbcTemplate.queryForObject(sql, Boolean.class);
        if (isCheckTransactionTradeId) {
            LOG.error("[TradeServiceImp] [getResultTransactionTradeExists] error: " + "Id đã tồn tại");
            return error;
        }
        return result;
    }

    @Override
    public Object getResultIdAccountTransactionExists(UUID id) {
        boolean isCheckTransactionTradeId = false;
        String result = "00";  // Không tồn tại bản ghi
        String error = "01"; // Đã tồn tại bản ghi
        String sql = "SELECT check_id_account_transaction_exists('" + id + "')";
        isCheckTransactionTradeId = jdbcTemplate.queryForObject(sql, Boolean.class);
        if (isCheckTransactionTradeId) {
            LOG.error("[TradeServiceImp] [getResultTransactionTradeExists] error: " + "Id đã tồn tại");
            return error;
        }
        return result;
    }

    @Transactional
    @Override
    public List<Order> updateTransactionTradeListOrder(List<Order> orders) {
        List<TransactionTrade> openOrder = new ArrayList<>();
        try {
            orders.parallelStream().forEach(order -> {
                TransactionTrade transactionTrade = new TransactionTrade();
                transactionTrade.setId(order.getId());
                transactionTrade.setTransId(UUID.fromString(order.getTransId()));
                transactionTrade.setSymbol(order.getSymbol());
                transactionTrade.setVolume(order.getVolume());

                if (TransactionTradeSideEnum.BUY.getSide().equals(order.getSide()) || TransactionTradeSideEnum.SELL.getSide().equals(order.getSide())) {
                    transactionTrade.setSide(TransactionTradeSideEnum.CANCEL);
                    transactionTrade.setReason(MessageUtils.CANCEL_REASON_USER);
                    //Cập nhât lại ví
                    AccountTransaction accountTransaction = accountTransactionRepository.getById(UUID.fromString(order.getTransId()));
                    Double beforeAmount = accountTransaction.getBalance();
                    Double afterAmount = accountTransaction.getBalance() + order.getProfit();
                    accountTransaction.setBalance(afterAmount);
                    accountTransaction.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                    accountTransactionRepository.save(accountTransaction);
                    LOG.info("[INFO] [TradeServiceImp] [updateTransactionTradeListOrder]: " + "Lưu biến động số dư tài khoản" + accountTransaction.getId());
                    insertTransactionHistory(accountTransaction.getId(), order.getProfit(), beforeAmount, afterAmount, 0.0, "USD", "GO-TRADE", "Chốt lời hoặc cắt lỗ từ hệ thống go-trade");
                    RedisData redisData = new RedisData(redisService, queueEntry, MessageUtils.TOTAL_BALANCE_REDIS + ":" + order.getTransId(), afterAmount, order);
                    redisData.start();
                }
                if (TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(order.getSide())) {
                    Order orderMargin = computingMargin(order);
                    if (Objects.isNull(orderMargin)) {
                        order.setSide(TransactionTradeSideEnum.CANCEL.getSide());
                        transactionTrade.setSide(TransactionTradeSideEnum.CANCEL);
                    } else {
                        order = orderMargin;
                        transactionTrade.setSide(TransactionTradeSideEnum.BUY);
                    }
                }
                if (TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(order.getSide())) {
                    Order orderMargin = computingMargin(order);
                    if (Objects.isNull(orderMargin)) {
                        order.setSide(TransactionTradeSideEnum.CANCEL.getSide());
                        transactionTrade.setSide(TransactionTradeSideEnum.CANCEL);
                        transactionTrade.setReason(MessageUtils.CANCEL_REASON_SYSTEM);
                    } else {
                        order = orderMargin;
                        transactionTrade.setSide(TransactionTradeSideEnum.SELL);
                    }

                }
                transactionTrade.setOpenPrice(order.getOpenPrice());
                transactionTrade.setCurrentPrice(order.getCurrentPrice());
                transactionTrade.setStopLoss(order.getStopLoss());
                transactionTrade.setTakeProfit(order.getTakeProfit());
                transactionTrade.setSwap(order.getSwap());
                transactionTrade.setCommission(order.getCommission());
                transactionTrade.setProfit(order.getProfit());
                transactionTrade.setUpdatedDate(new Timestamp(System.currentTimeMillis()));
                transactionTrade.setActivationPrice(order.getActivationPrice());
                if (order.getOpenTime() != null) {
                    transactionTrade.setOpenTime(new Timestamp(order.getOpenTime()));
                }
                if (order.getCloseTime() != null) {
                    transactionTrade.setCloseTime(new Timestamp(order.getCloseTime()));
                }
                if (TransactionTradeSideEnum.BUY.getSide().equals(order.getSideBefore())) {
                    transactionTrade.setSideBefore(TransactionTradeSideEnum.BUY);
                }
                if (TransactionTradeSideEnum.SELL.getSide().equals(order.getSideBefore())) {
                    transactionTrade.setSideBefore(TransactionTradeSideEnum.SELL);
                }
                if (TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(order.getSideBefore())) {
                    transactionTrade.setSideBefore(TransactionTradeSideEnum.BUY_LIMIT);
                }
                if (TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(order.getSideBefore())) {
                    transactionTrade.setSideBefore(TransactionTradeSideEnum.SELL_LIMIT);
                }
                openOrder.add(transactionTrade);
            });
            LOG.info("[INFO] [TradeServiceImp] [updateTransactionTradeListOrder] data openOrder: " + openOrder);
            transactionTradeRepository.saveAll(openOrder);
            return orders;
        } catch (Exception e) {
            LOG.error("[ERROR] [TradeServiceImp] [updateTransactionTradeListOrder] exception: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    @Override
    public Order computingMargin(Order order) {
        // Tính toán margin
        Double marginCurrent = 0d;
        Double volume = 0.0d;
        switch (order.getSide().toUpperCase()) {
            case MessageUtils.SIDE_BUY:
                marginCurrent += (order.getCurrentPrice() * order.getVolume() * order.getLeverage() * order.getContractSize());
                volume += order.getVolume();
                break;
            case MessageUtils.SIDE_SELL:
                marginCurrent -= (order.getCurrentPrice() * order.getVolume() * order.getLeverage() * order.getContractSize());
                volume -= order.getVolume();
                break;
            default:
                break;
        }
        LOG.info("[TradeServiceImp] [computingMargin] marginCurrent: " + marginCurrent);

        if (redisService.containKey(MessageUtils.TOTAL_BALANCE_REDIS + ":" + order.getTransId())) {
            Object jsonTotalProfit = redisService.getValue(MessageUtils.TOTAL_BALANCE_REDIS + ":" + order.getTransId());
            TotalBalance totalBalance = new Gson().fromJson((String) jsonTotalProfit.toString().replace(MessageUtils.TOTAL_BALANCE, ""), TotalBalance.class);

            LOG.info("[TradeServiceImp] [computingMargin] totalProfix before: " + totalBalance.toString());
            //lấy volume theo mã
            PriorityBlockingQueue<VolumeTotal> volumeTotals = this.queueEntry.queueMapVolumeTotal.get(order.getTransId());
            if (Objects.isNull(volumeTotals)) {
                volumeTotals = new PriorityBlockingQueue<>();
                VolumeTotal volume1 = new VolumeTotal();
                volume1.setSymbol(order.getSymbol());
                volume1.setVolume(volume);
                volume1.setMargin(marginCurrent);
                volumeTotals.add(volume1);
                this.queueEntry.putQueueMapVolumeTotal(order.getTransId(), volumeTotals);
            } else {
                List<VolumeTotal> volumeTotal = volumeTotals.stream().filter(volumeTotal1 -> volumeTotal1.getSymbol().equals(order.getSymbol())).collect(Collectors.toList());
                if (volumeTotal.isEmpty()) {
                    VolumeTotal volumeTotal1 = new VolumeTotal();
                    volumeTotal1.setSymbol(order.getSymbol());
                    volumeTotal1.setVolume(volume);
                    volumeTotal1.setMargin(marginCurrent);
                    volumeTotals.add(volumeTotal1);
                } else {
                    volumeTotals.removeAll(volumeTotal);
                    Double volumeNew = volumeTotal.get(0).getVolume() + volume;
                    if (volumeNew != 0.0) {
                        volumeTotal.get(0).setVolume(volumeNew);
                        volumeTotal.get(0).setMargin(volumeTotal.get(0).getMargin() + marginCurrent);
                        volumeTotals.addAll(volumeTotal);
                    }
                }
                this.queueEntry.putQueueMapVolumeTotal(order.getTransId(), volumeTotals);
            }
            Double levelMargin = 0.0;
            DoubleSummaryStatistics summaryStatisticsMargin = volumeTotals.stream().mapToDouble((o) -> Math.abs(o.getMargin())).summaryStatistics();
            Double margin = summaryStatisticsMargin.getSum();
            if (margin == 0) {
                levelMargin = 0.0;
            } else {
                levelMargin = totalBalance.getEquity() / margin * 100;
                if (Math.abs(levelMargin) < MessageUtils.MARGIN_LEVEL) {
                    return null;
                }
            }

            LOG.info("[TradeServiceImp] [computingMargin] levelMargin: " + levelMargin);
            Double freeMargin = totalBalance.getEquity() - margin;
            totalBalance.setMargin(margin);
            totalBalance.setMarginLevel(levelMargin);
            totalBalance.setFreeFunds(freeMargin);
            LOG.info("[TradeServiceImp] [computingMargin] totalProfix after: " + totalBalance.toString());

            ThreadSetValueToRedis threadSetValueToRedis = new ThreadSetValueToRedis(redisService, MessageUtils.TOTAL_BALANCE_REDIS + ":" + order.getTransId(), totalBalance.toString());
            threadSetValueToRedis.start();

            order.setMargin(margin);
        } else {
            LOG.error("[TradeServiceImp] [computingMargin] chưa tồn tại trên totalProfit: ");
            return null;
        }
        return order;
    }

    @Override
    public void getOrderFromRedis() {
        Set<String> keys = stringRedisTemplate.keys("ORDER:*");

        for (String key : keys) {
            Object jsonOrderOpen = redisService.getValue(key);
            Order order = new Gson().fromJson(jsonOrderOpen.toString().replace("Order", ""), Order.class);
            if (TransactionTradeSideEnum.BUY.getSide().equals(order.getSide()) || TransactionTradeSideEnum.SELL.getSide().equals(order.getSide())) {
                queueEntry.putQueueMapOpenOder(order.getSymbol(), order);
            }
            if (TransactionTradeSideEnum.BUY_LIMIT.getSide().equals(order.getSide()) || TransactionTradeSideEnum.SELL_LIMIT.getSide().equals(order.getSide())) {
                queueEntry.putQueueMapPendingOrder(order);
            }
        }
    }


    public String insertTransactionHistory(UUID transId, Double amount, Double beforeAmount, Double afterAmount, Double exchangeRate, String currency, String transType, String note) {
        //su call trigger
        String result = null;
        try {
            LOG.info("[INFO] [TradeServiceImp] [insertTransactionHistory]: call sequence nextval('get_ft_transaction_history')");
            String sequenceFTSql = "SELECT nextval('get_ft_transaction_history')";
            String FT = "FT" + String.valueOf(jdbcTemplate.queryForObject(sequenceFTSql, Object.class));
            LOG.info("[INFO] [TradeServiceImp] [insertTransactionHistory]:  " + FT);

            String sql = "SELECT p_insert_transaction_history(?,?,?,?,?,?,?,?,?)";
            LOG.info("[INFO] [TradeServiceImp] [insertTransactionHistory]: call trigger p_insert_transaction_history");
            LOG.info("[INFO] [TradeServiceImp] [insertTransactionHistory]: insert data :" + String.format("SELECT p_insert_transaction_history(%s,%s,%s,%s,%s,%s,%s,%s,%s)", transId.toString(), FT, String.valueOf(amount), String.valueOf(beforeAmount), String.valueOf(afterAmount), String.valueOf(exchangeRate), currency, transType, note));

            result = String.valueOf(jdbcTemplate.queryForObject(sql, new Object[]{transId, FT, amount, beforeAmount, afterAmount, exchangeRate, currency, transType, note}, Object.class));
            LOG.info("[INFO] [TradeServiceImp] [insertTransactionHistory]: result = " + result);
            return result;
        } catch (Exception e) {
            LOG.error("[ERROR] [TradeServiceImp] [insertTransactionHistory]: " + e.getMessage());
            return "99";
        }
    }

    public class ThreadSetValueToRedis extends Thread {
        private final RedisService redisService;
        private final String key;
        private final String totalBalance;

        public ThreadSetValueToRedis(RedisService redisService, String key, String totalBalance) {
            this.redisService = redisService;
            this.key = key;
            this.totalBalance = totalBalance;
        }

        @Override
        public void run() {
            LOG.info("[TradeServiceImp] [ThreadSetValueToRedis] run Thread push key to Redis: " + totalBalance);
            redisService.setValue(key, totalBalance);
        }
    }

    private Order computingMarginCancel(Order order) {
        // Tính toán margin
        Double marginCurrent = 0D;
        switch (order.getSide().toUpperCase()) {
            case MessageUtils.SIDE_BUY:
                marginCurrent += (order.getCurrentPrice() * order.getVolume() * order.getLeverage() * order.getContractSize());
                break;
            case MessageUtils.SIDE_SELL:
                marginCurrent -= (order.getCurrentPrice() * order.getVolume() * order.getLeverage() * order.getContractSize());
                break;
            default:
                break;
        }
        LOG.info("[TradeServiceImp] [computingMarginCancel] marginCurrent: " + marginCurrent);

        if (redisService.containKey(order.getTransId())) {

            Object jsonTotalProfit = redisService.getValue(order.getTransId());
            TotalBalance totalBalance = new Gson().fromJson((String) jsonTotalProfit.toString().replace(MessageUtils.TOTAL_BALANCE, ""), TotalBalance.class);

            LOG.info("[TradeServiceImp] [computingMarginCancel] totalProfix before: " + totalBalance.toString());

            Double margin = totalBalance.getMargin() + marginCurrent;
            Double levelMargin = totalBalance.getEquity() / margin * 100;
            LOG.info("[TradeServiceImp] [computingMarginCancel] levelMargin: " + levelMargin);
//            if (levelMargin < MessageUtils.MARGIN_LEVEL) {
//                return null;
//            }
            Double freeMargin = totalBalance.getEquity() - margin;
            totalBalance.setMargin(margin);
            totalBalance.setMarginLevel(levelMargin);
            totalBalance.setFreeFunds(freeMargin);
            LOG.info("[TradeServiceImp] [computingMarginCancel] totalProfix after: " + totalBalance.toString());

            ThreadSetValueToRedis threadSetValueToRedis = new ThreadSetValueToRedis(redisService, order.getTransId(), totalBalance.toString());
            threadSetValueToRedis.start();
            //  redisService.setValue(order.getTransId(), totalBalance.toString());
            order.setMargin(margin);

        } else {
            LOG.error("[TradeServiceImp] [computingMarginCancel] chưa tồn tại trên totalProfit: ");
            return null;
        }
        return order;
    }

}
