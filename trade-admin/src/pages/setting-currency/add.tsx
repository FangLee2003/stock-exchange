import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import SettingCurrencyFormWithAdd from "@/components/Setting/Currency/Form/WithAdd";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import useService from "@/hooks/useService";

const Add = () => {
    const {translate} = useService();

    const schema = yup.object().shape({
        currency: yup
            .string()
            .required(translate.validate("required")),
        amount: yup
            .string()
            .required(translate.validate("required")),
        description: yup
            .string()
            .required(translate.validate("required")),
    });
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{
                    currency: "USD"
                }}>
                    <SettingCurrencyFormWithAdd/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Add);