import React, {useEffect, useMemo, useState} from 'react';
import {ReactFCWithChildren} from "@/types";
import styles from '@/container/GoTrade/Layout/Layout.module.scss'
import Logo from "@/components/Logo";
import IsMobile from "@/components/Common/Responsive/IsMobile";
import IsDesktop from "@/components/Common/Responsive/IsDesktop";
import {createChart, LineStyle,} from "lightweight-charts";
import SelectAccount from "@/components/GoTrade/SelectAccount";
import BoxForm from "@/components/BoxForm";
import PopupProvider from "@/UI/Popup/PopupProvider";
import MenuGoTrade from "@/container/GoTrade/Header/MenuGoTrade";
import DetailAccountSection from "@/components/GoTrade/Sections/DetailAccountSection";
import useService from "@/hooks/useService";
import useGetStore from "@/hooks/useGetStore";
import {
    changeAccountTransaction,
    changeStomp, changeSymbol,
    selectAccount,
    selectInformationAccount,
    selectStomp,
    selectSymbol
} from "@/services/reducers/tradeReducer";
import isEmpty from "lodash.isempty";
import {congVaoPhanThapPhan, convertStringToFixed, generateRandomString} from "@/utils/help";
import {toast} from "react-toastify";
import {GoTradeContext, socketGoTrade, socketTradingView} from "@/container/GoTrade/context";
import OrderTab from "@/components/GoTrade/Tabs/OrderTab";
import OrderSection from "@/components/GoTrade/Sections/OrderSection";
import ChartSection from "@/components/GoTrade/Sections/ChartSection";
import useScreen from "@/hooks/useScreen";
import {useRouter} from "next/router";
import {useInView} from "react-intersection-observer";
import {ITransactionAccount} from "@/types/account";
import {selectAccountTransactions} from "@/services/reducers/userReducer";
import cookies from "js-cookie";
import LoadingScreen from "@/container/LoadingScreen";
import {IOrderGoTrade, ISymbol} from "@/types/goTrade";
import get from "lodash.get";
import set from "lodash.set";

const InitLayout: ReactFCWithChildren<any> = ({children}) => {
    const {isTable} = useScreen();
    const router = useRouter();
    const {translate} = useService();
    const {
        currency,
        profit
    }: ITransactionAccount = useGetStore(selectInformationAccount, null, {
        profit: 0,
        currency: "USD",
    });

    const colorProfit  = useMemo(()=>parseFloat(`${profit}`) >0 ?"text-secondary":(parseFloat(`${profit}`) <0 ?"text-accent":"text-white"),[profit])

    useEffect(() => {
        if (!isTable && router.route !== "/go-trade") {
            router.push("/go-trade")
        }
    }, [isTable]);


    return (
        <div className={styles["l-html"]}>
            <header className={styles["l-header"]}>
                <div className={styles["l-header--left"]}>
                    <div className={styles["l-header__img--logo"]}>
                        {isTable ? (
                            <div>
                                <label className={"text-white text-xs"}>
                                    {translate.user("account.profit")}
                                </label>
                                <p className={`${styles["price"]} !text-base ${colorProfit}`}>
                                    {convertStringToFixed(profit) || 0}
                                    <div>
                                        {currency}
                                    </div>
                                </p>
                            </div>
                        ) : (
                            <Logo className={"h-8"}/>
                        )}
                    </div>
                    <div className={`${styles["l-header__button--select-account"]} w-1/2`}>
                        <BoxForm>
                            <SelectAccount/>
                        </BoxForm>
                    </div>
                    <IsMobile>
                        <PopupProvider>
                            <MenuGoTrade/>
                        </PopupProvider>
                    </IsMobile>
                </div>
                <div className={styles["l-header--right"]}>
                    <IsDesktop>
                        <DetailAccountSection/>
                    </IsDesktop>
                </div>
            </header>
            <main className={`${styles["l-main"]} max_md:z-0`}>
                {children}
                <IsDesktop>
                    <ChartSection/>
                </IsDesktop>
            </main>
            <IsDesktop>
                <footer className={styles["l-footer"]}>
                    <OrderTab>
                        <div className={"overflow-auto mt-1 h-[250px]"}>
                           <BoxForm>
                               <OrderSection/>
                           </BoxForm>
                        </div>
                    </OrderTab>
                </footer>
            </IsDesktop>
        </div>
    );
};

