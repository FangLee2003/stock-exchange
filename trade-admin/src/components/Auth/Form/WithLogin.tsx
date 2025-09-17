import React from 'react';
import useService from "@/hooks/useService";
import {ILoginPayload} from "src/utils/types";
import AuthForm from "@/components/Auth/Form/AuthForm";
import * as yup from "yup";
import styles from '@/components/Auth/Auth.module.scss';
import {setCookie} from "@/components/Auth/cookies";
import {statusAccepts} from "@/config/constants";
import useFormService from "@/hooks/useFormService";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useUserApi from "@/hooks/useUserApi";

const Login = () => {
    const {callApi, router, translate, dispatch} = useService();
    const {login} = useUserApi();
    const {handleSubmit, formState: {isSubmitting, errors}} = useFormService();
    // Events
    const handleLoginSubmit: any = async (payload: ILoginPayload) => {
        let {status, code, data} = await callApi(() => {
            // @ts-ignore
            return login.initiate({...payload, "isAdmin": 1});
        });
        if (status && statusAccepts.includes(code)) {
            setCookie("token", data.data.jwtToken);
            await router.push("/");
        }
    };

    return (
        <div className={styles["with-login"]}>
            <form onSubmit={handleSubmit(handleLoginSubmit)}>
                <InputField
                    name="email"
                />
                <InputField
                    name="password"
                    type="password"
                />
                <Button
                    isLoading={isSubmitting}
                    type="submit"
                    className={styles["btn--submit"]}
                >
                    {translate.auth("login.button.title")}
                </Button>
            </form>
        </div>
    );
};

const AuthFormWithLogin = () => {
    const {translate} = useService();
    const schema = yup.object().shape({
        email: yup
            .string()
            .email(translate.validate("format.email"))
            .required(translate.validate("required")),
        password: yup
            .string()
            .required(translate.validate("required")),
    });

    return (
        <AuthForm schema={schema} title={"login.title"}>
            <Login/>
        </AuthForm>
    )
}

export default AuthFormWithLogin;
