package com.tcmarket.websocket.service.imp;

import com.google.api.core.ApiFuture;
import com.google.cloud.firestore.*;
import com.google.firebase.cloud.FirestoreClient;
import com.tcmarket.websocket.dto.Order;
import com.tcmarket.websocket.entity.TransactionTrade;
import com.tcmarket.websocket.reponsitory.TransactionTradeRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import java.util.concurrent.PriorityBlockingQueue;

@Service
public class FirebaseService {
    private final TransactionTradeRepository transactionTradeRepository;
    private final Logger LOG = LoggerFactory.getLogger(FirebaseService.class);


    public FirebaseService(TransactionTradeRepository transactionTradeRepository) {
        this.transactionTradeRepository = transactionTradeRepository;
    }

    public String createOrder(Order order) throws InterruptedException, ExecutionException {
        String symbol = order.getSymbol();
        Firestore dbFirestore = FirestoreClient.getFirestore();
        ApiFuture<WriteResult> collectionsApiFuture = dbFirestore.collection(symbol).document(order.getId()).set(order);
        return collectionsApiFuture.get().getUpdateTime().toString();
    }

    public List<Order> getListLimitOrders() throws ExecutionException, InterruptedException {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        List<Order> limitOrders = new ArrayList<>();

        List<String> allCollectionNames = getAllCollectionNames(dbFirestore);

        for (String collectionName : allCollectionNames) {
            limitOrders.addAll(getLimitOrdersFromCollection(collectionName, dbFirestore));
        }

        return limitOrders;
    }

    private List<Order> getLimitOrdersFromCollection(String collectionName, Firestore firestore) throws InterruptedException, ExecutionException {
        CollectionReference collection = firestore.collection(collectionName);

        Query query = collection
                .whereEqualTo("closeTime", null)
                .whereIn("side", Arrays.asList("BUY_LIMIT", "SELL_LIMIT"));

        ApiFuture<QuerySnapshot> querySnapshot = query.get();
        List<Order> limitOrders = new ArrayList<>();

        for (QueryDocumentSnapshot document : querySnapshot.get().getDocuments()) {
            Order order = document.toObject(Order.class);
            limitOrders.add(order);
        }

        return limitOrders;
    }

    public Map<String, PriorityBlockingQueue<Order>> getListOrders() throws InterruptedException, ExecutionException {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        Map<String, PriorityBlockingQueue<Order>> symbolDataMap = new ConcurrentHashMap<String, PriorityBlockingQueue<Order>>();

        List<String> allCollectionNames = getAllCollectionNames(dbFirestore);

        for (String collectionName : allCollectionNames) {
            symbolDataMap.put(collectionName, getOrdersFromCollection(collectionName, dbFirestore));
        }
        return symbolDataMap;
    }

    private List<String> getAllCollectionNames(Firestore firestore) throws InterruptedException, ExecutionException {
        List<String> collectionNames = new ArrayList<>();
        Iterable<CollectionReference> collections = firestore.listCollections();

        for (CollectionReference collectionReference : collections) {
            collectionNames.add(collectionReference.getId());
        }

        return collectionNames;
    }

    private PriorityBlockingQueue<Order> getOrdersFromCollection(String collectionName, Firestore firestore) throws InterruptedException, ExecutionException {
        CollectionReference collection = firestore.collection(collectionName);
        Query query = collection.whereEqualTo("closeTime", null)
                .whereIn("side", Arrays.asList("BUY", "SELL"));
        ;

        ApiFuture<QuerySnapshot> querySnapshot = query.get();
        PriorityBlockingQueue<Order> ordersWithNullCloseTime = new PriorityBlockingQueue<>();

        for (QueryDocumentSnapshot document : querySnapshot.get().getDocuments()) {
            Order order = document.toObject(Order.class);
            ordersWithNullCloseTime.add(order);
        }

        return ordersWithNullCloseTime;
    }

    public String updateOrder(Order order) throws InterruptedException, ExecutionException {
        String symbol = order.getSymbol();
        Firestore dbFirestore = FirestoreClient.getFirestore();
        ApiFuture<WriteResult> collectionsApiFuture = dbFirestore.collection(symbol).document(order.getId()).set(order);
        return collectionsApiFuture.get().getUpdateTime().toString();
    }

    public Object getTransactionTradeByDate(Date date) {
        try {
            PriorityBlockingQueue<Order> orders = getOrdersFromDatabase(date);
            if (!orders.isEmpty()) {
                for (Order order : orders) {
                    saveTradeToFirebase(order);
                }
                return "Operation completed successfully.";
            } else {
                LOG.error("[ERROR] [FirebaseService] [getTransactionTradeByDate] error: " + "No Data");
            }
        } catch (Exception e) {
            LOG.error("[ERROR] [TradeServiceImp] [getTransactionTradeByDate] exception: " + e.getMessage());
        }
        return null;
    }

    public void saveTradeToFirebase(Order orders) {
        Firestore dbFirestore = FirestoreClient.getFirestore();
        CollectionReference collection = dbFirestore.collection(orders.getSymbol());
        ApiFuture<WriteResult> result = collection.document(orders.getId()).set(orders);

        try {
            LOG.info("[INFO] [FirebaseService] [saveTradeToFirebase] symbol:id -->" + orders.getSymbol() + ":" + orders.getId() + " Update time: " + result.get().getUpdateTime());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public PriorityBlockingQueue<Order> getOrdersFromDatabase(Date date) {
        List<TransactionTrade> tradesByDate = transactionTradeRepository.getTransactionTradeByDate(date);
        if (!tradesByDate.isEmpty()) {
            PriorityBlockingQueue<Order> orders = new PriorityBlockingQueue<>();
            tradesByDate.stream().forEach(trade -> {
                Order order = new Order();
                order.setId(trade.getId());
                order.setTransId(String.valueOf(trade.getTransId()));
                order.setSymbol(trade.getSymbol());
                order.setVolume(trade.getVolume());
                order.setSide(String.valueOf(trade.getSide()));
                order.setOpenPrice(trade.getOpenPrice());
                order.setCurrentPrice(trade.getCurrentPrice());
                order.setStopLoss(trade.getStopLoss());
                order.setTakeProfit(trade.getTakeProfit());
                order.setSwap(trade.getSwap());
                order.setCommission(trade.getCommission());
                order.setProfit(trade.getProfit());
                order.setActivationPrice(trade.getActivationPrice());
                order.setReason(trade.getReason());
                order.setOpenTime(trade.getOpenTime().getTime());
                if (trade.getCloseTime() != null) {
                    order.setCloseTime(trade.getCloseTime().getTime());
                }
                orders.add(order);
            });
            return orders;
        } else {
            LOG.error("[ERROR] [FirebaseService] [getOrdersFromeDatabase] error: " + "No Data");
            return null;
        }
    }

}
