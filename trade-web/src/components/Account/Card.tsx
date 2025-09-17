import React, {useMemo} from 'react'
import useService from "@/hooks/useService";
import Link from "next/link";
import styles from '@/components/Account/Account.module.scss';
import get from "lodash.get";

export default function AccountCard({key, item, ...props}: any) {
    const {translate, router} = useService();
    const type = useMemo(() => get(router, 'query.type') || 'live', [router.query])
    const {
        id,
        transactionAccount,
        currency,
        balance,
        leverageCode,
        requestMaster,
        equity,
        margin,
        credit,
        forWithdrawal,
        groupIcon,
        groupName,
        groupType,
        payments,
    } = item;
    const nextToPage = (key: string) => {
        router.push({pathname:`/${key}`,query:{id}},key)
    }
    return (
        <div key={key} className={styles["c-card-container"]}>
            <div className='w-full flex flex-row gap-2 mb-2'>
                <img src={groupIcon} className='h-12 w-auto' alt="Card icon"/>
                <div className='flex flex-col gap-1'>
                    <label className='text-xl font-bold'>{balance} {currency}</label>
                    <label className='text-xs'>{translate.user('account.accounts')}: {transactionAccount}</label>
                </div>
                <Link href={`/account/detail/${id}`} className='text-xl ml-auto'>...</Link>
            </div>
            <div className={"h-56 w-full"}>
                <div
                    className={`w-full grid ${type === "live" ? "grid-cols-3" : "grid-cols-2"} gap-2 lg:gap-4 text-white`}>
                    {type === 'live' &&
                        <button onClick={() => nextToPage(`account/deposit/${item.id}`)}
                                className={"bg-secondary text-sm  rounded p-1 truncate"}>
                            {translate.user('account.deposit')}
                        </button>
                    }
                    {type === "live"
                        &&
                        <button
                            onClick={() => nextToPage(`account/withdraw/${item.id}`)}
                            className={"text-red-400 bg-transparent text-sm border border-accent rounded p-1 truncate"}>
                            {translate.user('account.withdraw')}
                        </button>
                    }
                    {type === 'demo' &&
                        <button
                            onClick={()=>router.push({pathname:"/account/addition",query:{type:"live"}},"/account/addition")}
                            className={"bg-secondary text-sm  rounded p-1 truncate"}>
                            {translate.user('account.convertToLive')}
                        </button>
                    }
                    <button onClick={() => nextToPage("go-trade")}
                            className={"bg-primary text-sm rounded p-1 truncate"}>{translate.user('account.goTrade')}</button>
                </div>
                {type === "live"
                    && (
                        <React.Fragment>
                            {payments && <label
                                className='text-xs uppercase mt-2'>{translate.user("account.lastPayment")}</label>}
                            {payments ? payments.slice(0, 2).map((item: any, index: number) => {
                                return (
                                    <div key={index} className='w-full flex flex-row gap-1 border-b p-2'>
                                        <img src={item.amount.includes("+") ? "/up.png" : "/down.png"}
                                             className='h-7 w-auto' alt="Down arrow"/>
                                        <div className='flex flex-col text-xs'>
                                            <label>{item?.paymentContext}</label>
                                            <label>{item?.createDate}</label>
                                        </div>
                                        <label className='ml-auto'>{item?.amount} {item?.currency}</label>
                                    </div>
                                )
                            }) : <div
                                className={"h-4/5 flex justify-center items-center text-xs"}>{translate.user("account.noPayment")}</div>}
                        </React.Fragment>
                    )
                }
                {
                    type === "demo"
                    &&
                    <React.Fragment>
                        <div className={styles["c-card-container__row-detail"]}>
                            <label className=''>{translate.user("account.initialRecharge")}</label>
                            <label className=''>{credit}</label>
                        </div>
                        <div className={styles["c-card-container__row-detail"]}>
                            <label className=''>{translate.user('account.leverage')}</label>
                            <label className=''>{leverageCode}</label>
                        </div>
                        <div className={styles["c-card-container__row-detail"]}>
                            <label className=''>{translate.user('account.description')}</label>
                            <label className=''></label>
                        </div>
                    </React.Fragment>
                }
            </div>
            <Link
                href={`/account/detail/${id}`}
                className={"flex justify-center items-center text-center border border-b-0 rounded-t-2xl h-8 w-4/5 uppercase hover:bg-primary"}>
                {translate.user("account.accountDetail")}
            </Link>
        </div>
    )
}

