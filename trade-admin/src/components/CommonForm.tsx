import React, {FC, PropsWithChildren} from "react";
import {FormProvider, useForm} from "react-hook-form";
import {yupResolver} from "@hookform/resolvers/yup";

type ICommonFormProps<T> = {
    schema: any,
    defaultValue?: any
}
const CommonForm: FC<PropsWithChildren<ICommonFormProps<any>>> = ({children, schema, defaultValue = {}}) => {
    const methods = useForm<any>({
        defaultValues: defaultValue,
        resolver: yupResolver(schema)
    });
    return (
        <FormProvider {...methods}>
            {children}
        </FormProvider>
    )
}

export default CommonForm;