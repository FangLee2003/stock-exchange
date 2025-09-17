import React, {useContext, useEffect, useMemo} from 'react';
import Button from "@/UI/Button";
import {IOrderGoTrade, ISymbol} from "@/types/goTrade";
import {GoTradeContext} from "@/container/GoTrade/context";
import useGetStore from "@/hooks/useGetStore";
import {
    selectAccount,
    selectInformationAccount,
    selectLeverageCode,
    selectSymbol
} from "@/services/reducers/tradeReducer";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import GroupOrderNumberField from "@/components/GoTrade/GroupOrderNumberField";
import {ReactFCWithChildren} from "@/types";
import {ITransactionAccount} from "@/types/account";
import {congVaoPhanThapPhan, convertStringToFixed} from "@/utils/help";
import isEmpty from "lodash.isempty";

const BuySellComponent:ReactFCWithChildren<{type?:"Limit"}> = ({type=""}) => {
    const {translate} = useService();
    const {onSubmitPosition} = useContext(GoTradeContext);
    const transId = useGetStore(selectAccount);
    const {symbol, exchange, bid, spread, contractSize} = useGetStore(selectSymbol);
    const ask:any = useMemo(()=>congVaoPhanThapPhan(bid,spread),[bid,spread]);
    const showBid:any = useMemo(()=>congVaoPhanThapPhan(bid,0),[bid]);
    const {freeFunds}:ITransactionAccount= useGetStore(selectInformationAccount);
    const {setValue,trigger, values, handleSubmit,setError, formState: {isSubmitting, errors}} = useFormService();
    const value = useMemo(() => values["value"] ? values["value"] : 0, [values["value"]]);
    const activationPrice = useMemo(() => values["activationPrice"] ? values["activationPrice"] : 0, [values["activationPrice"]]);
    const leverage = useGetStore(selectLeverageCode);
    // console.log(errors)
    const leverageConverted = useMemo(() => {
        var parts = leverage.split(':');
        var numerator = parseFloat(parts[0]);
        var denominator = parseFloat(parts[1]);
        var result = numerator / denominator;
        return result;
    }, [leverage]);
    const volume = useMemo(()=>parseFloat(values["value"]) || 0,[values["value"]])
    const requiredMargin = useMemo(()=>convertStringToFixed(`${1*volume*leverageConverted*contractSize}`),[bid,volume,leverageConverted,contractSize])
    const levelPercentPerCommand = useMemo(()=>convertStringToFixed(`${requiredMargin/freeFunds*100}`),[requiredMargin,freeFunds]);
    const onSubmitBuy = () => {
        const i = {
            'id': '',
            'transId': transId,
            'symbol': `${exchange}:${symbol}`,
            'volume': value,
            'side': IOrderGoTrade.BUY+(type ?(`_${type.toUpperCase()}`):""),
            'openPrice': parseFloat(ask),
            'currentPrice': (parseFloat(bid)).toFixed(2),
            'stopLoss': values["stopLoss"] || 0,
            'takeProfit': values["takeProfit"] || 0,
            'swap': 0,
            'commission': 0,
            'profit': 0,
            'activationPrice': activationPrice,
            'reason': '',
            'contractSize': contractSize,
            'leverage': leverageConverted,
            'openTime': Date.now(),
            'closeTime': 0,
            "sideBefore": "",
        };
        onSubmitPosition(i);
    };

    const onSubmitSell = () => {
        console.log(values["saveStopLoss"])
        const i = {
            'id': '',
            'transId': transId,
            'symbol': `${exchange}:${symbol}`,
            'volume': value,
            'side': IOrderGoTrade.SELL+(type ?(`_${type.toUpperCase()}`):""),
            'openPrice': parseFloat(bid),
            'currentPrice': (parseFloat(ask)).toFixed(2),
            'stopLoss':values["saveStopLoss"]? values["saveStopLoss"]:values["stopLoss"] || 0,
            'takeProfit':values["saveTakeProfit"]? values["saveTakeProfit"]:( values["takeProfit"] || 0),
            'swap': 0,
            'commission': 0,
            'profit': 0,
            'activationPrice': activationPrice,
            'reason': '',
            'contractSize': contractSize,
            'leverage': leverageConverted,
            'openTime': Date.now(),
            'closeTime': 0,
            "sideBefore": ""
        };
        setValue("saveStopLoss",0);
        setValue("saveTakeProfit",0);
        onSubmitPosition(i);
    }

    // const isDisabled = useMemo(()=>levelPercentPerCommand >100 || !isEmpty(errors) || parseFloat(value)===0,[levelPercentPerCommand,errors,value]);
    const isDisabled = useMemo(()=>!isEmpty(errors) || parseFloat(value)===0,[levelPercentPerCommand,errors,value]);
    useEffect(()=>{
       setValue('levelPercentPerCommand',levelPercentPerCommand);
    },[levelPercentPerCommand]);

    useEffect(()=>{
        trigger();
    },[showBid,ask])
    return (
        <div className={"w-full flex justify-between p-1"}>
            <Button onClick={handleSubmit(onSubmitSell)} isLoading={false}
                    disabled={isDisabled} type={"submit"}
                    className={"bg-red-400 w-[100px] rounded-md hover:opacity-80 disabled:bg-red-400 disabled:opacity-60"}>
                <div className={"flex flex-col items-start px-2"}>
                    <div className={"text-base text-gray-300"}>
                        {translate.form("sell"+type)}
                    </div>
                    <div className={"text-xs"}>
                        {showBid}
                    </div>
                </div>
            </Button>
            <GroupOrderNumberField name={"value"} description={translate.form("volume")} amount={0.01}
                                   minCheck={-1} maxCheck={-1}/>
            <Button onClick={handleSubmit(onSubmitBuy)} isLoading={false}
                    disabled={isDisabled} type={"submit"}
                    className={"bg-secondary w-[100px] rounded-md hover:opacity-80 disabled:bg-secondary disabled:opacity-60"}>
                <div className={"flex flex-col items-end px-2"}>
                    <div className={"text-base text-gray-300"}>
                        {translate.form("buy"+type)}
                    </div>
                    <div className={"text-xs"}>
                        {ask}
                    </div>
                </div>
            </Button>
        </div>
    );
};

export default BuySellComponent;
