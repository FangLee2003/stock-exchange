import {FC, PropsWithChildren} from "react";
import {FormProvider, useForm} from "react-hook-form";
import {yupResolver} from "@hookform/resolvers/yup";

type IAboutFormProps<T> = {
    schema?: any,
    defaultValue?: any
}
const AboutForm: FC<PropsWithChildren<IAboutFormProps<any>>> = ({children, schema = {}, defaultValue = {},}) => {
    const methods = useForm<any>({
        defaultValues: defaultValue,
        resolver: yupResolver(schema)
    });
    return (
        <FormProvider {...methods}>
            <div className={"w-full flex flex-col justify-center"}>
                <div
                    className="w-full bg-white py-3">
                    <div>
                        {children}
                    </div>
                </div>
            </div>
        </FormProvider>
    )
}

export default AboutForm;