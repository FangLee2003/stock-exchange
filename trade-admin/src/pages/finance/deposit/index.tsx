import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import VerifyFinanceTable from "@/components/Verify/Finance/VerifyFinanceTable";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
            <VerifyFinanceTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
