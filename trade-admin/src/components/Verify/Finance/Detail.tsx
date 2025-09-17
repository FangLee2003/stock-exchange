import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import FinanceFormWithInformation from "@/components/Verify/Finance/Form/WithInformation";
import * as yup from "yup";

const Detail = () => {
    const schema = yup.object().shape({});
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{}}>
                    <FinanceFormWithInformation/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default Detail;
