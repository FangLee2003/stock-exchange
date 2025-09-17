import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import useService from "@/hooks/useService";
import useSettingBankApi from "@/hooks/useSettingBankApi";
import SettingBankFormWithInformation from "@/components/Setting/Bank/Form/WithInformationBank";
import SettingUsdtFormWithInformation from "@/components/Setting/Bank/Form/WithInformationUsdt";

const Detail = () => {
    const {translate, router, callApi} = useService();
    const {getById, update, remove} = useSettingBankApi();
    const {data} = getById.useQuery(router.query.detail, {skip: !router.query.detail});

    const schemaBank = yup.object().shape({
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
    const schemaUsdt = yup.object().shape({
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
                {data?.typeBankAccountAdmin === "BANK" ?
                    <CommonForm schema={schemaBank} defaultValue={{}}>
                        <SettingBankFormWithInformation/>
                    </CommonForm> :
                    <CommonForm schema={schemaUsdt} defaultValue={{}}>
                        <SettingUsdtFormWithInformation/>
                    </CommonForm>
                }

            </Layout>
        </div>
    );
};

export default WithAuthSync(Detail);
