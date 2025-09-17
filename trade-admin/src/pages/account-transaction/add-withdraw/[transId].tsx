import React from 'react';
import Layout from "@/container/Layout";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import CommonForm from "@/components/CommonForm";
import useService from "@/hooks/useService";
import AccountTransactionFormWithAddWithdraw from "@/components/Transaction/Account/Form/WithAddWithdraw";

const TransId = () => {
    const {translate, router} = useService();
    const transId = router.query.transId;

    const schema = yup.object().shape({
        transId: yup
            .string(),
        bankAccountId: yup
            .string(),
        amount: yup
            .string()
            .required(translate.validate("required")),
    });
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{transId: transId}}>
                    <AccountTransactionFormWithAddWithdraw/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(TransId);
