import React from 'react';
import Layout from "@/container/Layout";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import CommonForm from "@/components/CommonForm";
import GroupSymbolFormWithAdd from "@/components/Verify/GroupSymbol/Form/WithAdd"
import useService from "@/hooks/useService";

const Add = () => {
    const {translate} = useService();

    const schema = yup.object().shape({
        groupSymbol: yup
            .string()
            .required(translate.validate("required")),
        description: yup
            .string()
            .required(translate.validate("required")),
        spreadMin: yup
            .string()
            .required(translate.validate("required")),
        spreadMax: yup
            .string()
            .required(translate.validate("required")),
    });

    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{}}>
                    <GroupSymbolFormWithAdd/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Add);