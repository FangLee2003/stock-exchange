import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import SettingBankTable from "@/components/Setting/Bank/SettingBankTable";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
            <SettingBankTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
