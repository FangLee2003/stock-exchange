import React from 'react';
import Layout from "@/container/Layout";
import WithAuthSync from "@/components/Auth/withAuthSync";
import CommonForm from "@/components/CommonForm";
import useValidate from "@/hooks/useValidate";
import GroupTransactionFormWithInformation from "@/components/Transaction/Group/Form/WithInformation";

const Detail = () => {
    const {addGroupTransaction: {schema, defaultValue}} = useValidate();
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={defaultValue}>
                    <GroupTransactionFormWithInformation/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Detail);
