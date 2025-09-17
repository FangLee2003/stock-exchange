import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useService from "@/hooks/useService";
import {group_symbol_config} from "../group_symbol_config";
import useFormService from "@/hooks/useFormService";
import {isEmpty} from "@firebase/util";
import get from "lodash.get";
import useGroupSymbolApi from "@/hooks/useGroupSymbolApi";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";

const GroupSymbolFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {defaultValue,} = group_symbol_config;
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {getById, update, remove} = useGroupSymbolApi()
    const {data} = getById.useQuery(router.query.detail, {skip: !router.query.detail});

    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({...data})
        }
    }, [data]);

    const onConfirmUpdate = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return update.initiate({...payload, listSymbol: []});
        });
        notify();
        if (status) {
            await router.push("/group-symbol")
        }
    }
    const handleUpdate = (payload: any) => handleConfirm(() => onConfirmUpdate(payload));

    const onConfirmRemove = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return remove.initiate({id: get(payload, 'id')});
        });
        notify();
        if (status) {
            await router.push("/group-symbol")
        }
    }

    const handleRemove = (payload: any) => handleConfirm(() => onConfirmRemove(payload));

    // @ts-ignore
    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form onSubmit={handleSubmit(handleUpdate)}>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`request`)}</h2>
                            <div className='mb-4 hidden'>
                                <div className="mt-2">
                                    <InputField
                                        label="id"
                                        name="id"
                                        hidden={true}
                                    />
                                </div>
                            </div>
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
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"created"}
                                        name="createdDate"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"updated"}
                                        name="updatedDate"
                                    />
                                </div>
                            </div>
                        </div>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button type={"submit"} isLoading={isSubmitting}
                                    className={styles["button--update"]}>
                                Update
                            </Button>
                            <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleRemove)}
                                    className={styles["button--reset"]}>
                                Delete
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

export default GroupSymbolFormWithInformation;