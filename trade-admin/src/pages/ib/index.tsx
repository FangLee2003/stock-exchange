import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import VerifyIBTable from "@/components/Verify/IB/VerifyIBTable";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
            <VerifyIBTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
