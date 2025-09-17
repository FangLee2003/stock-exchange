import withAuthSync from "@/components/Auth/withAuthSync";
import React, {ReactElement} from "react";
import Layout from "@/container/Web/Layout/Layout";
import MasterHome from "@/components/Master/MasterHome";
import BoxForm from "@/components/BoxForm";
import useService from "@/hooks/useService";

function CopyTrading() {
    const {translate, callApi, router} = useService();

    return (
        <BoxForm>
            <MasterHome/>
        </BoxForm>
    )
}

CopyTrading.getLayout = function getLayout(page: ReactElement) {
    return (
        <Layout>
            {page}
        </Layout>
    )
}

export default withAuthSync(CopyTrading);
