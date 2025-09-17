import React, {ReactElement, useEffect} from 'react';
import GoTradeLayout from "@/container/GoTrade/Layout/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import useGetStore from "@/hooks/useGetStore";
import {selectSymbol} from "@/services/reducers/tradeReducer";
import useService from "@/hooks/useService";
import {useRouter} from "next/router";
import OrderForm from "@/components/GoTrade/Order/OrderForm";
import useScreen from "@/hooks/useScreen";
import ChartSection from "@/components/GoTrade/Sections/ChartSection";
import DetailPositionOrder from "@/components/GoTrade/Order/DetailPositionOrder";

const DetailOrder: INextPageWithLayout = () => {
    const {translate} = useService();
    const infoSymbol = useGetStore(selectSymbol);
    const router = useRouter();
    const {isTable} = useScreen();
    useEffect(() => {
        if (!infoSymbol?.id) {
            router.push("/go-trade")
        }
    }, []);
    return (
        <OrderForm>
            {(infoSymbol?.id && isTable) && (
                <DetailPositionOrder>
                    <div className={`h-1/3 w-full`}>
                        <ChartSection/>
                    </div>
                </DetailPositionOrder>
            )}
        </OrderForm>
    );
};

DetailOrder.getLayout = function getLayout(page: ReactElement) {
    return (
        <GoTradeLayout>
            {page}
        </GoTradeLayout>
    )
}

export default withAuthSync(DetailOrder);
