import Logo from "@/components/Logo";
import {FC, PropsWithChildren, useEffect} from "react";
import {FormProvider, useForm} from "react-hook-form";
import useService from "@/hooks/useService";
import styles from '@/components/Auth/Auth.module.scss';
import {yupResolver} from "@hookform/resolvers/yup";
import {removeCookie} from "@/components/Auth/cookies";

type IAuthFormProps<T> = {
    schema?: any,
    title: string,
    defaultValue?: any
}
const AuthForm: FC<PropsWithChildren<IAuthFormProps<any>>> = ({children, schema = {}, defaultValue = {}, title}) => {
    const methods = useForm<any>({
        defaultValues: defaultValue,
        resolver: yupResolver(schema)
    });
    const {translate} = useService();
    useEffect(() => {
        removeCookie("token");
    }, []);

    return (
        <FormProvider {...methods}>
            <div className={"h-screen flex flex-col justify-center mx-3"}>
                <Logo className="mb-10 mx-auto h-20 w-auto"/>
                <div
                    className={styles.form}>
                    <h2 className={styles["with-login__title"]}>
                        {translate.auth(title)}
                    </h2>
                    <div>
                        {children}
                    </div>
                </div>
            </div>
        </FormProvider>
    )
}

export default AuthForm;
