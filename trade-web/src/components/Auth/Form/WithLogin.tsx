import React, {useState} from 'react';
import {InputField} from "@/Fields/InputField";
import useService from "@/hooks/useService";
import useUserApi from "@/hooks/useUserApi";
import {ILoginPayload} from "src/types";
import useFormService from "@/hooks/useFormService";
import AuthForm from "@/components/Auth/Form/AuthForm";
import * as yup from "yup";
import styles from '@/components/Auth/Auth.module.scss';
import Button from "@/UI/Button";
import {setUserBasic} from "@/services/reducers/userReducer";
import {setCookie} from "@/components/Auth/cookies";
import useAuthApi from "@/hooks/useAuthApi";

const Login = () => {
    const {callApi, router, translate, dispatch} = useService();
    const {login,} = useAuthApi();
    const {getProfile} = useUserApi();
    const {handleSubmit, formState: {isSubmitting, errors}} = useFormService();
    const [eyePassword, setEyePassword] = useState(true);
    const handleEyePasswordChange = () => {
        setEyePassword(!eyePassword)
    }
    // Events
    const handleLoginSubmit: any = async (payload: ILoginPayload) => {
        let {status, notify, isVerifyError, data: {data}} = await callApi(() => {
            return login.initiate(payload);
        });
        notify();
        if (isVerifyError) {
            // @ts-ignore
            await dispatch(setUserBasic({...payload, verifyOTP: isVerifyError}))
            await router.push({
                pathname: "/auth/verify-otp",
                query: {
                    ...payload,
                    verifyOTP: isVerifyError,
                    previous: router.pathname
                }
            }, "/auth/verify-otp");
        } else if (status) {
            setCookie("token", data.jwtToken);
            // @ts-ignore
            dispatch(getProfile.initiate());
            await router.push("/");
        }
    };

    const handleSignUpClick = () => {
        router.push("/auth/register")
    };

    const handleForgotPWClick = () => {
        router.push("/auth/forgot-password");
    };

    return (
        <div className={styles["with-login"]}>
            <label role={"button"} onClick={handleSignUpClick}
                   className={styles["with-login__subtitle"]}>{translate.auth("login.subtitle")}</label>
            <form onSubmit={handleSubmit(handleLoginSubmit)}>
                <InputField
                    name="email"
                />
                <InputField
                    name="password"
                    type={eyePassword ? "password" : "text"}
                    containerClassName={"flex"}
                >
                    <button type={"button"} className={"border-b"} onClick={handleEyePasswordChange}>
                        <i className={`"bi " ${!eyePassword ? 'bi-eye-fill' : 'bi-eye-slash-fill'}`}></i>
                    </button>
                </InputField>
                <p role="button" onClick={handleForgotPWClick}
                   className={styles["btn--forgot-password"]}>
                    {translate.auth("forgotPassword.title")}?
                </p>
                <Button
                    isLoading={isSubmitting}
                    type="submit"
                    className={styles["btn--submit"]}
                >
                    {translate.auth("login.button.title")}
                </Button>
            </form>
            {/*<div*/}
            {/*    className={styles["with-login__divided"]}>*/}
            {/*    <p*/}
            {/*        className="text-center font-bold mx-3.5">*/}
            {/*        {translate.auth("login.or")}*/}
            {/*    </p>*/}
            {/*</div>*/}
            {/*<div>*/}
            {/*    <button*/}
            {/*        disabled={isSubmitting}*/}
            {/*        type="button"*/}
            {/*        className={styles["btn--qr-code"]}*/}
            {/*    >*/}
            {/*        {translate.auth("login.continueWithQrCode")}*/}
            {/*    </button>*/}
            {/*</div>*/}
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
