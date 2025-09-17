import React, {useEffect, useState} from 'react';
import {InputField} from "@/Fields/InputField";
import useService from "@/hooks/useService";
import {IRegisterPayload} from "src/types";
import useFormService from "@/hooks/useFormService";
import AuthForm from "@/components/Auth/Form/AuthForm";
import * as yup from "yup";
import styles from '@/components/Auth/Auth.module.scss';
import Button from "@/UI/Button";
import useAuthApi from "@/hooks/useAuthApi";
import useTreeIbApi from "@/hooks/useTreeIbApi";
import get from "lodash.get";
import isEmpty from 'lodash.isempty'

const Register = () => {
    const {callApi, router, translate} = useService();
    const {register} = useAuthApi();
    const {registerByIb,verifyIb} = useTreeIbApi();
    const {handleSubmit, formState: {isSubmitting, errors}, values} = useFormService();
    const [eyePassword, setEyePassword] = useState(true);
    const [eyeConfirmPassword, setEyeConfirmPassword] = useState(true);

    const handleEyePasswordChange = () => {
        setEyePassword(!eyePassword);
    }
    const handleEyeConfirmPassword = () => {
        setEyeConfirmPassword(!eyeConfirmPassword)
    }
    // Events
    const handleRegisterSubmit: any = async (payload: IRegisterPayload) => {
        const isIb = router.query.hasOwnProperty("idClient") && router.query.hasOwnProperty("idParent");
        let {status, notify} = await callApi(() => {
            return isIb ? registerByIb.initiate({
                ...payload, ...router.query,
                "price": 0,
                type:"SUCCESS",
                userIb: `${router.query.idClient}`,
            }) : register.initiate(payload);
        });
        notify();
        if (status) {
            router.push({pathname: "/auth/verify-otp", query: {previous: router.pathname}}, "/auth/verify-otp")
        }
    };

    const handleLoginClick = () => {
        router.push("/auth/login");
    };

    const handlePolicyClick = () => {
        window.open("/policy");
    };

    const check = async() =>{
        if(get(router.query,'idParent') && get(router.query,'idClient')){
            const {data,notify,status} =await callApi(()=>verifyIb.initiate({userId:`${get(router.query,'idParent')}`,userGenId:`${get(router.query,'idClient')}`}))
            if(!status || get(data,'data.deletedDate') !==null){
                notify();
                router.push('register');
            }
        }
    }

    useEffect(()=>{
        check();
    },[router.query])
    return (
        <div className={styles["with-register"]}>
            <label role={"button"} onClick={handleLoginClick}
                   className={styles["with-register__subtitle"]}>{translate.auth("register.subtitle")}</label>
            <form onSubmit={handleSubmit(handleRegisterSubmit)}>
                <InputField
                    name="email"
                />
                <InputField
                    name="userName"
                />
                <InputField
                    name="phone"
                    type="number"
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
                <InputField
                    name="confirmPassword"
                    type={eyeConfirmPassword ? "password" : "text"}
                    containerClassName={"flex"}
                >
                    <button type={"button"} className={"border-b"} onClick={handleEyeConfirmPassword}>
                        <i className={`"bi " ${!eyeConfirmPassword ? 'bi-eye-fill' : 'bi-eye-slash-fill'}`}></i>
                    </button>
                </InputField>

                <InputField
                    labelProps={{
                        onClick:handlePolicyClick
                    }}
                    containerClassName={styles["with-register__terms"]}
                    className={"w-4 mr-2"}
                    name="agree"
                    label={"agree"}
                    type="checkbox"
                />
                <Button
                    isLoading={isSubmitting}
                    type="submit"
                    className={styles['btn--submit']}
                >
                    {translate.auth("register.button.title")}
                </Button>
            </form>
        </div>
    );
};

const AuthFormWithRegister = () => {
    const {translate} = useService();
    const schema = yup.object().shape({
        email: yup
            .string()
            .email(translate.validate("format.email"))
            .required(translate.validate("required")),
        password: yup
            .string()
            .required(translate.validate("required")),
        userName: yup
            .string()
            .required(translate.validate("required")),
        // phone: yup.string().matches(/^\d{10,}$/, translate.validate("format.phone")).nullable(),
        phone: yup.string().nullable(),
        agree: yup
            .boolean()
            .required(translate.validate("format.termsAgree")).oneOf([true], translate.validate("format.termsAgree")),
        confirmPassword: yup
            .string()
            .required(translate.validate("required"))
            .min(6, translate.validate("format.min", {length: 6}))
            .max(12, translate.validate("format.max", {length: 12}))
            .oneOf([yup.ref("password")], translate.validate("format.verifyPasswordMatch")),
        referral_code: yup
            .string()
    });

    return (
        <AuthForm schema={schema} title={"register.title"}>
            <Register/>
        </AuthForm>
    )
}

export default AuthFormWithRegister;
