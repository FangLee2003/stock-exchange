import React, {ReactElement} from 'react';
import {INextPageWithLayout} from "@/pages/_app";
import UserFormWithChangePassword from "@/components/User/Form/WithChangePassword";
import Layout from "@/container/Web/Layout/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";

const ChangePassword: INextPageWithLayout = () => {
    return (
        <UserFormWithChangePassword/>
    );
};

ChangePassword.getLayout = function (page: ReactElement) {
    return (
        <Layout>
            {page}
        </Layout>
    )
}

export default withAuthSync(ChangePassword);