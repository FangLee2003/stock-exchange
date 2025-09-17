import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import VerifyKycTable from "@/components/Verify/Kyc/VerifyKycTable";

const Index: INextPageWithLayout = () => {

    return (
        <Layout>
            <VerifyKycTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
