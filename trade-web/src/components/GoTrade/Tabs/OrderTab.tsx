import React, {HTMLAttributes, useMemo} from 'react';
import TabTitle from "@/UI/Tab/Title";
import ReactTab from "@/UI/Tab/ReactTab";
import {tabOrder, tabOrderHistory, tabOrderPosition, } from "@/config/constant";
import useService from "@/hooks/useService";
import {ReactFCWithChildren} from "@/types";
import IsDesktop from "@/components/Common/Responsive/IsDesktop";
import IsMobile from "@/components/Common/Responsive/IsMobile";
import useScreen from "@/hooks/useScreen";
import {useRouter} from "next/router";

const OrderSection: ReactFCWithChildren<{} & HTMLAttributes<HTMLDivElement>> = ({children,...props}) => {
    const {translate} = useService();
    const tab = tabOrder;

    return (
        <ReactTab initial={tab[0]} >
            <div className={"h-10"} {...props}>
                <div className="pt-3">
                    <nav className="border-gray-300 w-full max_md:grid grid-cols-3">
                        {tab.map((item: any, index: number) => {
                            return (
                                <TabTitle key={index} title={translate.user(`account.${item.title}`)}
                                          item={item}
                                          className={"p-1 text-center max_sm:text-xs text-sm border-b-2 md:w-48 truncate"}
                                          classNameActive={"border-primary"}
                                />
                            )
                        })}
                    </nav>
                </div>
                <IsMobile>
                    {children}
                </IsMobile>
            </div>
            <IsDesktop>
                {children}
            </IsDesktop>
        </ReactTab>
    );
};

export default OrderSection;
