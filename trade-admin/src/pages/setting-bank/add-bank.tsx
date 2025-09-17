import React from 'react';
import Layout from "@/container/Layout";
import SettingBankFormWithAddBank from "@/components/Setting/Bank/Form/WithAddBank";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import CommonForm from "@/components/CommonForm";
import useService from "@/hooks/useService";

const AddBank = () => {
    const {translate} = useService();

    const schema = yup.object().shape({
        bankAccount: yup
            .string()
            .required(translate.validate("required")),
        accountNumber: yup
            .string()
            .required(translate.validate("required")),
        bankName: yup
            .string()
            .required(translate.validate("required")),
        bankAddress: yup
            .string()
            .required(translate.validate("required")),
        primaryAccount: yup
            .string()
            .required(translate.validate("required")),
        bankCardImage: yup
            .string()
            .required(translate.validate("required")),
    });
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{
                    primaryAccount: "0"
                }}>
                    <SettingBankFormWithAddBank/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(AddBank);