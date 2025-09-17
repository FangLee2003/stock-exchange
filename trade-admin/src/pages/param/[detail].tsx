import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import ParamFormWithInformation from "@/components/Param/Form/WithInformation";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import useService from "@/hooks/useService";

const Detail = () => {
    const {translate, router, callApi} = useService();

    const schema = yup.object().shape({
        id: yup.string().required(translate.validate("required")),
        tcmarketKey: yup.string().required(translate.validate("required")),
        tcmarketValue: yup.string().required(translate.validate("required")),
        tcmarketDescription: yup.string().required(translate.validate("required")),
    });

    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{}}>
                    <ParamFormWithInformation/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Detail);
