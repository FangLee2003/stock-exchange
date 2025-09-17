import React from 'react';
import Layout from "@/container/Layout";
import WithAuthSync from "@/components/Auth/withAuthSync";
import useService from "@/hooks/useService";
import GroupSymbolDetail from "@/components/Verify/GroupSymbol/GroupSymbolDetail";

const Detail = () => {
    const {translate} = useService();

    return (
        <div>
            <Layout>
                <GroupSymbolDetail/>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Detail);
