import React from 'react';
import TabPanel from "@/UI/Tab/Panel";
import OrderTable from "@/components/GoTrade/tables/OrderTable";
import useAccountApi from "@/hooks/useAccountApi";
import {tabOrder,} from "@/config/constant";

const OrderSection = () => {
    const {getListOpenPosition, getListClosePosition, getListActivePosition} = useAccountApi();
    const tab = tabOrder;

    return (
        <React.Fragment>
            <TabPanel item={tab[0]}>
                <OrderTable type={tab[0].type} api={getListOpenPosition}/>
            </TabPanel>
            <TabPanel item={tab[1]}>
                <OrderTable type={tab[1].type} api={getListActivePosition}/>
            </TabPanel>
            <TabPanel item={tab[2]}>
                <OrderTable type={tab[2].type} api={getListClosePosition}/>
            </TabPanel>
        </React.Fragment>
    );
};

export default OrderSection;
