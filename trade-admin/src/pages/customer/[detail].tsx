import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import useService from "@/hooks/useService";
import {profile_config} from "@/components/Verify/Kyc/user.config";
import {TypeBankAccountForm, TypeProfileTab} from "@/utils/types/enums";
import CustomerKyc from "@/components/Customer/Kyc";

const Detail = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue} = profile_config;

    const userInformationSchema = yup.object().shape({
        // name: yup.string().required(translate.validate("required")),
        // phone: yup.string().matches(/^\d{10,}$/, translate.validate("format.phone")).required(translate.validate("required")),
        country: yup.string().max(100).required(translate.validate("required")),
        city: yup.string().max(100).required(translate.validate("required")),
        district: yup.string().max(100).required(translate.validate("required")),
        address: yup.string().max(255).required(translate.validate("required")),
        issuePlace: yup.string().max(255).required(translate.validate("required")),
        issueDate: yup.string().max(30).matches(/^(0[1-9]|[12]\d|3[01])-(0[1-9]|1[0-2])-\d{4}$/, translate.validate("format.check", {field: translate.form("issueDate")})).required(translate.validate("required")),
        frontIdentityImage: yup.string().url().required(translate.validate("required")),
        behideIdentityImage: yup.string().url().required(translate.validate("required")),
        identifyName: yup.string().max(100).required(translate.validate("required")),
        identifyNumber: yup.string().max(100).required(translate.validate("required")),
        typeProfileTab: yup.string().oneOf([TypeProfileTab.USER_INFORMATION, TypeProfileTab.ACCOUNT_INFORMATION]),
        typeBankAccountForm: yup.string().oneOf([TypeBankAccountForm.BANK, TypeBankAccountForm.USDT]),
    });

    return (
        <Layout>
            <CommonForm schema={userInformationSchema} defaultValue={defaultValue}>
                <CustomerKyc/>
            </CommonForm>
        </Layout>
    );
};

export default WithAuthSync(Detail);
