import {Inter} from 'next/font/google'
import {useEffect, useState} from 'react';
import useService from "@/hooks/useService";
import io from 'socket.io-client';
<<<<<<< Updated upstream
import {ISymbol} from "@/types/goTrade";
import isEmpty from "lodash.isempty";
=======
import {Client, Message, Stomp} from '@stomp/stompjs';
import {BASE_GO_TRADE_SOCKET, BASE_TRADING_VIEW_SOCKET} from "@/services/api/goTradeApi";
import {socketGoTrade, socketTradingView} from "@/container/GoTrade/context";
import {IOrderGoTrade} from "@/types/goTrade";
import isEmpty from "lodash.isempty";
import SockJS from "sockjs-client";
import {changeStomp} from "@/services/reducers/tradeReducer";
>>>>>>> Stashed changes

const inter = Inter({subsets: ['latin']})
export default function Home() {
    const [mySocket,setSocket] = useState<any>(null);
    const [text, setText] = useState([]);
<<<<<<< Updated upstream
    const [symbol,setSymbol] = useState("KO");
    const [loading,setLoading] = useState(false);
    useEffect(() => {
        // const client = new Client({
        //     brokerURL: 'ws://165.232.157.32:8088/our-websocket',
        //     onConnect: () => {
        //         client.subscribe('/user/topic/private-messages', message =>
        //             console.log(`Received: ${message.body}`)
        //         );
        //         client.subscribe('/topic/messages', message =>
        //             console.log(`Received: ${message.body}`)
        //         );
        //
        //         client.publish({ destination: '/topic/test01', body: 'First Message' });
        //     },
        //     debug: (str) => {
        //         console.log(str);
        //     },
        // });
        // client.activate();
        const socket = io('https://trading.tcmarkets.co',
            {transports: ["websocket"]},
        );

        socket.on('connect', () => {
            console.log('Connected to server');
            setSocket(socket);
        });

        return () => {
            socket.disconnect();
        };
    }, []);
    const onGet = ()=>{
        setLoading(true);
        mySocket.on("multiple_tasks", (data:any) => {
            const symbols = JSON.parse(data);
            if(symbols.length>0){
                const s = symbols.filter((item:ISymbol)=>{
                    return item.symbol===symbol;
                });
                if(!isEmpty(s)){
                    // @ts-ignore
                    setText((prev) => [s,...prev, ])
                }
            }
        });
    };
    const onGetAll = ()=>{
        setLoading(true);
        mySocket.on("multiple_tasks", (data:any) => {
            const symbols = JSON.parse(data);
            if(!isEmpty(symbols)){
                // @ts-ignore
                setText((prev) => [symbols,...prev, ])
            }
        });
=======
    const [sock, setSock] = useState(null);

    const client = Stomp.over(new SockJS(BASE_GO_TRADE_SOCKET));

    useEffect(() => {
        client.debug = () => null;

        client.connect({"transId": "531a07e2-8c4f-4299-ba0b-ef1471878cd6"}, function (frame: any) {
                console.log("Connect Socket Success");
                client.subscribe("/user/topic/private-notifications", message => {
                    try {
                        console.log(JSON.parse(message))
                    } catch (e) {
                    }
                })
            },
            []);
    })

    const mess = {
        "id": "",
        "transId": "531a07e2-8c4f-4299-ba0b-ef1471878cd6",
        "symbol": "FX:XAUUSD",
        "volume": 0.01,
        "side": "BUY",
        "openPrice": 1034.99,
        "currentPrice": 1034.99,
        "stopLoss": 0.00,
        "takeProfit": 0.00,
        "swap": 0,
        "commission": 0,
        "profit": 0.0,
        "activationPrice": 0.0,
        "reason": "",
        "contractSize": 100,
        "leverage": 0.01,
        "openTime": 98772727,
        "closeTime": 0,
        "sideBefore": ""
    }
    const sendMess = (payload: any) => {
        // setTimeout(() => {
        try {
            // client.send({destination: '/ws/private-message', body: 'First Message'});
            client.send("/ws/private-message", {}, JSON.stringify(mess));
        } catch (e) {

        }
        // })
>>>>>>> Stashed changes
    }
    return (
        <div>
            <div className={"border-primary p-3"}>
                <div className={"flex space-x-1.5"} >
                    <input type="text" className={"focus:outline-none px-1"} value={symbol} onChange={(e)=>{
                        setSymbol(e.target.value);
                    }} />
                    {mySocket && <button disabled={loading}  onClick={onGet} className={"border p-1 rounded-md hover:bg-primary"}>Nhận Theo Symbol</button>}
                    {mySocket && <button disabled={loading} onClick={onGetAll} className={"border p-1 rounded-md hover:bg-primary"}>Nhận Tất Cả</button>}
                </div>
<<<<<<< Updated upstream
                <div>
                    {loading ? <div className={"text-accent"}>Đang nhận</div> :null}
                </div>
                {text.map((item, index) => {
                    return <div key={index} className={"mb-3"}>
                        {Date.now()} {JSON.stringify(item)}
                    </div>
                })}
            </div>
=======
            })}
            <button onClick={sendMess} className={`bg-red`}>Send</button>

>>>>>>> Stashed changes
        </div>
    )
}
