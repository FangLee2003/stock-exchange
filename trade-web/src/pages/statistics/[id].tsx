import useService from "@/hooks/useService";
import Layout from "@/container/Web/Layout/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";
import React, {ReactElement} from "react";
import {INextPageWithLayout} from "@/pages/_app";
import get from "lodash.get";
import Statistics from "@/components/Master/Statistics";

const Id: INextPageWithLayout = () => {
    const {translate, router} = useService();

    return (
        <React.Fragment>
            {get(router, 'query.id') && <Statistics/>}
        </React.Fragment>
    )
}
Id.getLayout = function getLayout(page: ReactElement) {
    return (
        <Layout className={"bg-white"}>
            {page}
        </Layout>
    )
}

export default withAuthSync(Id);
