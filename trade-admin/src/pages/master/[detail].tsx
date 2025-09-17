import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import MasterFormWithInformation from "@/components/Verify/Master/Form/WithInformation";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";

const Detail = () => {
    const schema = yup.object().shape({});
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{}}>
                    <MasterFormWithInformation/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Detail);