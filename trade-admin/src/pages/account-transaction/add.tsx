import React from 'react';
import Layout from "@/container/Layout";
import WithAuthSync from "@/components/Auth/withAuthSync";
import CommonForm from "@/components/CommonForm";
import AccountTransactionFormWithAdd from "@/components/Transaction/Account/Form/WithAdd";
import useValidate from "@/hooks/useValidate";

const Add = () => {
    const {addAccountTransaction: {schema, defaultValue}} = useValidate();
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={defaultValue}>
                    <AccountTransactionFormWithAdd/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Add);
