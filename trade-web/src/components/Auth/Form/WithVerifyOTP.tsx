import React, {LegacyRef, useMemo, useRef} from 'react';
import {InputField} from "@/Fields/InputField";
import useService from "@/hooks/useService";
import {IVerifyOTPPayload} from "src/types";
import useFormService from "@/hooks/useFormService";
import AuthForm from "@/components/Auth/Form/AuthForm";
import * as yup from "yup";
import styles from '@/components/Auth/Auth.module.scss';
import Button from "@/UI/Button";
import {InputOTPField} from "@/components/Common/Field/InputOTPField";
import useGetStore from "@/hooks/useGetStore";
import {selectUserBasic} from "@/services/reducers/userReducer";
import Countdown from "react-countdown";
import {setCookie} from "@/components/Auth/cookies";
import useAuthApi from "@/hooks/useAuthApi";
import withOtpSync from "@/components/Auth/withOtpSync";

const VerifyOTP = () => {
    const ref: LegacyRef<any> = useRef();
    const {callApi, router, translate} = useService();
    const {verifyOTP, resendOTP} = useAuthApi();
    const basic = useGetStore(selectUserBasic);
    const {handleSubmit, formState: {isSubmitting, errors}, values, control} = useFormService();
    const previous = router.query?.previous;
    const disableSubmit = useMemo(()=>values.otp.length !==6,[values])
    // Events
    const handleVerifyOTPSubmit: any = async (payload: IVerifyOTPPayload) => {
        let {status, data, notify} = await callApi(() => {
            return verifyOTP.initiate(payload);
        });
        notify();
        if (status && previous) {
            if (previous.includes("/auth/forgot-password")) {
                router.push({
                    pathname: "/auth/change-password",
                    query: {previous: router.pathname}
                }, "/auth/change-password")
            }
            if (previous.includes("/auth/register")) {
                // setCookie("token", data.data.jwtToken);
                router.push("/auth/login");
            }
            if (previous.includes("/auth/login")) {
                setCookie("token", data.data.jwtToken);
                router.push("/");
            }
        }
    };
    const resend = async () => {
        let {status, notify} = await callApi(() => {
            return resendOTP.initiate({...basic});
        });
        notify();
        if (ref.current) {
            ref.current.start();
        }
    };
    const renderer = ({hours, minutes, seconds, completed}: any) => {
        return (
            <button role="button"
                    disabled={!completed}
                    onClick={resend}
                    className={`${styles["btn--resend"]} text-primary`}>
                {translate.auth("verifyOtp.resend")} {seconds === 0 ? '' : `(${seconds})`}
            </button>
        );
    };
    return (
        <div className={styles["with-verify-otp"]}>
            <label
                className={styles["with-verify-otp__subtitle"]}>{translate.auth("verifyOtp.subtitle")} <span className={"text-secondary"}>{values?.email}</span></label>
            <form onSubmit={handleSubmit(handleVerifyOTPSubmit)}>
                <InputField
                    name="email"
                    className={"hidden"}
                />
                <InputOTPField name="otp" control={control}/>
                <Button
                    disabled={disableSubmit}
                    isLoading={isSubmitting}
                    type="submit"
                    className={styles["btn--submit"]}
                >
                    {translate.auth("verifyOtp.submit")}
                </Button>
                <Countdown date={Date.now() + 60000} renderer={renderer} ref={ref}/>
            </form>
        </div>
    );
};

const AuthFormWithVerifyOTP = () => {
    const user: any = useGetStore(selectUserBasic);
    const {translate, router} = useService();
    const schema = yup.object().shape({
        email: yup
            .string()
            .email(translate.validate("format.email"))
            .required(translate.validate("required")),
        otp: yup
            .string()
            .required(translate.validate("required")),
    });
    const values = {
        email: user?.email,
        otp: ""
    }

    return (
        <AuthForm schema={schema} title={"verifyOtp.title"} defaultValue={values}>
            <VerifyOTP/>
        </AuthForm>
    )
}

export default withOtpSync(AuthFormWithVerifyOTP);
