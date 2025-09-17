import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import GroupTransactionTable from "@/components/Transaction/Group/GroupTransactionTable";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
            <GroupTransactionTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
