import React, {useState} from 'react';
import {InputField} from "@/Fields/InputField";
import useService from "@/hooks/useService";
import {IForgotPasswordPayload} from "src/types";
import useFormService from "@/hooks/useFormService";
import AuthForm from "@/components/Auth/Form/AuthForm";
import * as yup from "yup";
import styles from '@/components/Auth/Auth.module.scss';
import Button from "@/UI/Button";
import useAuthApi from "@/hooks/useAuthApi";

const ForgottenPassword = () => {
    const {callApi, router, translate} = useService();
    const {forgotPW} = useAuthApi();
    const [showNotify, setShowNotify] = useState(false);
    const {handleSubmit, formState: {isSubmitting, errors}, values} = useFormService();
    // Events
    const handleForgotPasswordSubmit: any = async (payload: IForgotPasswordPayload) => {
        let {status, notify} = await callApi(() => {
            return forgotPW.initiate(payload);
        });
        notify();
        if (status) {
            router.push({pathname: "/auth/verify-otp", query: {previous: router.pathname}}, "/auth/verify-otp")
        }
    };

    return (
        <div className={styles["with-forgotten-password"]}>
            <label
                className={styles["with-forgotten-password__subtitle"]}>{!showNotify ? translate.auth("forgotPassword.subtitle") : translate.notify("sentToEmail", {email: values.email})}</label>
            <form onSubmit={handleSubmit(handleForgotPasswordSubmit)}>
                {
                    !showNotify &&
                    <React.Fragment>
                        <InputField
                            name="email"
                        />
                        <Button
                            isLoading={isSubmitting}
                            type="submit"
                            className={styles["btn--submit"]}
                        >
                            {translate.auth("forgotPassword.title")}
                        </Button>
                        {/*<p role="button"*/}
                        {/*   className={styles["btn--resend"]}>*/}
                        {/*    {translate.auth("forgotPassword.resend")}?*/}
                        {/*</p>*/}
                    </React.Fragment>
                }
                {
                    showNotify &&
                    <React.Fragment>
                        <div className={"text-center font-bold"}>
                            {values?.email &&
                                <div
                                    className={"text-2xl"}>{translate.notify("sentToEmail", {email: values.email})}</div>}
                            <p className='text-base text-normal my-4'>{translate.notify('checkEmail')}</p>
                        </div>
                    </React.Fragment>
                }
            </form>
        </div>
    );
};

const UserAuthWithForgottenPassword = () => {
    const {translate} = useService();
    const schema = yup.object().shape({
        email: yup
            .string()
            .email(translate.validate("format.email"))
            .required(translate.validate("required")),
    });
    return (
        <AuthForm schema={schema} title={"forgotPassword.title"}>
            <ForgottenPassword/>
        </AuthForm>
    )
}

export default UserAuthWithForgottenPassword;
