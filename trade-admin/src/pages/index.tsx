import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
        </Layout>
    );
};

export default withAuthSync(Index);
