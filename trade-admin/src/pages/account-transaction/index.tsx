import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import AccountTransactionTable from "@/components/Transaction/Account/AccountTransactionTable";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
            <AccountTransactionTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
