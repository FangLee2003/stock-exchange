import React, {HTMLAttributes} from 'react';
import TabTitle from "@/UI/Tab/Title";
import ReactTab from "@/UI/Tab/ReactTab";
import useService from "@/hooks/useService";
import {ReactFCWithChildren} from "@/types";
import TabPanel from "@/UI/Tab/Panel";
import GroupMatchNumberField from "@/components/GoTrade/GroupMatchNumberField";
import BuySellComponent from "@/components/GoTrade/BuySellComponent";
import CreateOrder from "@/components/GoTrade/Order/CreateOrder";
import OrderForm from "@/components/GoTrade/Order/OrderForm";
import OrderTab from "@/components/GoTrade/Tabs/OrderTab";
import IsMobile from "@/components/Common/Responsive/IsMobile";


const OrderSection: ReactFCWithChildren<{} & HTMLAttributes<HTMLDivElement>> = ({children, ...props}) => {
    const {translate} = useService();
    const tab = [
        {
            id: 1,
            title: "market"
        },
        {
            id: 2,
            title: "pendingCommandOrders"
        }
    ]
    return (
        <ReactTab initial={tab[0]}>
            <div className={""} {...props}>
                <div className="flex items-center justify-between w-full">
                    <nav className="flex border-gray-300 w-full bg-trade-dark">
                        {tab.map((item: any, index: number) => {
                            return (
                                <TabTitle key={index} title={translate.trade(`${item.title}`)}
                                          item={item}
                                          className={"p-1 uppercase text-center max_sm:text-xs text-sm border-b-2 w-1/2"}
                                          classNameActive={"border-primary"}
                                />
                            )
                        })}
                    </nav>
                </div>
                <div className={""}>
                    <OrderForm >
                        <TabPanel item={tab[0]}>
                            <CreateOrder>
                                <BuySellComponent/>
                            </CreateOrder>
                        </TabPanel>
                    </OrderForm>
                    <OrderForm type={"pending"}>
                        <TabPanel item={tab[1]}>
                            <CreateOrder>
                                <BuySellComponent type={"Limit"}/>
                                <GroupMatchNumberField label={"price"} minCheck={-1} maxCheck={-1} name={"activationPrice"} type={"number"} min={0}
                                                       amount={0.01}/>
                            </CreateOrder>
                        </TabPanel>
                    </OrderForm>
                </div>
            </div>
        </ReactTab>
    );
};

export default React.memo(OrderSection);
