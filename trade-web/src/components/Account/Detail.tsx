import React, {useEffect} from 'react';
import 'react-tabs/style/react-tabs.css';
import {ReactFCWithChildren} from "@/types";
import Link from "@/UI/Link";
import useService from "@/hooks/useService";
import {typeBankAccount} from "@/types/enums";
import {InputField} from "@/Fields/InputField";
import useFormService from "@/hooks/useFormService";
import styles from "@/components/Account/Account.module.scss";
import {ITransactionAccount} from "@/types/account";
import PopupProvider from "@/UI/Popup/PopupProvider";
import ButtonChangeLeverage from "@/components/Account/ButtonChangeLeverage";
import useAccountApi from "@/hooks/useAccountApi";

const AccountDetail: ReactFCWithChildren<any> = ({children}) => {
    const {router} = useService();
    const {getAccountTransactionById} = useAccountApi();
    const {data = {}} = getAccountTransactionById.useQuery({id: `${router.query?.id}`}, {skip: !router.query?.id})
    const {values, setValue,setFocus} = useFormService();
    const {translate} = useService();
    const Children = React.Children.map(children, child => child);
    const {pathname, query} = router;
    const resetForm = () => {
        setValue("form", "amount");
        setFocus("amount");
    };
    const {
        id,
        balance,
        type,
        leverageCode,
        currency,
        margin,
        equity,
        transactionAccount,
        groupName,
        forWithdrawal,
        credit
    }: ITransactionAccount = data;
    useEffect(()=>{
       setValue("transactionAccount",transactionAccount)
    },[transactionAccount])
    return (
        <div className={styles["p-account-detail"]}>
            <div className={styles["p-account-detail__container"]}>
                <div className={styles["p-account-detail__container--header"]}>
                    <label>{type}</label>
                    {
                        router.pathname.includes("detail") && <PopupProvider>
                            <ButtonChangeLeverage item={data}/>
                        </PopupProvider>
                    }
                </div>
                <div className={styles["p-account-detail__container--info"]}>
                    <label
                        className={styles["p-account-detail__container--info-title"]}>{translate.user("account.balance")}</label>
                    <div>
                        <hr/>
                        <label>
                            {balance} {currency}
                        </label>
                        <hr/>
                    </div>
                    <label className={styles["p-account-detail__container--info-price"]}>
                        {translate.user("account.equity")}: {equity || 0} {currency} |
                        {translate.user("account.margin")}: {Math.abs(margin) || 0} {currency}
                    </label>
                    <div className={styles["p-account-detail__container--info-account"]}>
                        {translate.user("account.account")}: {transactionAccount} | {groupName} |
                        {translate.user("account.leverage")}: {leverageCode}
                    </div>
                </div>
                {pathname.includes("account/detail") ? (
                    <React.Fragment>
                        <div className={styles["p-account-detail__container--tool-money"]}>
                            <div>
                                <label>{translate.user("account.credit")}</label>
                                <div>{credit || 0} {currency}</div>
                            </div>
                            <div className={"flex sm:flex-row flex-col items-end"}>
                                <label>{translate.user("account.forWithdrawal")}</label>
                                <div>{forWithdrawal || 0} {currency}</div>
                            </div>
                        </div>
                        <div className={`${styles["p-account-detail__container--tool-detail"]} ${type ==="DEMO"?"grid-cols-2":""}`}>
                            {type =="DEMO" && (
                                <Link url={`/account/addition?type=live`}
                                      className={styles["p-account-detail__container--tool-detail-deposit"]}>
                                    {translate.user("account.createAccountLive")}
                                </Link>
                            )}
                            {type === "LIVE" && (
                                <>
                                    <Link url={`/account/deposit/${router.query.id}`}
                                          className={styles["p-account-detail__container--tool-detail-deposit"]}>
                                        {translate.user("account.deposit")}
                                    </Link>
                                    <Link url={`/account/withdraw/${router.query.id}`}
                                          className={styles["p-account-detail__container--tool-detail-withdraw"]}>
                                        {translate.user("account.withdraw")}
                                    </Link>
                                    <Link url={`/account/transfer/${router.query.id}`}
                                          className={styles["p-account-detail__container--tool-detail-internal-transfer"]}>
                                        {translate.user("account.internalTransfer")}
                                    </Link>
                                </>
                            )}
                            <Link url={`/go-trade`} query={{id}} className={styles["p-account-detail__container--tool-detail-go-trade"]}>
                                {translate.user("account.goTrade")}
                            </Link>
                        </div>
                    </React.Fragment>
                ) : !pathname.includes("account/transfer/") && (
                    <React.Fragment>
                        <div className='w-full flex gap-4'>
                            <label role={"button"} htmlFor={typeBankAccount.bank}
                                   className={`w-40 flex flex-col items-center gap-2 p-4 border border-neutral-400 rounded-md hover:bg-dark ${values.type === typeBankAccount.bank ? 'bg-dark' : ''}`}>
                                <img src="/card-icon.png" className='h-10 w-auto'/>
                                <div className='text-center text-base'>{translate.user('account.bankTransferUsd')}</div>
                                <InputField
                                    id={typeBankAccount.bank}
                                    value={typeBankAccount.bank}
                                    name="type"
                                    type={"radio"}
                                    style={{display: 'none'}}
                                    callBack={resetForm}
                                />
                            </label>
                            <label role={"button"} htmlFor={typeBankAccount.usdt}
                                   className={`w-40 flex flex-col items-center gap-2 p-4 border border-neutral-400 rounded-md hover:bg-dark ${values.type === typeBankAccount.usdt ? 'bg-dark' : ''}`}>
                                <img src="/card-icon.png" className='h-10 w-auto'/>
                                <div className='text-center text-base'>{translate.user('account.usdtTrc20')}</div>
                                <InputField
                                    id={typeBankAccount.usdt}
                                    value={typeBankAccount.usdt}
                                    name="type"
                                    type={"radio"}
                                    style={{display: 'none'}}
                                    callBack={resetForm}
                                />
                            </label>
                        </div>
                    </React.Fragment>
                )}
            </div>
            {Children && Children[0]}
        </div>
    );
};

export default AccountDetail;
