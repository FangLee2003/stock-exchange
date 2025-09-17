import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import useService from "@/hooks/useService";
import SymbolFormWithInformation from "@/components/Verify/Symbol/Form/WithInformation";

const Detail = () => {
    const {translate} = useService();

    const schema = yup.object().shape({
        fullName: yup
            .string()
            .required(translate.validate("required")),
        exchange: yup
            .string()
            .required(translate.validate("required")),
        description: yup
            .string()
            .required(translate.validate("required")),
        type: yup
            .string()
            .required(translate.validate("required")),
        subType: yup
            .string()
            .required(translate.validate("required")),
        contractSize: yup
            .string()
            .required(translate.validate("required")),
        ask: yup
            .string()
            .required(translate.validate("required")),
        bid: yup
            .string()
            .required(translate.validate("required")),
        symbolCode: yup
            .string()
            .required(translate.validate("required")),
    });

    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{}}>
                    <SymbolFormWithInformation/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Detail);
