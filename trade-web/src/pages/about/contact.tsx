import React, {ReactNode} from 'react';
import WithContactUs from "@/components/About/WithContactUs";
import {INextPageWithLayout} from "@/pages/_app";
import Layout from "@/container/Web/Layout/Layout";

const Contact: INextPageWithLayout = () => {
    return (
        <WithContactUs/>
    );
};

Contact.getLayout = function getLayout(page: ReactNode) {
    return (
        <Layout bodyStyle={"bg-white"}>
            {page}
        </Layout>
    )
}

export default Contact;