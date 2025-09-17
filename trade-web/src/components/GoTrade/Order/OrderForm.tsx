import React, {useMemo} from 'react';
import * as yup from "yup";
import BoxForm from "@/components/BoxForm";
import {ReactFCWithChildren} from "@/types";
import useGetStore from "@/hooks/useGetStore";
import {selectSymbol} from "@/services/reducers/tradeReducer";
import useService from "@/hooks/useService";
import {IMatchCommandGoTrade} from "@/types/goTrade";

const OrderForm: ReactFCWithChildren<{ row?: any, type?: "pending" }> = ({children, row: data, type = ""}) => {
    // eslint-disable-next-line react-hooks/rules-of-hooks
    const row = data || useGetStore(selectSymbol);
    const price = useMemo(() => row?.bid || row?.currentPrice || 0, [row]);
    const {translate} = useService();
    const schema = useMemo(() => {
        return (row?.type !== IMatchCommandGoTrade.TP && row?.type !== IMatchCommandGoTrade.SL) ? yup.object().shape({
            stopLoss: yup
                .number().typeError("")
                // @ts-ignore
                .when((values, schema, options) => {
                    if (options.value !== 0) {
                        return schema.max(price, translate.validate("format.max_amount", {length: price}))
                    }
                    return schema
                })
            ,
            takeProfit: yup
                .number().typeError("")
                // @ts-ignore
                .when((values, schema, options) => {
                    if (options.value !== 0) {
                        return schema.min(price, translate.validate("format.min_amount", {length: price}));
                    }
                    return schema
                }),
            activationPrice: type === "pending" ? yup.number().typeError("").moreThan(0, translate.validate("overBalance")) : yup
                .string(),
        }) : yup.object().shape({
            value: yup
                // @ts-ignore
                .string(),
            price: row?.type === IMatchCommandGoTrade.TP ? yup
                .number().typeError("").min(price, translate.validate("format.min_amount", {length: price})) : yup
                .number().typeError("").max(price, translate.validate("format.max_amount", {length: price})),
        })
    }, [row, type]);

    return (
        <BoxForm schema={schema}
                 defaultValue={{
                     value: 0.01,
                     price: price,
                     activationPrice: price,
                     stopLoss: 0,
                     takeProfit: 0,
                     defaultPrice: price,
                     saveStopLoss:0,
                     saveTakeProfit:0
                 }}>
            {children}
        </BoxForm>
    );
};

export default OrderForm;
