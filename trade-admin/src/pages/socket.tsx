import {Inter} from 'next/font/google'
import {useEffect, useState} from 'react';
import useService from "@/hooks/useService";
import io from 'socket.io-client';
import {Client, Message, Stomp} from '@stomp/stompjs';
import {BASE_GO_TRADE_SOCKET, BASE_TRADING_VIEW_SOCKET} from "@/config/constants";
import SockJS from "sockjs-client";
import {changeStomp} from "@/services/reducers/tradeReducer";

const inter = Inter({subsets: ['latin']})
export default function Home() {
    const [value, setValue] = useState("");
    const {t} = useService();
    const [text, setText] = useState([]);
    const [sock, setSock] = useState(null);

    const client = Stomp.over(new SockJS(BASE_GO_TRADE_SOCKET));

    useEffect(() => {
        client.debug = () => null;

        client.connect({"transId": "531a07e2-8c4f-4299-ba0b-ef1471878cd6"}, function (frame: any) {
                client.subscribe("/user/topic/private-messages", message => {
                    try {
                        var content = JSON.parse(message.body).content;
                        console.log(content)

                        var newData = JSON.parse(content.replace("Order", "").replace(/&quot;/g, '"')
                            .replace(/&#39;/g, '"') // Thay thế dấu nháy đơn mã hóa thành dấu nháy đơn thông thường
                            .replace(/(\w+)=/g, '"$1":') // Thêm dấu hai chấm sau mỗi tên thuộc tính
                            .replace(/(\w+),\s?}/g, '"$1"}') // Thêm dấu ngoặc kép sau mỗi giá trị thuộc tính cuối cùng
                        )
                        console.log(newData)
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
    }
    return (
        <div>
            {text.map((item, index) => {
                return <div key={index}>
                    {item}
                </div>
            })}
            <button onClick={sendMess} className={`bg-red`}>Send</button>

        </div>
    )
}
