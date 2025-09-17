import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import IBFormWithInformation from "@/components/Verify/IB/Form/WithInformation";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";

const Detail = () => {
    const schema = yup.object().shape({});
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{}}>
                    <IBFormWithInformation/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Detail);