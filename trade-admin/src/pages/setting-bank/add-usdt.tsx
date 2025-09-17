import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import SettingBankFormWithAddUsdt from "@/components/Setting/Bank/Form/WithAddUsdt";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import useService from "@/hooks/useService";

const AddBank = () => {
    const {translate} = useService();

    const schema = yup.object().shape({
        digitalCurrency: yup
            .string()
            .required(translate.validate("required")),
        addressDigitalCurrency: yup
            .string()
            .required(translate.validate("required")),
        primaryAccount: yup
            .string()
            .required(translate.validate("required")),
        qrCodeDigitalCurrency: yup
            .string()
            .required(translate.validate("required")),
    });
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{
                    primaryAccount: "0"
                }}>
                    <SettingBankFormWithAddUsdt/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(AddBank);