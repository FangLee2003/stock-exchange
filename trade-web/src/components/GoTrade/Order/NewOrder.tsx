import {ReactFCWithChildren} from "@/types";
import useGetStore from "@/hooks/useGetStore";
import {selectSymbol} from "@/services/reducers/tradeReducer";
import NewOrderTab from "@/components/GoTrade/Tabs/NewOrderTab";
import React from "react";
import useScreen from "@/hooks/useScreen";
import {useRouter} from "next/router";
import DetailSymbolPopup from "@/components/GoTrade/DetailSymbolPopup";
import IsMobile from "@/components/Common/Responsive/IsMobile";
import OrderTab from "@/components/GoTrade/Tabs/OrderTab";
import OrderSection from "@/components/GoTrade/Sections/OrderSection";

const NewOrder: ReactFCWithChildren<{ closeModal?: () => void }> = ({closeModal, children}) => {
    const row = useGetStore(selectSymbol);
    const {symbol, fullName, currencyLogoId} = row;
    const {isTable} = useScreen();
    const router = useRouter();
    const closeOrBack = () => {
        if (isTable) {
            router.back();
        } else if (closeModal) {
            closeModal();
        }
    }

    return (
        <div
            className={"overflow-auto bg-trade-accent text-white md:pb-6 rounded-md shadow shadow-white max_md:border-t md:w-auto w-full"}>
            <div className={"h-[50px] flex justify-between items-center  py-2"}>
                <div className={"flex flex-col"}>
                    <div className={"flex flex-row items-center ml-2"}>
                        <div dangerouslySetInnerHTML={{__html: currencyLogoId}}/>
                        <div className={"mx-2"}>{symbol} </div>
                    </div>
                    <div className={"mx-2 text-gray-400 text-xs"}>{fullName} </div>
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
            <NewOrderTab/>
            <IsMobile>
                <OrderTab className={"w-full flex flex-col text-white"}>
                    <div className={"mt-1 overflow-auto"}>
                        <OrderSection/>
                    </div>
                </OrderTab>
            </IsMobile>
        </div>
    )
}

export default NewOrder;
