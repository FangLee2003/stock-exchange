import React from 'react';
import Layout from "@/container/Layout";
import WithAuthSync from "@/components/Auth/withAuthSync";
import CommonForm from "@/components/CommonForm";
import GroupTransactionFormWithAdd from "@/components/Transaction/Group/Form/WithAdd";
import useValidate from "@/hooks/useValidate";

const Add = () => {
    const {addGroupTransaction: {schema, defaultValue}} = useValidate();
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={defaultValue}>
                    <GroupTransactionFormWithAdd/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Add);
