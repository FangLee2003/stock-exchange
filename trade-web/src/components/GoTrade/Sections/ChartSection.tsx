import React, {useContext, useEffect} from 'react';
import styles from "@/container/GoTrade/Layout/Layout.module.scss";
import SelectIsFavourite from "@/components/GoTrade/SelectIsFavourite";
import BoxForm from "@/components/BoxForm";
import SelectBar from "@/components/GoTrade/SelectBar";
import useGetStore from "@/hooks/useGetStore";
import {selectSymbol} from "@/services/reducers/tradeReducer";
import LoadingGoTradeScreen from "@/components/GoTrade/Sections/LoadingGoTradeScreen";
import {GoTradeContext} from "@/container/GoTrade/context";
import {useRouter} from "next/router";

const ChartSection = () => {
    const router = useRouter();
    const infoSymbol = useGetStore(selectSymbol);
    const {loading, builder} = useContext(GoTradeContext);
    useEffect(() => {
        builder();
    }, []);
    if (router.route.includes("/go-trade/order")) {
        return (
            <div className={"h-full relative"}>
                {loading && (
                    <LoadingGoTradeScreen/>
                )}
                <div id={"container_chart"} className={`h-full ${loading ? 'hidden' : ''}`}/>
            </div>
        )
    }
    return (
        <aside className={`${styles["l-main--right"]} relative`}>
            <div className="w-full flex space-x-2 h-12 items-center px-2 z-[15] absolute top-2 justify-between">
                <div className={"flex text-white space-x-1.5"}>
                    <div>
                        {infoSymbol?.symbol}
                    </div>
                    <div>
                        <SelectIsFavourite isShowLike={true} row={infoSymbol} disabled={true}/>
                    </div>
                </div>
                <BoxForm>
                    <SelectBar/>
                </BoxForm>
            </div>
            {loading && (
                <LoadingGoTradeScreen/>
            )}
            <div id={"container_chart"} className={`h-[90%] mt-12 ${loading ? 'hidden' : ''} z-0`}/>
        </aside>
    );
};

export default ChartSection;
