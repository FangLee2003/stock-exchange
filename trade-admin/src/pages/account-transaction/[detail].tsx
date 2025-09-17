import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import AccountTransactionFormWithInformation from "@/components/Transaction/Account/Form/WithInformation";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import useService from "@/hooks/useService";

const Detail = () => {
    const {translate} = useService();

    const schema = yup.object().shape({
        transactionAccount: yup
            .string()
            .required(translate.validate("required")),
        leverageCode: yup
            .string()
            .required(translate.validate("required")),
        balance: yup
            .string()
            .required(translate.validate("required"))        ,
        currency: yup
            .string()
            .required(translate.validate("required"))        ,
        requestMaster: yup
            .string()
            .required(translate.validate("required"))
        ,
    });
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{}}>
                    <AccountTransactionFormWithInformation/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Detail);
