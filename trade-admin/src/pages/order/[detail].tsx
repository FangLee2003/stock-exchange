import React from 'react';
import Layout from "@/container/Layout";
import CommonForm from "@/components/CommonForm";
import WithAuthSync from "@/components/Auth/withAuthSync";
import * as yup from "yup";
import useService from "@/hooks/useService";
import OrderFormWithInformation from "@/components/Order/Form/WithInformation";

const Detail = () => {
    const {translate} = useService();

    const schema = yup.object().shape({
        transAcctId: yup
            .string()
            .required(translate.validate("required")),
        symbol: yup
            .string()
            .required(translate.validate("required")),
        volume: yup
            .string()
            .required(translate.validate("required")),
        side: yup
            .string()
            .required(translate.validate("required")),
        openPrice: yup
            .string()
            .required(translate.validate("required")),
        closePrice: yup
            .string(),
        currentPrice: yup
            .string()
            .required(translate.validate("required")),
        stopLoss: yup
            .string()
            .required(translate.validate("required")),
        takeProfit: yup
            .string()
            .required(translate.validate("required")),
        swap: yup
            .string()
            .required(translate.validate("required")),
        commission: yup
            .string()
            .required(translate.validate("required")),
        profit: yup
            .string()
            .required(translate.validate("required")),
        activationPrice: yup
            .string()
            .required(translate.validate("required")),
        openTime: yup
            .string()
            .required(translate.validate("required")),
        reason: yup
            .string(),
    });
    return (
        <div>
            <Layout>
                <CommonForm schema={schema} defaultValue={{}}>
                    <OrderFormWithInformation/>
                </CommonForm>
            </Layout>
        </div>
    );
};

export default WithAuthSync(Detail);