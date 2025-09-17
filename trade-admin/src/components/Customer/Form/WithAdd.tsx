import React, {useState} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import useCustomerApi from "@/hooks/useCustomerApi";
import {customer_config} from "@/components/Customer/customer_config";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {SelectField} from "@/Fields/SelectField";
import {generateRandomString, handleConfirm} from "@/utils/help";

const CustomerFormWithAdd = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = customer_config;
    const [eyePassword, setEyePassword] = useState(true);
    const [eyeConfirmPassword, setEyeConfirmPassword] = useState(true);
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {add} = useCustomerApi();
    const statusList = [
        {
            id: "customerInit",
            value: "INIT",
        },
        {
            id: "customerSuccess",
            value: "SUCCESS",
        },
    ]
    const handleEyePasswordChange = () => {
        setEyePassword(!eyePassword);
    }
    const handleEyeConfirmPassword = () => {
        setEyeConfirmPassword(!eyeConfirmPassword)
    }
    const withAdd = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return add.initiate({...payload});
        });
        notify();
        if (status) {
            await router.push("/customer")
        }
    }

    const handleAdd = (payload: any) => handleConfirm(() => withAdd(payload));

    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form onSubmit={handleSubmit(handleAdd)}>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`add`)}</h2>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"email"}
                                        name="email"
                                        type={"email"}
                                    />
                                </div>
                            </div>

                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"userName"}
                                        name="userName"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"phone"}
                                        name="phone"
                                        type={"number"}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectField name={"requestIb"} label={"requestIb"}
                                                 defaultValue={statusList[0].value}>
                                        {statusList.map((item: any) => {
                                            return (
                                                <option value={item.value}
                                                        key={item.id}>{translate.form(item.id)}</option>
                                            )
                                        })}
                                    </SelectField>
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        type={eyePassword ? "password" : "text"}
                                        label={"password"}
                                        name="password"
                                        containerClassName={"relative"}
                                    >
                                        <button type={"button"} className={"absolute top-[30px] right-3"}
                                                onClick={handleEyePasswordChange}>
                                            <i className={`"bi " ${!eyePassword ? 'bi-eye-fill' : 'bi-eye-slash-fill'}`}></i>
                                        </button>
                                    </InputField>
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        type={eyeConfirmPassword ? "password" : "text"}
                                        label={"confirmPassword"}
                                        name="confirmPassword"
                                        containerClassName={"relative"}
                                    >
                                        <button type={"button"} className={"absolute top-[30px] right-3"}
                                                onClick={handleEyeConfirmPassword}>
                                            <i className={`"bi " ${!eyeConfirmPassword ? 'bi-eye-fill' : 'bi-eye-slash-fill'}`}></i>
                                        </button>
                                    </InputField>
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

export default CustomerFormWithAdd;
