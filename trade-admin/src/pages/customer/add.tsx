import React from 'react';
import Layout from "@/container/Layout";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import CommonForm from "@/components/CommonForm";
import CustomerFormWithAdd from "@/components/Customer/Form/WithAdd";
import useService from "@/hooks/useService";

const Add = () => {
    const {translate} = useService();

    const schema = yup.object().shape({
        email: yup
            .string()
            .email(translate.validate("format.email"))
            .required(translate.validate("required")),
        phone: yup
            .string()
            .min(10, translate.validate("format.min", {length: 10})),
        userName: yup
            .string()
            .required(translate.validate("required")),
        requestIb: yup
            .string()
            .required(),
        password: yup
            .string()
            .min(6, translate.validate("format.min", {length: 6}))
            .max(12, translate.validate("format.max", {length: 12}))
            .required(translate.validate("required")),
        confirmPassword: yup
            .string()
            .min(6, translate.validate("format.min", {length: 6}))
            .max(12, translate.validate("format.max", {length: 12}))
            .oneOf([yup.ref("password")], translate.validate("format.verifyPasswordMatch"))
            .required(translate.validate("required"))
    });
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{requestIb: "INIT"}}>
                    <CustomerFormWithAdd/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Add);
