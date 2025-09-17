import useService from "@/hooks/useService";
import Layout from '@/container/Web/Layout/Layout';
import React, {ReactElement} from "react";
import {INextPageWithLayout} from "@/pages/_app";
import * as yup from "yup";
import AccountForm from "@/components/Account/Form/AccountForm";
import withAuthSync from "@/components/Auth/withAuthSync";
import {typeBankAccount} from "@/types/enums";
import DepositForm from "@/components/Account/Form/DepositForm";
import AccountDetail from "@/components/Account/Detail";

const Id: INextPageWithLayout = () => {
    const {translate} = useService();
    const amountSchema = yup.object().shape({
        form: yup.string(),
        type: yup.string()
            .oneOf([typeBankAccount.bank, typeBankAccount.usdt])
            .required(translate.validate("required")),
        amount: yup
            .number().typeError(translate.validate("required")).min(1, translate.validate("format.min_amount", {length: 1})).max(50000, translate.validate("format.min_amount", {length: 50000}))
    }).when((values, schema, options) => {
        if (options.value.form !== "amount") return bankSchema;
        return schema
    });
    const bankSchema = yup.object().shape({
        imageTransfer: yup
            .string()
            .required(translate.validate("required")),
    });

    return (
        <AccountForm schema={amountSchema} defaultValue={{amount: "", form: 'amount', type: typeBankAccount.bank}}>
            <AccountDetail/>
            <DepositForm/>
        </AccountForm>
    )
}
Id.getLayout = function getLayout(page: ReactElement) {
    return (
        <Layout className={"bg-white"}>
            {page}
        </Layout>
    )
}

export default withAuthSync(Id);
