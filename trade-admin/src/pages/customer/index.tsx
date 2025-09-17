import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import CustomerTable from "@/components/Customer/CustomerTable";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
            <CustomerTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
