import React from 'react';
import {Tab, TabList, TabPanel, Tabs} from "react-tabs";
import {ReactFCWithChildren} from "@/types";
import useService from "@/hooks/useService";

const AccountPaymentHistoryTabs:ReactFCWithChildren<any> = ({children}) => {
    const {translate} = useService();
    const tab_titles = [
        {
            id: "paymentHistory",
            text: "Payment History",
        },
        {
            id: "tradingHistory",
            text: "Trading History",
        }
    ]
    return (
        <Tabs className={"container mx-auto mt-[-38px] px-2"}>
            <TabList >
                <div className={"max_sm:text-center text-white"}>
                    <Tab>
                        {translate.account("paymentHistory")}
                    </Tab>
                    <Tab>
                        {translate.account("tradingHistory")}
                    </Tab>
                </div>
            </TabList>
            {tab_titles.map((item:any, index:number) => (
                <TabPanel key={index} className={"mt-3 bg-white"}>
                    <div className="text-sm text-gray-500 dark:text-gray-400 p-2 md:p-10">
                        {children[index]}
                    </div>
                </TabPanel>
            ))}
        </Tabs>
    );
}

export default AccountPaymentHistoryTabs;
