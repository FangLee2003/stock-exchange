import React, {useState} from 'react';
import {Stomp} from "@stomp/stompjs";
import SockJS from "sockjs-client";
import {BASE_GO_TRADE_SOCKET} from "@/services/api/goTradeApi";
import {convertTimestampToFormattedDate} from "@/utils/help";


export default function Home() {
    const [mySocket, setSocket] = useState<any>(null);
    const [text, setText] = useState([]);
    const [symbol, setSymbol] = useState("a6a7f714-6524-4c70-b724-9a6d4cc00cd3");
    const [topic, setTopic] = useState('/user/topic/private-messages');
    const [loading, setLoading] = useState(false);

    const onGet = () => {
        setLoading(true);
        const socketGoTrade = Stomp.over(new SockJS(BASE_GO_TRADE_SOCKET, null, {
            transports: ["websocket"]
        }));
        socketGoTrade.connect({transId: symbol}, function (frame: any) {
            // setSocket(socketGoTrade);
            socketGoTrade.subscribe(topic, message => {
                try {
                    var content = JSON.parse(message.body).content;
                } catch (e) {
                    content = "";
                }
                if (content.includes("Order")) {
                    // @ts-ignore
                    setText((prev) => [content, ...prev,])
                }
                ;
            });
        });
    };

    const onGetAll = () => {
        setLoading(true);
        const socketGoTrade = Stomp.over(new SockJS(BASE_GO_TRADE_SOCKET, null, {
            transports: ["websocket"]
        }));
        socketGoTrade.connect({transId: symbol}, function (frame: any) {
            // setSocket(socketGoTrade);
            socketGoTrade.subscribe(topic, message => {
                try {
                    var content = JSON.parse(message.body).content;
                } catch (e) {
                    content = "";
                }
                // @ts-ignore
                setText((prev) => [content, ...prev,])
            });
        });
    };
    return (
        <div>
            <div className={"border-primary p-3"}>
                <div className={"flex space-x-1.5"}>
                    <input type="text" className={"focus:outline-none px-1"} value={symbol} onChange={(e) => {
                        setSymbol(e.target.value);
                    }}/>
                    <button disabled={loading} onClick={onGet}
                            className={"border p-1 rounded-md hover:bg-primary"}>Thử
                    </button>
                    <button disabled={loading} onClick={onGetAll}
                            className={"border p-1 rounded-md hover:bg-primary"}>Show tất cả thông báo
                    </button>
                </div>
                <div>
                    {loading ? <div className={"text-accent"}>Đang nhận</div> : null}
                </div>
                {text.map((item, index) => {
                    return <div key={index} className={"mb-3"}>
                        {convertTimestampToFormattedDate(Date.now())} {JSON.stringify(item)}
                    </div>
                })}
            </div>
        </div>
    )
}
