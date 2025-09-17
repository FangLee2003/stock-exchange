import React, {useRef} from "react";
import useService from "@/hooks/useService";
import Popup from "@/components/Common/Popup";
import {ReactFCWithChildren} from "@/types";
import useGetStore from "@/hooks/useGetStore";
import {selectLeverageCode, selectSymbol} from "@/services/reducers/tradeReducer";
import NewOrder from "@/components/GoTrade/Order/NewOrder";
import OrderForm from "@/components/GoTrade/Order/OrderForm";

const ButtonSymbolOpened = (props: any) => {
    const {translate} = useService();
    return (
        <button  {...props} className={"md:border space-x-1 flex border-white rounded-sm p-[2px] hover:bg-primary"}>
            <i className="bi bi-info-circle-fill"></i>
            <div className={"md:block hidden"}>
                {translate.form("info")}
            </div>
        </button>
    );
};

const ButtonNewOrderOpened = (props: any) => {
    const {translate} = useService();
    return (
        <button  {...props} className={"space-x-1 flex border-white border rounded-sm p-[2px] hover:bg-primary"}>
            <i className="bi bi-info-circle-fill"></i>
            <div>
                {translate.form("newOrder")}
            </div>
        </button>
    );
};

const Symbol: ReactFCWithChildren<{ closeModal?: () => void, text: string, }> = ({closeModal, text}) => {
    const {translate} = useService();
    const leverage = useGetStore(selectLeverageCode);
    const row = useGetStore(selectSymbol);
    const {minimumOrderSizeInUnits, contractSize, symbol, fullName, currencyLogoId} = row;
    const dataTime = [
        {
            key: "mon",
            value: "<div><span>00:00</span> – <span>23:59</span></div>"
        },
        {
            key: "tue",
            value: "<div><span>00:00</span> – <span>23:59</span></div>"
        },
        {
            key: "wed",
            value: "<div><span>00:00</span> – <span>23:59</span></div>"
        },
        {
            key: "thus",
            value: "<div><span>00:00</span> – <span>23:59</span></div>"
        },
        {
            key: "fri",
            value: "<div><span>00:00</span> – <span>23:59</span></div>"
        },
        {
            key: "sat",
            value: "<div><span>00:00</span> – <span>23:59</span></div>"
        },
        {
            key: "sun",
            value: "<div><span>00:00</span> – <span>23:59</span></div>"
        }
    ]
    return (
        <div className={"bg-trade-accent text-white pb-6 rounded-sm shadow shadow-white"}>
            <div className={"flex max_md:justify-end justify-between items-center  py-2"}>
                <div className={"flex flex-col max_md:hidden"}>
                    <div className={"flex flex-row items-center ml-2 "}>
                        <div dangerouslySetInnerHTML={{__html: currencyLogoId}}/>
                        <div className={"mx-2"}>{symbol} </div>
                    </div>
                    <div className={"mx-2 text-gray-400 text-xs"}>{fullName} </div>
                </div>
                <div className={"mx-2 cursor-pointer"} onClick={closeModal}><i className="bi bi-x-circle"></i></div>
            </div>
            <hr/>
            <div className={"sm:grid max_sm:space-y-4 grid-cols-3 px-2 pt-2"}>
                <div className={"col-span-2 grid grid-cols-2"}>
                    <div className={"space-y-2"}>
                        <div>
                            <div className={"text-gray-400"}>
                                {translate.trade("minOrderSize")}
                            </div>
                            <div>
                                {minimumOrderSizeInUnits || 0}
                            </div>
                        </div>
                        <div>
                            <div className={"text-gray-400"}>
                                {translate.trade("minTransaction")}
                            </div>
                            <div>
                                {minimumOrderSizeInUnits || 0}
                            </div>
                        </div>
                        <div>
                            <div className={"text-gray-400"}>
                                {translate.trade("swap")}
                            </div>
                            <div>
                                <div>
                                    {translate.trade("long")} : 0
                                </div>
                                <div>
                                    {translate.trade("short")} : 0
                                </div>
                            </div>
                        </div>
                    </div>
                    <div className={"space-y-2"}>
                        <div>
                            <div className={"text-gray-400"}>
                                {translate.trade("contractSize")}:
                            </div>
                            <div>
                                {contractSize}
                            </div>
                        </div>
                        <div>
                            <div className={"text-gray-400"}>
                                {translate.trade("leverage")}:
                            </div>
                            <div>
                                {leverage}
                            </div>
                        </div>
                    </div>

                </div>
                <div>
                    <div className={"space-y-1"}>
                        <div className="flex justify-between px-1 rounded-sm">
                            <div className="">{translate.trade("day")}</div>
                            <div>{translate.trade("marketHours")}</div>
                        </div>
                        {dataTime.map((item: any) => {
                            return (
                                <div key={item?.key} className="flex border justify-between px-1 rounded-sm">
                                    <div className="">{translate.trade(item?.key)}</div>
                                    <div dangerouslySetInnerHTML={{__html: item?.value}}></div>
                                </div>
                            )
                        })}
                    </div>
                </div>
            </div>
        </div>
    )
}


const DetailSymbolPopup: ReactFCWithChildren<{ type: "info" | "newOrder" }> = ({
                                                                                                           type,
                                                                                                       }) => {
    const ref = useRef();
    const {translate} = useService();
    // console.log("render")
    return (
        <OrderForm >
            <Popup ref={ref} button={type === "info" ? ButtonSymbolOpened : ButtonNewOrderOpened}
                   contentStyle={{width: 600}}>
                {type === "info" ? (
                    <Symbol text={translate.form(type)}/>
                ) : <NewOrder />}
            </Popup>
        </OrderForm>
    );
};

export default React.memo(DetailSymbolPopup);
