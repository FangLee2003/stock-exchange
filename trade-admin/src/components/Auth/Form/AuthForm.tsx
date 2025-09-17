import {FC, PropsWithChildren, ReactNode} from "react";
import {FormProvider, useForm} from "react-hook-form";
import useService from "@/hooks/useService";
import styles from '@/components/Auth/Auth.module.scss';
import {yupResolver} from "@hookform/resolvers/yup";
import Logo from "@/components/Logo";

type IAuthFormProps<T> = {
    schema: any,
    title: string | ReactNode,
    defaultValue?: any
}
const AuthForm: FC<PropsWithChildren<IAuthFormProps<any>>> = ({children, schema, defaultValue = {}, title}) => {
    const methods = useForm<any>({
        defaultValues: defaultValue,
        resolver: yupResolver(schema)
    });
    const {translate} = useService();
    return (
        <FormProvider {...methods}>
            <div className={"h-screen flex flex-col justify-center mx-3"}>
                <div className={styles.form}>
                    <Logo className="mb-10 mx-auto h-20 w-auto"/>
                    <div>
                        {children}
                    </div>
                </div>
            </div>
        </FormProvider>
    )
}

export default AuthForm;