import React, {useEffect} from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import VerifySymbolTable from "@/components/Verify/Symbol/VerifySymbolTable";
import {GoTradeContext, socketGoTrade, socketTradingView} from "@/components/Verify/Symbol/context";
import {useAppDispatch} from "@/store";
import {changeStomp, selectTrading} from "@/services/reducers/tradeReducer";
import useGetStore from "@/hooks/useGetStore";

const Index: INextPageWithLayout = () => {
    const dispatch = useAppDispatch();
    const trading = useGetStore(selectTrading);

    useEffect(() => {
        if (!trading) {
            socketGoTrade.connect({"transId": "531a07e2-8c4f-4299-ba0b-ef1471878cd6"}, function (frame: any) {
                dispatch(changeStomp({trading: socketGoTrade}));
            })
        }
    }, [trading])

    return (
        <Layout>
            {trading &&
                <GoTradeContext.Provider value={{socketTradingView, socketGoTrade}}>
                    <VerifySymbolTable type={"all"}/>
                </GoTradeContext.Provider>
            }
        </Layout>
    );
};

export default withAuthSync(Index);
