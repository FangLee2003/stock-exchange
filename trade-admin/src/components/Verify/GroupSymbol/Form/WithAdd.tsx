import React from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {group_symbol_config} from "../group_symbol_config";
import useGroupSymbolApi from "@/hooks/useGroupSymbolApi";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";

const GroupSymbolFormWithAdd = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = group_symbol_config;
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {add} = useGroupSymbolApi()

    const withAdd = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return add.initiate({...payload});
        });
        notify();
        if (status) {
            await router.push("/group-symbol")
        }
    }
    const handleAdd = (payload: any) => handleConfirm(() => withAdd(payload));

    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form onSubmit={handleSubmit(handleAdd)}>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`request`)}</h2>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"groupSymbol"}
                                        name="groupSymbol"
                                    />
                                </div>
                            </div>

                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"description"}
                                        name="description"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"spreadMin"}
                                        name="spreadMin"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"spreadMax"}
                                        name="spreadMax"
                                    />
                                </div>
                            </div>
                        </div>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button type={"submit"} isLoading={isSubmitting}
                                    className={styles["button--update"]}>
                                Save
                            </Button>
                            {/*<Button isLoading={false} type={"submit"} className={styles["button--update"]}>*/}
                            {/*    Accept*/}
                            {/*</Button>*/}
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default GroupSymbolFormWithAdd;