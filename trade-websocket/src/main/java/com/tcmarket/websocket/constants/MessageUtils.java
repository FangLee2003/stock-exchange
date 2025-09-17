package com.tcmarket.websocket.constants;

public class MessageUtils {
    public static final String CODE_TRANSACTION = "TC";
    public static final String SIDE_BUY = "BUY";
    public static final String SIDE_SELL = "SELL";
    public static final String MESSAGE_EN_INTERNAL_ERROR_SERVER = "System has been interrupted,Please try again later...";

    public static final String CODE_BID_IN_TRADING_VIEW = "bid";
    public static final Double MARGIN_LEVEL = 100.0;
    public static final String SUCCESS = "Success";
    public static final String NO_ENOUGH = "No enough";
    public static final String CANCEL_REASON_USER = "User cancel";
    public static final String CANCEL_REASON_SYSTEM = "System cancel";
    public static final String CODE_CHP_IN_TRADING_VIEW = "chp";
    public static final String FORMAT_DATE = "MM/dd/yyyy HH:mm:ss";
    public static final String CODE_EXCHANGE_IN_TRADING_VIEW = "exchange";
    public static final String CODE_NAME_IN_TRADING_VIEW = "name";
    public static final String CODE_CHANGE_IN_TRADING_VIEW = "change";
    public static final String TOTAL_BALANCE = "TotalBalance";

    public static final String CODE_ASK_IN_TRADING_VIEW = "ask";
    public static final String CONTENT_ERROR_RESPONSE_MESSAGE = "Not enough margin";
    public static final String CONTENT_SUCCESS_RESPONSE_MESSAGE = "%s %s %s at price %s";
    public static final String MESSAGE_SUCCESS_RESPONSE_MESSAGE_BUY_AND_SELL = "Position successfully added";
    public static final String MESSAGE_SUCCESS_RESPONSE_MESSAGE_BUY_LIMIT_AND_SELL_LIMIT = "Order successfully added";
    public static final String MESSAGE_CANCEL_RESPONSE_MESSAGE_BUY_AND_SELL = "Position successfully closed";
    public static final String MESSAGE_CANCEL_RESPONSE_MESSAGE_BUY_LIMIT_AND_SELL_LIMIT = "Order closed";
    public static final String MESSAGE_SUCCESS_RESPONSE_MESSAGE_EDIT = "Updated successfully";


    public static final String CODE_SPREAD_IN_TRADING_VIEW = "spread";
    public static final String CODE_MARKET_IN_TRADING_VIEW = "PriceMarket";
    public static final String FIELD_TCMARKET_REDIS = "TCMARKET";

    public static final String TOTAL_BALANCE_REDIS = "TOTAL_BALANCE";
    public static final String ORDER_REDIS = "ORDER";
}
