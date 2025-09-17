import useFormService from "@/hooks/useFormService";
import useAccountApi from "@/hooks/useAccountApi";
import useService from "@/hooks/useService";
import styles from '../Account.module.scss'
import {useMemo} from "react";
import get from "lodash.get";

export default function AccountFormWithAddition({key, item, ...props}: any) {
    const {addAccountTransaction} = useAccountApi();
    const {callApi, translate, router} = useService()
    const type = useMemo(() => get(router, 'query.type') || 'live', [router.query]);

    const {handleSubmit, formState: {isSubmitting}} = useFormService();
    const submit = async (payload: any) => {
        let {status, notify} = await callApi(() => {
            return addAccountTransaction.initiate({
                ...payload,
                "groupId": item.id,
                "requestMaster": "0"
            })
        });
        notify();
        if (status) {
            await router.push({pathname: "/", query: {type}}, "/")
        }
    };

    const {
        groupName,
        initialDeposit,
        description,
        icon
    } = item;
    return (
        <form key={key} onSubmit={handleSubmit(submit)} className={styles["c-card-container"]}>
            <div className={styles["c-card-container__row-header"]}>
                <div>
                    <div>{groupName}</div>
                    <img src={"/card-icon.png"} className='h-12 w-auto my-2' alt="Card icon"/>
                </div>
                <div>
                    <label className={`${styles["c-card-container__badge"]} uppercase`}>{type}</label>
                </div>
            </div>
            <div className={styles["c-card-container__row-detail"]}>
                <label className=''>{translate.user('account.initialDeposit')}</label>
                <label className=''>{initialDeposit}</label>
            </div>
            <div className={styles["c-card-container__row-detail"]}>
                <label className=''>{translate.user('account.leverage')}</label>
                <label className=''>1:100</label>
            </div>
            <div className={styles["c-card-container__row-detail"]}>
                <label className=''>{translate.user('account.description')}</label>
                <label className=''></label>
            </div>
            <button
                type={"submit"}>{translate.user(type === 'demo' ? 'account.createDemoAccount' : 'account.createLiveAccount')}
            </button>
        </form>
    )
}

