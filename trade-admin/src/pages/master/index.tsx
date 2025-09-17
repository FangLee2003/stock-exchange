import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import VerifyMasterTable from "@/components/Verify/Master/VerifyMasterTable";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
            <VerifyMasterTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
