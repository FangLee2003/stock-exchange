import React, {ReactElement} from 'react';
import GoTradeLayout from "@/container/GoTrade/Layout/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import IsMobile from "@/components/Common/Responsive/IsMobile";
import OrderTab from "@/components/GoTrade/Tabs/OrderTab";
import OrderSection from "@/components/GoTrade/Sections/OrderSection";
import BoxForm from "@/components/BoxForm";

const History: INextPageWithLayout = () => {
    return (
        <React.Fragment>
            <IsMobile>
                <OrderTab className={"w-full flex flex-col text-white"}>
                    <div className={"mt-1 overflow-auto h-screen"}>
                       <BoxForm>
                           <OrderSection/>
                       </BoxForm>
                    </div>
                </OrderTab>
            </IsMobile>
        </React.Fragment>
    );
};

History.getLayout = function getLayout(page: ReactElement) {
    return (
        <GoTradeLayout>
            {page}
        </GoTradeLayout>
    )
}

export default withAuthSync(History);
