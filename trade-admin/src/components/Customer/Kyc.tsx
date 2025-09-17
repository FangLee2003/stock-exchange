import useService from "@/hooks/useService";
import React, {useEffect, useRef} from "react";
import {profile_config} from "@/components/Verify/Kyc/user.config";
import useCustomerApi from "@/hooks/useCustomerApi";
import useFormService from "@/hooks/useFormService";
import {isEmpty} from "@firebase/util";
import styles from "@/components/Verify/Kyc/User.module.scss";
import ProfileTabs from "@/components/Verify/Kyc/Tabs";
import CustomerFormWithInformation from "@/components/Customer/Form/WithInformation";
import CustomerFormWithAdditionalBankAccount from "@/components/Customer/Form/WithAddtionalBankAccount";
import Button from "@/UI/Button";
import {cloneObject, convertNullToEmpty, generateRandomString, handleConfirm} from "@/utils/help";
import {toast} from "react-toastify";
import ConfirmToast from "@/UI/Popup/ConfirmToast";
import useKycApi from "@/hooks/useKycApi";
import get from "lodash.get";
import {typeBankAccount} from "@/utils/types/enums";
import pick from "lodash.pick";
import AccountTransactionTable from "@/components/Transaction/Account/AccountTransactionTable";
import {onCancel} from "@/utils/notify";

const CustomerKyc = () => {
    const {translate, router, callApi} = useService();
    const refTab = useRef();
    const {tabs_customer, defaultValue, fields_reset} = profile_config;
    const {update, lock} = useCustomerApi();
    const {getUserById} = useKycApi();
    const {reset, handleSubmit, formState: {isSubmitting, errors}} = useFormService();
    const {data} = getUserById.useQuery(router.query.detail, {skip: !router.query.detail});

    const onConfirm = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return update.initiate(convertNullToEmpty({
                ...cloneObject(payload),
                phone: "",
                name: ""
            }, [], ["bankAccountLists", "usdtAccountLists"]));
        });
        notify();
        if (status) {
            await router.push("/customer")
        }
    };

    const handleUpdate = async (payload: any) => {
        const {bankAccountLists, usdtAccountLists, id} = payload;
        if (isEmpty(bankAccountLists) && isEmpty(usdtAccountLists)) {
            toast.warning(translate.notify("checkAccount"));
            if (refTab.current) {
                // @ts-ignore
                refTab.current.activeTab({id: "accountInformation"})
            }
        } else {
            toast(
                <ConfirmToast
                    message={translate.notify("confirmMessage")}
                    onConfirm={() => onConfirm(pick(payload, ['email', 'name', 'phone', 'country', 'city', 'district', 'address', 'identifyName', 'identifyNumber', 'issuePlace', 'issueDate', 'frontIdentityImage', 'behideIdentityImage', 'bankAccountLists', 'usdtAccountLists']))}
                    onCancel={onCancel}
                />,
                {
                    autoClose: false,
                    position: toast.POSITION.TOP_CENTER,
                    toastId: id
                });
        }
    };

    const withLock = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return lock.initiate({email: get(payload, 'email'), type: "LOCK"});
        });
        notify();
    }
    const withUnLock = async (payload: any) => {
        let {notify, status} = await callApi(() => {
            return lock.initiate({email: get(payload, 'email'), type: "OPEN"});
        });
        notify();
    }
    const handleLock = (payload: any) => handleConfirm(() => withLock(payload));

    const handleUnlock = (payload: any) => handleConfirm(() => withUnLock(payload));

    const backTab = (e: any) => {
        e.preventDefault();
        toast.warning(translate.notify("checkAccount"));
        if (refTab.current) {
            // @ts-ignore
            refTab.current.activeTab({id: "userInformation"})
        }
    };
    useEffect(() => {
        // @ts-ignore
        if (!isEmpty(data)) {
            const bankAccounts: any = get(data, 'bankAccounts');
            const newData = {
                bankAccountLists: Array.isArray(bankAccounts) ? bankAccounts.filter((item: any) => item.typeBankAccount === typeBankAccount.bank) : [],
                usdtAccountLists: Array.isArray(bankAccounts) ? bankAccounts.filter((item: any) => item.typeBankAccount === typeBankAccount.usdt) : []
            }
            // @ts-ignore
            reset({...defaultValue, ...data, ...data.userProfile, ...newData});
        }
    }, [data]);
    return (
        <div className={styles.profile}>
            <div>
                <div className={styles.box}>
                    <h1>{translate.user("profile.title")}</h1>
                    <form>
                        <ProfileTabs tab_titles={tabs_customer} ref={refTab}>
                            <CustomerFormWithInformation/>
                            <CustomerFormWithAdditionalBankAccount/>
                            <AccountTransactionTable/>
                        </ProfileTabs>
                        <div className={"max_sm:flex justify-center h-12"}>
                            <Button isLoading={false} onClick={!isEmpty(errors) ? backTab : handleSubmit(handleUpdate)}
                                    type={"button"}
                                    className={styles["button--update"]}>
                                {translate.form("update")}
                            </Button>
                            {/*{data?.["status"] === 'OPEN' ?*/}
                            {/*    <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleLock)}*/}
                            {/*            className={styles["button--reset"]}>*/}
                            {/*        Lock*/}
                            {/*    </Button>*/}
                            {/*    :*/}
                            {/*    <Button type={"button"} isLoading={isSubmitting} onClick={handleSubmit(handleUnlock)}*/}
                            {/*            className={styles["button--accept"]}>*/}
                            {/*        Unlock*/}
                            {/*    </Button>*/}
                            {/*}*/}
                        </div>
                    </form>
                </div>
            </div>
        </div>
    );
};

export default CustomerKyc;
