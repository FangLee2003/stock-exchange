import React, {ReactElement} from 'react';
import GoTradeLayout from "@/container/GoTrade/Layout/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import IsMobile from "@/components/Common/Responsive/IsMobile";
import useAccountApi from "@/hooks/useAccountApi";
import {tabOrder} from "@/config/constant";
import OrderTable from "@/components/GoTrade/tables/OrderTable";
import SelectFilterHistory from "@/components/GoTrade/SelectFilterHistory";
import BoxForm from "@/components/BoxForm";

const History: INextPageWithLayout = () => {
    const {getListClosePosition,} = useAccountApi();
    const tab = tabOrder;
    return (
        <React.Fragment>
            <IsMobile>
                <BoxForm >
                   <div className={"flex flex-col"}>
                       <SelectFilterHistory/>
                       <OrderTable type={tab[2].type} api={getListClosePosition} params={{time:1}}/>
                   </div>
                </BoxForm>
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
