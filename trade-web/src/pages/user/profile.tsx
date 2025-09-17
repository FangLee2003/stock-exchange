import React, {ReactElement} from 'react';
import Layout from '@/container/Web/Layout/Layout';
import withAuthSync from "@/components/Auth/withAuthSync";
import UserProfile from "@/components/User/Profile/UserProfile";
import {INextPageWithLayout} from "@/pages/_app";

const Profile: INextPageWithLayout = () => {
    return (
        <UserProfile/>
    );
}

Profile.getLayout = function getLayout(page: ReactElement) {
    return (
        <Layout>
            {page}
        </Layout>
    )
}

export default withAuthSync(Profile);