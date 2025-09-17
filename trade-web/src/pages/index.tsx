import withAuthSync from "@/components/Auth/withAuthSync";
import React, {ReactNode} from "react";
import Layout from "@/container/Web/Layout/Layout";
import 'react-tabs/style/react-tabs.css';
import AccountHome from "@/components/Account/Home";

const Home = () => {
    return (
        <AccountHome/>
    );
};

Home.getLayout = function getLayout(page: ReactNode) {
    return (
        <Layout className={""}>
            {page}
        </Layout>
    )
}

export default withAuthSync(Home);