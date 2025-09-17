import React, {ReactElement} from 'react';
import TreeIb from "@/components/User/TreeIb/TreeIb";
import Layout from "@/container/Web/Layout/Layout";
import withAuthSync from "@/components/Auth/withAuthSync";

const Index = () => {
    return (
        <React.Fragment>
            {/*<AccountDetail/>*/}
            <TreeIb/>
        </React.Fragment>
    );
};
Index.getLayout = function getLayout(page: ReactElement) {
    return (
        <Layout className={"bg-white"}>
            {page}
        </Layout>
    )
}
export default withAuthSync(Index);