const GoTradeLayout: ReactFCWithChildren<{}> = ({children}) => {
    const {dispatch} = useService();
    const router = useRouter();
    const [ref, inView] = useInView({
        skip: !router.isReady,
    });
    const infoSymbol:ISymbol = useGetStore(selectSymbol);
    const transId = useGetStore(selectAccount);
    const [chart, setChartContainer] = useState<any>(null);
    const [subcribe, setSubcribe] = useState<any>(null);
    const [line, setLine] = useState<any>(null);
    const [line2, setLine2] = useState<any>(null);
    const [dataChart,setDataChart] = useState([]);
    const [loading, setLoading] = useState(false);
    const stomp = useGetStore(selectStomp);
    const accounts = useGetStore(selectAccountTransactions);
    const listAccountTransactions = useMemo(() => {
        return !accounts ? [] : accounts.map((item: any) => ({...item, label: `${item.transactionAccount} - ${item.groupName}`, value: item.id}))
    }, [accounts]);
    const setChart = (value: any) => setChartContainer(value);

    const builder = async () => {
        try {
            const element = document.getElementById("container_chart");
            if (document.getElementsByClassName("tv-lightweight-charts").length === 0 && element) {
                // @ts-ignore
                const chart = createChart(element, {priceLineVisible: false,
                    layout: {
                        background: {
                            color: '#191F2C'
                        },
                        textColor: '#ffffff'
                    },
                    grid: {
                        vertLines: {color: '#323948'},
                        horzLines: {color: '#323948'},
                    },
                    autoSize: true,
                });

                const bar = chart.addCandlestickSeries({
                    lastValueVisible: false,
                    priceLineVisible:false,
                    priceFormat:{
                        formatter:(priceValue:any)=>{
                            return parseFloat(congVaoPhanThapPhan(priceValue,0))
                        },
                        type:"custom",
                    }
                });
                // @ts-ignore
                // chart.timeScale().fitContent();
                bar.setData([]);
                setChart(bar);
            }
        } catch (error) {
            console.error('Error fetching data:', error);
        }
    };

    const getHistory = (infoSymbol?:ISymbol) => {
        if (!isEmpty(infoSymbol)) {
            setLoading(true);
            const {symbol, exchange, timeframe,spread} = infoSymbol;
            const message = `${exchange}:${symbol}-${generateRandomString(5)}`;
            socketTradingView.emit("history", {
                symbol,
                exchange,
                timeframe,
                bars: 10000,
                message
            });

            socketTradingView.on(message, (arg: any) => {
                let time = 0;
                if (arg.length > 0) {
                    const data = arg.map((item: any,index:number) => {
                        if(index ===arg.length-1){
                            return {
                                time: item.v[0],
                                open: item.v[1],
                                high: parseFloat(congVaoPhanThapPhan(infoSymbol.bid,0)),
                                low: item.v[2],
                                close: parseFloat(congVaoPhanThapPhan(infoSymbol.bid,0)),
                            }
                        }
                        return {
                            time: item.v[0],
                            open: item.v[1],
                            high: item.v[3],
                            low: item.v[2],
                            close: item.v[4],
                        }
                    });

                    let formattedData:any = Array.from(new Set(data.map((obj: any) => obj.time))).map(time => {
                        return data.find((obj: any) => obj.time === time);
                    });
                    if (formattedData.length > 1) {
                        chart.setData(formattedData);
                        setDataChart(formattedData);
                        time += 1;
                        const priceLine = chart.createPriceLine({
                            price: parseFloat(congVaoPhanThapPhan(infoSymbol.bid,spread)),
                            color: 'red',
                            lineWidth: 1,
                            lineStyle: LineStyle.Solid,
                        });
                        const priceLine2 = chart.createPriceLine({
                            price: parseFloat(congVaoPhanThapPhan(infoSymbol.bid,0)),
                            color: 'green',
                            lineWidth: 1,
                            lineStyle: LineStyle.Solid,
                        });
                        setLine((line:any) => {
                            if (line) {
                                chart.removePriceLine(line);
                            }
                            return line;
                        });
                        setLine2((line:any) => {
                            if (line) {
                                chart.removePriceLine(line);
                            }
                            return line;
                        });
                        setLine(priceLine);
                        setLine2(priceLine2);
                        setLoading(false);
                    };
                    socketTradingView.off(message);
                }
            });
        }
    }

    const onSubmitPosition = (i: any) => {
        console.log(i?.side, {
            ...i,
            contractSize: infoSymbol?.contractSize,
            "sideBefore":((i?.side.includes(IOrderGoTrade.BUY) ||i?.side.includes(IOrderGoTrade.SELL)) && !isEmpty(i?.id)) ?"EDIT":i.sideBefore
        });
        setTimeout(() => {
            try {
                socketGoTrade.send("/ws/private-message", {}, JSON.stringify({
                    ...i,
                    contractSize: infoSymbol?.contractSize,
                    "sideBefore":((i?.side.includes(IOrderGoTrade.BUY) ||i?.side.includes(IOrderGoTrade.SELL)) && !isEmpty(i?.id)) ?"EDIT":i.sideBefore
                }));
            } catch (e) {

            }
        }, 1000)
    };
    useEffect(() => {
        if (infoSymbol?.id && chart) {
            try{
                socketGoTrade.unsubscribe("history");
            }catch (e){
            }
            getHistory(infoSymbol);
        };
    }, [infoSymbol?.id, infoSymbol?.timeframe, chart,transId])

    useEffect(() => {
        socketGoTrade.debug = ()=>null;
        if (transId && !stomp) {
            console.log("Start Connect");
            socketGoTrade.connect({transId}, function (frame: any) {
                console.log("Connect Socket Success");
                dispatch(changeStomp({
                    stomp: socketGoTrade,
                    trading: socketTradingView
                }));
                socketGoTrade.subscribe('/user/topic/private-notifications', message => {
                    try {
                        var content = JSON.parse(message.body).content;
                    }catch (e) {
                        content = "";
                    }
                    if (content.includes("ResponseMessageNotification")) {
                        let res = JSON.parse(content.replace("ResponseMessageNotification", "").replace(/&#39;/g, '"').replace(/'/g, '"').replace(/(\w+)=/g, '"$1":')
                            .replace(/(\w+),\s?}/g, '"$1"}'));
                        toast.info(<div className={"flex flex-col"}>
                            <div className={res?.type.toLowerCase() ==="success"?"text-secondary":"text-accent"}>{res?.message}</div>
                            <div className={"text-white"}>{res?.content}</div>
                        </div>, {
                            position: "top-right",
                            type:res?.type.toLowerCase(),
                            className:"!trade-secondary bg-trade-outline private-notify md:top-28"
                        })
                    };
                    if (content.includes("TotalBalance")) {
                        const data = JSON.parse(content.replace("TotalBalance", "").replace("Infinity", 0).replace(/&#39;/g, '"').replace(/(\w+)=/g, '"$1":')
                            .replace(/(\w+),\s?}/g, '"$1"}'));
                        // console.log("Update Thông Tin Tran:",data);
                        dispatch(changeAccountTransaction(data));
                    }
                });
            });
        }
    }, [transId,stomp]);
    useEffect(()=>{
        if(infoSymbol?.id && chart && subcribe ===null){
            try{
                socketGoTrade.subscribe('/topic/messages', function (message: any) {
                    var content = JSON.parse(message.body).content;
                    try {
                        var newData = JSON.parse(content.replace("PriceMarket", "").replace(/&quot;/g, '"').replace(/(\w+)=/g, '"$1":')
                            .replace(/(\w+),\s?}/g, '"$1"}'));
                    } catch (e) {
                        newData = [];
                    }
                    const existingIndex = newData.findIndex((item: any) => item.symbol === infoSymbol.symbol);
                    if (existingIndex !== -1 && newData[existingIndex]?.bid) {
                        setLine((line:any) => {
                            if (line) {
                                chart.removePriceLine(line);
                            }
                            return line;
                        });
                        setLine2((line:any) => {
                            if (line) {
                                chart.removePriceLine(line);
                            }
                            return line;
                        });
                        dispatch(changeSymbol({bid:parseFloat(congVaoPhanThapPhan(newData[existingIndex]?.bid,0))}));
                        setDataChart((prevState)=>{
                            // @ts-ignore
                            if(prevState[prevState.length-1]?.time){
                                // @ts-ignore
                                chart.update({...prevState[prevState.length-1],
                                    close: parseFloat(congVaoPhanThapPhan(newData[existingIndex]?.bid,0)),
                                });
                            };
                            return prevState;
                        });
                        const priceLine = chart.createPriceLine({
                            price: parseFloat(congVaoPhanThapPhan(newData[existingIndex]?.bid,0)),
                            color: 'red',
                            lineWidth: 1,
                            lineStyle: LineStyle.Solid,
                        });
                        const priceLine2 = chart.createPriceLine({
                            price: parseFloat(congVaoPhanThapPhan(newData[existingIndex]?.bid,infoSymbol?.spread)),
                            color: 'green',
                            lineWidth: 1,
                            lineStyle: LineStyle.Solid,
                        });
                        // @ts-ignore
                        setLine(priceLine);
                        setLine2(priceLine2);
                    }
                },{ id: "history"});
            }catch (e) {
                console.log("Lỗi socket")
            }
        }
    },[infoSymbol?.id,chart,subcribe])
    useEffect(()=>{
        let id = router.query?.id ? router.query?.id : (cookies.get("transId") ? cookies.get("transId") : listAccountTransactions[0]?.id);
        const pickIndexAccount = listAccountTransactions.findIndex((item:any)=>item?.id === id);
        id = pickIndexAccount>-1 ? id :listAccountTransactions[0]?.id;
        if(!transId){
            dispatch(changeAccountTransaction(listAccountTransactions[pickIndexAccount>-1 ? pickIndexAccount :0]));
        };
    },[listAccountTransactions]);
    useEffect(()=>{
        if(router.query?.id){
            cookies.set("transId",`${router.query?.id}`);
        }
    },[router.query]);
    useEffect(() => {
        if (!infoSymbol?.id && ( router.route.includes("/order") ||  router.route.includes("/position") ||  router.route.includes("/history"))) {
            router.push("/go-trade")
        }
    }, []);
    return (
        <GoTradeContext.Provider
            value={{socketTradingView, socketGoTrade, onSubmitPosition, setChart, loading, builder}}>
            {(stomp && transId) && (
                <InitLayout>
                    {children}
                </InitLayout>
            )}
            {(!stomp || !transId) && (
                <LoadingScreen/>
            )}
        </GoTradeContext.Provider>
    );
};
export default GoTradeLayout;
