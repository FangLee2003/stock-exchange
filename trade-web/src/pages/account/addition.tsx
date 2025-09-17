import Layout from "@/container/Web/Layout/Layout";
import React, {ReactElement} from "react";
import withAuthSync from "@/components/Auth/withAuthSync";
import AccountAddition from "@/components/Account/Addition";
import {INextPageWithLayout} from "@/pages/_app";

const Addition: INextPageWithLayout = () => {
    return (
        <AccountAddition/>
    )
}

Addition.getLayout = function getLayout(page: ReactElement) {
    return (
        <Layout className={""}>
            {page}
        </Layout>
    )
}

export default withAuthSync(Addition);
