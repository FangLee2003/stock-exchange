import {ReactFCWithChildren} from "@/types";
import useService from "@/hooks/useService";
import React, {useContext, useMemo, useState} from "react";
import GroupMatchNumberField from "@/components/GoTrade/GroupMatchNumberField";
import {useRouter} from "next/router";
import Button from "@/UI/Button";
import useGetStore from "@/hooks/useGetStore";
import {changeOrder, selectLeverageCode, selectOrder} from "@/services/reducers/tradeReducer";
import {IOrderGoTrade} from "@/types/goTrade";
import {convertTimestampToFormattedDate, convertTimeStringToTimeStamp} from "@/utils/help";
import useFormService from "@/hooks/useFormService";
import {GoTradeContext} from "@/container/GoTrade/context";
import omit from "lodash.omit";

const CreateOrder: ReactFCWithChildren<{}> = ({children}) => {
    const {translate,dispatch} = useService();
    const [showSl, setShowSl] = useState(false);
    const [showTp, setShowTP] = useState(false);
    const router = useRouter();
    const order = useGetStore(selectOrder);
    const {values, handleSubmit,trigger,setValue,formState:{isSubmitting,errors}} = useFormService();
    // const levelPercentPerCommand:any = useMemo(() => parseFloat(values["levelPercentPerCommand"]) || 0, [values["levelPercentPerCommand"]])
    const isDetailOrder = useMemo(() => router.route === "/go-trade/order/detail", [router]);
    const {onSubmitPosition} = useContext(GoTradeContext);
    const leverage = useGetStore(selectLeverageCode);
    const leverageConverted = useMemo(() => {
        let result = 0;
        if (leverage) {
            var parts = leverage.split(':');
            var numerator = parseFloat(parts[0]);
            var denominator = parseFloat(parts[1]);
            result = numerator / denominator;
        };
        return result;
    }, [leverage]);
    const onClosePosition = () => {
        const i = {
            ...omit(order, ['createdDate', 'updatedDate', 'transAcctId']),
            sideBefore: order.side,
            side: "CANCEL",
            leverage: leverageConverted,
            margin: 0.0,
            transId: order?.transAcctId || order?.transId,
            reason: "User",
            closeTime: Date.now()
        };
        onSubmitPosition(i);

        router.back();
    };
    const onSavePosition = (payload: any) => {
        const i = {
            ...omit(order, ['createdDate', 'updatedDate', 'transAcctId']),
            ...(payload["stopLoss"] > 0 ? {'stopLoss': payload["stopLoss"]} : {}),
            ...(payload["takeProfit"] > 0 ? {'takeProfit': payload["takeProfit"]} : {}),
            'openTime': convertTimeStringToTimeStamp(order?.openTime),
            sideBefore: "Edit",
            transId: order?.transAcctId || order?.transId,
        };
        if(payload["stopLoss"]>0){
            setValue("saveStopLoss",i["stopLoss"]);
        }
        if(payload["takeProfit"]>0){
            setValue("saveTakeProfit",i["takeProfit"]);
        }
        dispatch(changeOrder(i));
        // onSubmitPosition(i);
        setShowSl(false);
        setShowTP(false);
    };

    const detail = [
        {
            id: "id",
            text: "id"
        },
        {
            id: "currentPrice",
            text: "closePrice"
        },
        {
            id: "openTime",
            text: "openTime"
        },
        {
            id: "closeTime",
            text: "closeTime"
        },
        {
            id: "stopLoss",
            text: "stopLoss"
        },
        {
            id: "takeProfit",
            text: "takeProfit"
        },
        {
            id: "profit",
            text: "profit"
        },
        {
            id: "reason",
            text: "reason"
        }
    ];

    const handleShowSl = () => {
        setShowSl((prev: any) => !prev);
        if(showSl){
            setValue("stopLoss",0);
        }else{
            setValue("stopLoss",values["defaultPrice"]);
        }
        trigger();
    };

    const handleShowTp = () => {
        setShowTP((prev: any) => !prev);
        if(showTp){
            setValue("takeProfit",0);
        }else{
            setValue("takeProfit",values["defaultPrice"]);
        }
        trigger();
    }
    return (
        <div className={`flex flex-col items-center px-2 relative h-full`}>
            <div className={`w-full`}>
                {children}
            </div>
            {order?.side === IOrderGoTrade.CANCEL && router.route.includes('go-trade/order') ? (
                <div className={"w-full mt-3 space-y-3"}>
                    {detail.map((item: any) => {
                        return (
                            <div key={item.id} className={"flex justify-between w-full"}>
                                <div className={"text-gray-400 text-xs uppercase"}>{translate.account(item.text)}</div>
                                <div
                                    className={"text-xs uppercase"}>{item.id.includes("time") ? convertTimestampToFormattedDate(order?.[item.id]) : order?.[item.id]}</div>
                            </div>
                        )
                    })}
                </div>
            ) : (
                <React.Fragment>
                    {/*<div className={"flex items-center border h-6 w-full rounded-full mt-2"}>*/}
                    {/*    {levelPercentPerCommand > 0 && (*/}
                    {/*        <div*/}
                    {/*            className={`border h-6 rounded-l-full ${levelPercentPerCommand > 50 ? "rounded-r-full" : ""} bg-primary`}*/}
                    {/*            style={{width: `${levelPercentPerCommand =="Infinity"?100:levelPercentPerCommand}%`}}>*/}

                    {/*        </div>*/}
                    {/*    )}*/}
                    {/*    <div className={"absolute left-4"}>*/}
                    {/*        {levelPercentPerCommand} %*/}
                    {/*    </div>*/}
                    {/*</div>*/}
                    {/*{levelPercentPerCommand > 100 && (*/}
                    {/*    <div className={"text-accent mt-1 sm:text-sm text-[10px] uppercase"}>*/}
                    {/*        {translate.validate("overBalance")}*/}
                    {/*    </div>*/}
                    {/*)}*/}

                    <div className={"grid grid-cols-2 w-full gap-1 mt-3"}>
                        <div className={"flex items-center w-full gap-2"}>
                            <div className={"flex gap-1 items-center"}>
                                <i onClick={handleShowSl}
                                   className={`bi cursor-pointer hover:bg-primary ${showSl ? 'bi-dash' : 'bi-plus'}`}></i>
                                <div className={"text-xs w-16"}>
                                    {translate.account("stopLoss")}
                                </div>
                            </div>
                            <hr className={"border border-white w-2/3"}/>
                        </div>
                        <div className={"flex items-center flex-row-reverse w-full gap-2"}>
                            <div className={"flex gap-1 items-center"}>
                                <div className={"text-xs w-16"}>
                                    {translate.account("takeProfit")}
                                </div>
                                <i onClick={handleShowTp}
                                   className={`bi cursor-pointer hover:bg-primary ${showTp ? 'bi-dash' : 'bi-plus'}`}></i>
                            </div>
                            <hr className={"border border-white w-2/3"}/>
                        </div>
                    </div>

                    <div className={"grid grid-cols-2 w-full gap-10 md:gap-20 h-[150px]"}>
                        <div>
                            {showSl ? (
                                <div>
                                    <GroupMatchNumberField className={"!mt-1"} minCheck={-1} maxCheck={-1}
                                                           label={"price"} name={"stopLoss"} type={"number"}
                                                           amount={0.01}/>
                                </div>
                            ):<div>{values["saveStopLoss"]}</div>}
                        </div>
                        <div>
                            {showTp ? (
                                <div>
                                    <GroupMatchNumberField className={"!mt-1"} minCheck={-1} maxCheck={-1}
                                                           label={"price"} name={"takeProfit"} type={"number"}
                                                           amount={0.01}/>
                                </div>
                            ):<div className={"text-right"}>
                                {values["saveTakeProfit"]}
                            </div>}
                        </div>
                    </div>
                </React.Fragment>
            )}

            {
                (order?.side !== IOrderGoTrade.CANCEL && router.route.includes('go-trade/order')) && (
                    <React.Fragment>
                        {(isDetailOrder && !showSl && !showTp && order?.side !== IOrderGoTrade.CANCEL) ? (
                            <div className={"left-0 px-2 w-screen fixed bottom-2 z-[10]"}>
                                <Button isLoading={isSubmitting}
                                        disabled={false} type={"button"}
                                        onClick={handleSubmit(onClosePosition)}
                                        className={" bg-secondary w-full h-[46px] rounded-md hover:opacity-80 disabled:bg-red-400 disabled:opacity-60"}
                                >
                                    {translate.trade("close")}
                                </Button>
                            </div>
                        ) : (
                            <div className={"left-0 px-2 w-screen fixed bottom-2 z-[10]"}>
                                {(showSl || showTp) && (
                                    <Button isLoading={isSubmitting}
                                            onClick={handleSubmit(onSavePosition)}
                                            disabled={false} type={"button"}
                                            className={"bg-secondary w-full h-[46px] rounded-md hover:opacity-80 disabled:bg-red-400 disabled:opacity-60"}
                                    >
                                        {translate.form("save")}
                                    </Button>
                                )}
                            </div>
                        )}
                    </React.Fragment>
                )
            }
            {router.route ==='/go-trade' && (
                <div className={"px-2 w-full"}>
                    {(showSl || showTp) && (
                        <Button isLoading={isSubmitting}
                                onClick={handleSubmit(onSavePosition)}
                                disabled={false} type={"button"}
                                className={"bg-secondary w-full h-[46px] rounded-md hover:opacity-80 disabled:bg-red-400 disabled:opacity-60"}
                        >
                            {translate.form("save")}
                        </Button>
                    )}
                </div>
            )}
        </div>
    )
}

export default CreateOrder;
