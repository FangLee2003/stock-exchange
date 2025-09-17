import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import SettingCurrencyTable from "@/components/Setting/Currency/SettingCurrencyTable";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
            <SettingCurrencyTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
