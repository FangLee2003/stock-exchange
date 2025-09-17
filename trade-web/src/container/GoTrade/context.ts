import io from "socket.io-client";
import {BASE_GO_TRADE_SOCKET, BASE_TRADING_VIEW_SOCKET} from "@/services/api/goTradeApi";
import {Stomp} from "@stomp/stompjs";
import SockJS from "sockjs-client";
import {createContext} from "react";

export const socketTradingView: any = io(BASE_TRADING_VIEW_SOCKET,
    {transports: ["websocket"]},
);

export const socketGoTrade = Stomp.over(new SockJS(BASE_GO_TRADE_SOCKET,null,{
    transports: ["websocket"]
}));
export const GoTradeContext = createContext({
    socketTradingView, socketGoTrade, setChart: (value: any) => {
    }, loading: false
    ,onSubmitPosition:(i:any)=>{}
    ,builder:()=>{},
});
