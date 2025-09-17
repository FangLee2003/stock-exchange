import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import VerifyGroupSymbolTable from "@/components/Verify/GroupSymbol/VerifyGroupSymbolTable";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
            <VerifyGroupSymbolTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
