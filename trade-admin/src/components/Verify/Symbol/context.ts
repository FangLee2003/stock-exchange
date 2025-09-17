import io from "socket.io-client";
import {Stomp} from "@stomp/stompjs";
import SockJS from "sockjs-client";
import {createContext} from "react";
import {BASE_GO_TRADE_SOCKET, BASE_TRADING_VIEW_SOCKET} from "@/config/constants";

export const socketTradingView: any = io(BASE_TRADING_VIEW_SOCKET,
    {transports: ["websocket"]},
);

export const socketGoTrade = Stomp.over(new SockJS(BASE_GO_TRADE_SOCKET, {debug: false}));
export const GoTradeContext = createContext({
    socketTradingView, socketGoTrade
});
