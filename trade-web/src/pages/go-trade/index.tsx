import React, {ReactElement} from 'react';
import GoTradeLayout from "@/container/GoTrade/Layout/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import HomeSection from "@/components/GoTrade/Sections/HomeSection";

const GoTrade: INextPageWithLayout = () => {
    return (
        <GoTradeLayout>
            <HomeSection/>
        </GoTradeLayout>
    );
};

GoTrade.getLayout = function getLayout(page: ReactElement) {
    return page;
}
export default withAuthSync(GoTrade);
