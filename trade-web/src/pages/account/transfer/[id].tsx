import useService from "@/hooks/useService";
import Layout from '@/container/Web/Layout/Layout';
import React, {ReactElement} from "react";
import {INextPageWithLayout} from "@/pages/_app";
import * as yup from "yup";
import AccountForm from "@/components/Account/Form/AccountForm";
import withAuthSync from "@/components/Auth/withAuthSync";
import get from "lodash.get";
import TransferForm from "@/components/Account/Form/TransferForm";
import AccountDetail from "@/components/Account/Detail";

const Id: INextPageWithLayout = () => {
    const {translate, router} = useService();
    const schema = yup.object().shape({
        amount: yup
            .number().min(1, translate.validate("format.min_amount", {length: 1}))
            .required(translate.validate("required")),
        transIdDebit: yup
            .string()
            .required(translate.validate("required")),
        transIdCredit: yup
            .string()
            .required(translate.validate("required")),
    })
    return (
        <React.Fragment>
            {get(router, 'query.id') && <AccountForm schema={schema} defaultValue={{
                amount: '',
                transIdDebit: get(router, 'query.id') || '',
                transIdCredit: ''
            }}>
                <AccountDetail/>
                <TransferForm/>
            </AccountForm>}
        </React.Fragment>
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
