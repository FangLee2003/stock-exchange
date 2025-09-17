import React, {useEffect, useMemo, useState} from 'react';
import styles from "src/components/Common.module.scss";
import {InputField} from "@/Fields/InputField";
import Button from "@/UI/Button";
import useFormService from "@/hooks/useFormService";
import useService from "@/hooks/useService";
import useAccountTransactionApi from "@/hooks/useAccountTransactionApi";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import {generateRandomString, handleConfirm} from "@/utils/help";
import useSettingCurrencyApi from "@/hooks/useSettingCurrencyApi";
import SelectGroupTransaction from "@/components/Transaction/Section/SelectGroupTransaction";
import SelectLeverageCode from "@/components/Transaction/Section/SelectLeverageCode";
import SelectRequestMaster from "@/components/Transaction/Section/SelectRequestMaster";
import {SelectField} from "@/components/Field/SelectField";
import debounce from 'lodash.debounce';
import useCustomerApi from "@/hooks/useCustomerApi";
import isEmpty from "lodash.isempty";
import {ControllerRenderProps} from "react-hook-form/dist/types/controller";
import pick from "lodash.pick";

const AccountTransactionFormWithAdd = () => {
    const {translate, router, callApi} = useService();
    const {handleSubmit, setValue, formState: {isSubmitting,errors},values} = useFormService();
    const {add} = useAccountTransactionApi();
    const {getByEmail} = useCustomerApi();
    const {getExchangeRate} = useSettingCurrencyApi();
    const [listUser, setListUser] = useState<any>([]);
    // @ts-ignore
    const exchangeRate = getExchangeRate.useQuery({code: "USD"})?.data?.amount;
    const fetchOptions = async (searchQuery: string) => {
        if(!isEmpty((searchQuery))){
            let {notify, status, data} = await callApi(() => {
                return getByEmail.initiate({requestEmail: searchQuery});
            });
            if (status) {
                const convert = data.data.map((item: any) => ({
                    ...item,
                    label: item.email, value: item.id
                }));
                setListUser(convert);
            }
        }
    };

    const handleInputChange = (newValue: any) => {
        debouncedFetchOptions(newValue);
        return newValue;
    };

    const debouncedFetchOptions = debounce(fetchOptions, 150);
    const onConfirm = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return add.initiate(pick(payload,['userId','groupId','exchangeRate','leverageCode','requestMaster']));
        });
        notify();
        if (status) {
            await router.push("/account-transaction")
        }
    }

    const handleAdd = (payload: any) => handleConfirm(() => onConfirm(payload));

    const handleSelect = (e: any, field: ControllerRenderProps<any, any>) => {
        field.onChange(e.id);
    }
    const val = useMemo(()=>{
        return listUser.find((item:any)=>{
            return item.id ===values['userId'];
        }) || "";
    },[values]);
    useEffect(() => {
        setValue("exchangeRate", exchangeRate);
    }, [exchangeRate]);
    return (
        <div className={styles.request}>
            <div>
                <div className={styles.box}>
                    <form onSubmit={handleSubmit(handleAdd)}>
                        <div className={styles["user-information"]}>
                            <h2>{translate.form(`add`)}</h2>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectField
                                        onInputChange={handleInputChange}
                                        name={"userId"}
                                        label={"userId"}
                                        id={"userId"}
                                        isDisabled={false}
                                        placeholder={translate.form('userId')}
                                        options={listUser}
                                        callBack={handleSelect}
                                        value={val}
                                        isSearchable={true}
                                    >
                                    </SelectField>
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectGroupTransaction field={"id"} name={"groupId"} label={"groupId"}/>
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <InputField
                                        disabled={true}
                                        label={"exchangeRate"}
                                        name="exchangeRate"
                                    />
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectLeverageCode name={"leverageCode"} label={"leverageCode"}/>
                                </div>
                            </div>
                            <div className='mb-4'>
                                <div className="mt-2">
                                    <SelectRequestMaster/>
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

export default AccountTransactionFormWithAdd;
