import {ReactFCWithChildren} from "@/types";
import useGetStore from "@/hooks/useGetStore";
import {selectOrder, selectSymbol} from "@/services/reducers/tradeReducer";
import NewOrderTab from "@/components/GoTrade/Tabs/NewOrderTab";
import React from "react";
import useScreen from "@/hooks/useScreen";
import {useRouter} from "next/router";
import DetailSymbolPopup from "@/components/GoTrade/DetailSymbolPopup";
import CreateOrder from "@/components/GoTrade/Order/CreateOrder";
import BuySellComponent from "@/components/GoTrade/BuySellComponent";
import Button from "@/UI/Button";
import useService from "@/hooks/useService";

const DetailPositionOrder: ReactFCWithChildren<{ closeModal?: () => void}> = ({closeModal, children}) => {
    const row = useGetStore(selectSymbol);
    const {translate} = useService();
    const {symbol, fullName, currencyLogoId} = row;
    const {isTable} = useScreen();
    const router = useRouter();
    const order  = useGetStore(selectOrder);
    const closeOrBack = () => {
        if (isTable) {
            router.back();
        } else if (closeModal) {
            closeModal();
        }
    }
    return (
        <div
            className={"bg-trade-accent text-white md:pb-6 rounded-md shadow shadow-white max_md:border-t md:w-auto w-full"}>
            <div className={"h-[50px] flex justify-between items-center  py-2"}>
                <div className={"flex flex-col"}>
                    <div className={"flex flex-row items-center ml-2"}>
                        <div dangerouslySetInnerHTML={{__html: currencyLogoId}}/>
                        <div className={"mx-2"}>{symbol} </div>
                    </div>
                    <div className={"mx-2 text-gray-400 text-xs"}>{order?.id} </div>
                </div>
                <div className={"mx-2 cursor-pointer"}>
                    {isTable ? (
                        <div className={"space-x-3 flex"}>
                            <DetailSymbolPopup type={"info"}/>
                            <i onClick={closeOrBack} className="bi bi-arrow-left hover:bg-primary rounded-sm"></i>
                        </div>
                    ) : (
                        <i onClick={closeOrBack} className="bi bi-x-circle"></i>
                    )}
                </div>
            </div>
            {children}
            <CreateOrder>
                <div className={"grid grid-cols-4 mt-4"}>
                    <div className={"flex flex-col items-center space-y-1"}>
                        <div className={"sm:text-sm text-[10px] uppercase text-gray-400"}>
                            {translate.account("side")}
                        </div>
                        <div className={"text-xs"}>
                            <label
                                className={`${order?.side.includes("BUY") ? "bg-secondary" : "bg-accent"} badge`}
                                style={{width: "max-content"}}>{translate.form(`${order?.side}`.toLowerCase())}</label>
                        </div>
                    </div>

                    <div className={"flex flex-col items-center space-y-1"}>
                        <div className={"sm:text-sm text-[10px] uppercase  text-gray-400"}>
                            {translate.account("volume")}
                        </div>
                        <div className={"text-xs uppercase"}>
                                {order?.volume}
                        </div>
                    </div>

                    <div className={"flex flex-col items-center space-y-1"}>
                        <div className={"sm:text-sm text-[10px] uppercase  text-gray-400"}>
                            {translate.account("openPrice")}
                        </div>
                        <div className={"text-xs uppercase"}>
                            {order?.openPrice}
                        </div>
                    </div>

                    <div className={"flex flex-col items-center space-y-1"}>
                        <div className={"sm:text-sm text-[10px] uppercase  text-gray-400"}>
                            {translate.account("profit")}
                        </div>
                        <div className={"text-xs uppercase"}>
                            {order?.profit}
                        </div>
                    </div>
                </div>
            </CreateOrder>
        </div>
    )
}

export default DetailPositionOrder;
