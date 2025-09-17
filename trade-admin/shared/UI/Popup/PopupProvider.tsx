import React from 'react';
import {FormProvider, useForm} from "react-hook-form";
import {ReactFCWithChildren} from "src/utils/types";

const PopupProvider: ReactFCWithChildren<any> = ({children}) => {
    const methods = useForm({
        defaultValues: {
            isOpen: []
        }
    });
    return (
        <FormProvider {...methods}>
            {children}
        </FormProvider>
    );
};

export default PopupProvider;