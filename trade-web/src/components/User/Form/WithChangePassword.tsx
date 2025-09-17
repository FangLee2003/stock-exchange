import React, {useState} from 'react';
import {InputField} from "@/Fields/InputField";
import useService from "@/hooks/useService";
import {IChangePasswordPayload} from "src/types";
import useFormService from "@/hooks/useFormService";
import * as yup from "yup";
import styles from '../User.module.scss';
import Button from "@/UI/Button";
import UserForm from "@/components/User/Form/UserForm";
import useGetStore from "@/hooks/useGetStore";
import {selectUserBasic} from "@/services/reducers/userReducer";
import pick from "lodash.pick";
import useUserApi from "@/hooks/useUserApi";

const ChangePassword = () => {
    const {callApi, router, translate} = useService();
    const {changePassword} = useUserApi();
    const {handleSubmit, formState: {isSubmitting, errors}} = useFormService();
    const previous = router.query?.previous;
    const [eyePassword, setEyePassword] = useState(true);
    const [eyeConfirmPassword, setEyeConfirmPassword] = useState(true);
    let hasAuth = previous && previous.includes("/auth/verify-otp");
    const handleEyePasswordChange = () => {
        setEyePassword(!eyePassword);
    }
    const handleEyeConfirmPassword = () => {
        setEyeConfirmPassword(!eyeConfirmPassword)
    }
    // Events
    const handleLoginSubmit: any = async (payload: IChangePasswordPayload) => {
        let {status, notify} = await callApi(() => {
            return changePassword.initiate({
                ...payload,
                type:hasAuth ?"FORGOT":"CHANGE"
            });
        });
        notify();
        if (status) {
            if (hasAuth) {
                router.push('/auth/login');
            } else {
                router.push('/user/profile');
            }
        }
    };

    return (
        <div className={styles["c-with-change-password"]}>
            <div className={styles["c-with-change-password__container"]}>
                <label role={"button"}
                       className={styles["c-with-change-password__title"]}>{translate.user("profile.changePassword")}</label>
                <form onSubmit={handleSubmit(handleLoginSubmit)}>
                    <InputField
                        label={"email"}
                        name="email"
                        disabled={true}
                        className={"border focus:outline-none w-full h-[36px] rounded-md px-2"}
                    />
                    {!hasAuth && (
                        <InputField
                            name="currentPassword"
                            type={"text"}
                            containerClassName={"flex border rounded-md px-1"}
                        >
                        </InputField>
                    )}
                    <InputField
                        name="password"
                        type={eyePassword ? "password" : "text"}
                        containerClassName={"flex border rounded-md px-1"}
                    >
                        <button type={"button"} onClick={handleEyePasswordChange}>
                            <i className={`"bi " ${!eyePassword ? 'bi-eye-fill' : 'bi-eye-slash-fill'}`}></i>
                        </button>
                    </InputField>
                    <InputField
                        name="confirmPassword"
                        type={eyeConfirmPassword ? "password" : "text"}
                        containerClassName={"flex border rounded-md px-1"}
                    >
                        <button type={"button"} onClick={handleEyeConfirmPassword}>
                            <i className={`"bi " ${!eyeConfirmPassword ? 'bi-eye-fill' : 'bi-eye-slash-fill'}`}></i>
                        </button>
                    </InputField>
                    <div className={styles["c-with-change-password__button"]}>
                        <Button
                            isLoading={isSubmitting}
                            type="submit"
                        >
                            {translate.user("profile.changePassword")}
                        </Button>
                    </div>
                </form>
            </div>
        </div>
    );
};

const UserFormWithChangePassword = () => {
    const {translate,router} = useService();
    const user = useGetStore(selectUserBasic);
    const previous = router.query?.previous;
    let hasAuth = previous && previous.includes("/auth/verify-otp");
    const schema = yup.object().shape({
        email: yup
            .string()
            .email(translate.validate("format.email"))
            .required(translate.validate("required")),
        currentPassword:!hasAuth ? yup
            .string()
            .required(translate.validate("required")) : yup
            .string(),
        password: yup
            .string()
            .required(translate.validate("required")),
        confirmPassword: yup
            .string()
            .required(translate.validate("required"))
            .min(6, translate.validate("format.min", {length: 6}))
            .max(12, translate.validate("format.max", {length: 12}))
            .oneOf([yup.ref("password")], translate.validate("format.verifyPasswordMatch")),
    });

    return (
        <UserForm schema={schema} defaultValue={{...pick(user, 'email')}}>
            <ChangePassword/>
        </UserForm>
    )
}

export default UserFormWithChangePassword;
