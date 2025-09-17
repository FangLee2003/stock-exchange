import React from "react";
import Layout from "@/container/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import {INextPageWithLayout} from "@/pages/_app";
import ParamTable from "@/components/Param/ParamTable";

const Index: INextPageWithLayout = () => {
    return (
        <Layout>
            <ParamTable/>
        </Layout>
    );
};

export default withAuthSync(Index);
