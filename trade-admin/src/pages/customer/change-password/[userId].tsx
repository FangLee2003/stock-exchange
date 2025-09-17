import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import CustomerFormWithChangePassword from "@/components/Customer/Form/WithChangePassword";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import useService from "@/hooks/useService";

const Detail = () => {
    const {translate, router} = useService();
    const userId = router.query.userId;

    const schema = yup.object().shape({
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
                <CommonForm schema={schema} defaultValue={{userId: userId}}>
                    <CustomerFormWithChangePassword/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Detail);
