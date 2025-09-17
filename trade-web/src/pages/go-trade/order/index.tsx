import React, {ReactElement, useEffect} from 'react';
import GoTradeLayout from "@/container/GoTrade/Layout/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import useGetStore from "@/hooks/useGetStore";
import {selectSymbol} from "@/services/reducers/tradeReducer";
import useService from "@/hooks/useService";
import {useRouter} from "next/router";
import useScreen from "@/hooks/useScreen";
import ChartSection from "@/components/GoTrade/Sections/ChartSection";
import OrderForm from "@/components/GoTrade/Order/OrderForm";
import NewOrder from "@/components/GoTrade/Order/NewOrder";

const Order: INextPageWithLayout = () => {
    const {translate} = useService();
    const infoSymbol = useGetStore(selectSymbol);
    const router = useRouter();
    const {isTable} = useScreen();

    return (
        <OrderForm>
            {(infoSymbol?.id && isTable) && <NewOrder>
                <div className={`h-1/3 w-full`}>
                    <ChartSection/>
                </div>
            </NewOrder>}
        </OrderForm>
    );
};

Order.getLayout = function getLayout(page: ReactElement) {
    return (
        <GoTradeLayout>
            {page}
        </GoTradeLayout>
    )
}

export default withAuthSync(Order);
