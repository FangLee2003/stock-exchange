import React from 'react';
import styles from "@/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import useCustomerApi from "@/hooks/useCustomerApi";

const CustomerFormWithChangePassword = () => {
    const {translate, router, callApi} = useService();
    const {reset, handleSubmit, setValue, formState: {isSubmitting, errors}, values} = useFormService();

    const {changePassword} = useCustomerApi();

    const withChangePassword = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return changePassword.initiate({...payload, userId: router.query.userId});
        });
        notify();
        if (status) {
            await router.push("/customer")
        }
    }

    const handleChangePassword  = (payload: any) => handleConfirm(() => withChangePassword(payload));

    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form onSubmit={handleSubmit(handleChangePassword)}>
                        <div className={styles["user-information"]}>
                            <h2>{translate.user(`profile.changePassword`)}</h2>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"password"}
                                        name="password"
                                        type={`password`}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"confirmPassword"}
                                        name="confirmPassword"
                                        type={`password`}
                                    />
                                </div>
                            </div>
                        </div>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button type={"submit"} isLoading={isSubmitting}
                                    className={styles["button--update"]}>
                                {translate.form("save")}
                            </Button>
                        </div>
                    </form>
                </div>
            </div>
        </div>

    );
};

export default CustomerFormWithChangePassword;
