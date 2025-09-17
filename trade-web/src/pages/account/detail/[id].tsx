import Layout from "@/container/Web/Layout/Layout";
import React, {ReactElement} from "react";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import AccountDetail from "@/components/Account/Detail";
import HistoryTable from "@/components/Account/History/HistoryTable";
import AccountForm from "@/components/Account/Form/AccountForm";
import TabTitle from "@/UI/Tab/Title";
import TabPanel from "@/UI/Tab/Panel";
import ReactTab from "@/UI/Tab/ReactTab";
import TradingTable from "@/components/Account/Tradding/TradingTable";
import useService from "@/hooks/useService";

const AccountContent: INextPageWithLayout = () => {
    const {translate} = useService();
    const tab = [
        {
            id: "account.paymentHistory",
            title: "Payment History",
        },
        {
            id: "account.tradingHistory",
            title: "Trading History",
        }
    ];

    return (
        <div>
            <AccountForm>
                <AccountDetail/>
            </AccountForm>
            <div className={"md:container mx-auto px-2"}>
                <ReactTab initial={tab[0]}>
                    <div className={"space-y-3 mt-[-58px]"}>
                        <div className="w-full pt-3 flex gap-2 items-center">
                            <nav className="flex ">
                                {tab.map((item: any, index: number) => {
                                    return (
                                        <TabTitle key={index} title={translate.user(item.id)} item={item}
                                                  className={"w-[170px] h-[46px] p-1 text-center max_xs:text-xs text-sm border border-b-0 rounded-t-md"}
                                                  style={{color: "white"}}
                                                  classNameActive={"bg-white !text-primary"}/>
                                    )
                                })}
                            </nav>
                        </div>
                    </div>
                    <div className={"my-4"}>
                        <TabPanel item={tab[0]}>
                            <HistoryTable/>
                        </TabPanel>
                        <TabPanel item={tab[1]}>
                            <TradingTable/>
                        </TabPanel>
                    </div>
                </ReactTab>
            </div>
        </div>
    )
}

AccountContent.getLayout = function getLayout(page: ReactElement) {
    return (
        <Layout className={"bg-white"}>
            {page}
        </Layout>
    )
}

export default withAuthSync(AccountContent);
