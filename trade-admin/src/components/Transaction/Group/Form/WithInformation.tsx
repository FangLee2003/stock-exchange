import React, {useEffect} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import {isEmpty} from "@firebase/util";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {SelectField} from "@/Fields/SelectField";
import {generateRandomString, handleConfirm} from "@/utils/help";
import useGroupTransactionApi from "@/hooks/useGroupTransactionApi";
import {onCancel} from "@/utils/notify";
import {listTypeAccount} from "@/config/constants";

const GroupTransactionFormWithInformation = () => {
    const {translate, router, callApi} = useService();
    const {reset, values, handleSubmit, formState: {isSubmitting}} = useFormService();
    const {get, getById, update, remove} = useGroupTransactionApi();
    const {data = {}} = getById.useQuery(router.query.detail, {skip: !router.query.detail})
    const groupData: any = get.useQuery({}).data;
    const onConfirmUpDate = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return update.initiate({...payload});
        });
        notify();
        if (status) {
            await router.push("/group-transaction")
        }
    }
    const handleUpdate = (payload: any) => handleConfirm(() => onConfirmUpDate(payload));

    const onConfirmRemove = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return remove.initiate({id: payload.id});
        });
        notify();
        if (status) {
            await router.push("/group-transaction")
        }
    }

    const handleRemove = (payload: any) => handleConfirm(() => onConfirmRemove(payload));

    const groupList = groupData?.map((item: any) => ({
        id: item?.groupName,
        value: item?.groupName
    }));
    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            // @ts-ignore
            reset({...data});
        }
    }, [data]);
    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form onSubmit={handleSubmit(handleUpdate)}>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`transactionAccount`)}</h2>
                            <div className='mb-4 hidden'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label="id"
                                        name="id"
                                        hidden={true}
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectField name={"groupName"} label={"groupName"}>
                                        {groupList?.map((item: any) => {
                                            return (
                                                <option value={item.value}
                                                        key={item.id}>{item.id}</option>
                                            )
                                        })}
                                    </SelectField>
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"initialDeposit"}
                                        name="initialDeposit"
                                        type={"number"}
                                        min={0}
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
                                    <SelectField name={"type"} label={"type"}
                                                 defaultValue={listTypeAccount[0].value}>
                                        {listTypeAccount.map((item: any) => {
                                            return (
                                                <option value={item.value}
                                                        key={item.id}>{item.id}
                                                </option>
                                            )
                                        })}
                                    </SelectField>
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        label={"icon"}
                                        name="icon"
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
                            {
                                values?.["updatedDate"] &&
                                <div className='mb-4'>
                                    <div className="mt-2">
                                        <InputField
                                            disabled={true}
                                            label={"updated"}
                                            name="updatedDate"
                                        />
                                    </div>
                                </div>
                            }
                        </div>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button type={"submit"} isLoading={isSubmitting}
                                    className={styles["button--update"]}>
                                {translate.form("update")}
                            </Button>
                            <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleRemove)}
                                    className={styles["button--reset"]}>
                                {translate.form("delete")}
                            </Button>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default GroupTransactionFormWithInformation;
