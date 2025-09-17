import useService from "@/hooks/useService";
import Layout from '@/container/Web/Layout/Layout';
import React, {ReactElement} from "react";
import {INextPageWithLayout} from "@/pages/_app";
import * as yup from "yup";
import AccountForm from "@/components/Account/Form/AccountForm";
import withAuthSync from "@/components/Auth/withAuthSync";
import WithdrawForm from "@/components/Account/Form/WithdrawForm";
import AccountDetail from "@/components/Account/Detail";
import {typeBankAccount} from "@/types/enums";

const Id: INextPageWithLayout = () => {
    const {translate} = useService();
    const schema = yup.object().shape({
        type: yup.string(),
        amount: yup
            .number().typeError(translate.validate("required")).min(1, translate.validate("format.min_amount", {length: 1}))
            .required(translate.validate("required")),
        bankAccountId: yup
            .string()
            .required(translate.validate("required")),
    })

    return (
        <AccountForm schema={schema} defaultValue={{amount: "", bankAccountId: '', type: typeBankAccount.bank}}>
            <AccountDetail/>
            <WithdrawForm/>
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
