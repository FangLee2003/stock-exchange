import React, {useEffect} from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import OpenOrderTable from "@/components/Order/OpenOrderTable";
import {GoTradeContext, socketGoTrade, socketTradingView} from "@/components/Verify/Symbol/context";
import {useAppDispatch} from "@/store";
import useGetStore from "@/hooks/useGetStore";
import {changeStomp, selectTrading} from "@/services/reducers/tradeReducer";

const Index: INextPageWithLayout = () => {
    const dispatch = useAppDispatch();
    const trading = useGetStore(selectTrading);

    useEffect(() => {
            if (!trading) {
                socketGoTrade.debug = () => {};
                socketGoTrade.connect({"transId": "ad1420d2-1995-4e50-8d32-8ad74778ab47"}, function (frame: any) {
                    dispatch(changeStomp({trading: socketGoTrade}));
                })
            }
        },
        [trading]
    )

    return (
        <Layout>
            {trading &&
                <GoTradeContext.Provider value={{socketTradingView, socketGoTrade}}>
                    <OpenOrderTable/>
                </GoTradeContext.Provider>
            }
        </Layout>
    );
};

export default withAuthSync(Index);
