import React, {useMemo} from 'react';
import useService from "@/hooks/useService";
import styles from '@/container/GoTrade/Layout/Layout.module.scss'
import {convertStringToFixed} from "@/utils/help";
import {ITransactionAccount} from "@/types/account";
import useGetStore from "@/hooks/useGetStore";
import {selectInformationAccount} from "@/services/reducers/tradeReducer";
import PopupProvider from "@/UI/Popup/PopupProvider";
import MenuGoTrade from "@/container/GoTrade/Header/MenuGoTrade";

const DetailAccountSection = () => {
    const {


        balance,
        equity,
        margin,
        currency,
        marginLevel,
        freeFunds,
        profit
    }: ITransactionAccount = useGetStore(selectInformationAccount, null, {
        balance: 0, equity: 0, margin: 0, currency: "USD", freeFunds: 0, marginLevel: 0, profit: 0
    });
    const {translate} = useService();
    const colorProfit  = useMemo(()=>parseFloat(`${profit}`) >0 ?"text-secondary":(parseFloat(`${profit}`) <0 ?"text-accent":"text-white"),[profit])

    return (
        <div className={`${styles["l-header--right-items"]} overflow-auto`}>
            <div className={styles["l-header--right-items-info"]}>
                <div >
                    <label>
                        {translate.user("account.balance")}
                    </label>
                    <p className={styles["price"]}>
                        {convertStringToFixed(balance) || 0} <div>
                        {currency}
                    </div>
                    </p>
                </div>
                <div>
                    <label>
                        {translate.user("account.equity")}
                    </label>
                    <p className={styles["price"]}>
                        {convertStringToFixed(equity) || 0}  <div>
                        {currency}
                    </div>
                    </p>
                </div>
                <div>
                    <label>
                        {translate.user("account.freeFunds")}
                    </label>
                    <p className={styles["price"]}>
                        {convertStringToFixed(freeFunds) || 0}  <div>
                        {currency}
                    </div>
                    </p>
                </div>
                <div>
                    <label>
                        {translate.user("account.margin")}
                    </label>
                    <p className={styles["price"]}>
                        {Math.abs(convertStringToFixed(margin)) || 0} <div>
                        {currency}
                    </div>
                    </p>
                </div>
                <div>
                    <label>
                        {translate.user("account.marginLevel")}
                    </label>
                    <p className={styles["price"]}>
                        {convertStringToFixed(Math.abs((typeof marginLevel ==='string'&& marginLevel==="Infinity")?0:marginLevel))}
                        <div className={"!right-[-10px]"}>
                            %
                        </div>
                    </p>
                </div>
                <div>
                    <label >
                        {translate.user("account.profit")}
                    </label>
                    <p className={`${styles["price"]} !text-base ${colorProfit}`}>
                        {convertStringToFixed(profit) || 0}
                        <div>
                            {currency}
                        </div>
                    </p>
                </div>
            </div>
            <div className={styles["l-header--right-menu"]}>
                <PopupProvider>
                    <MenuGoTrade/>
                </PopupProvider>
            </div>
        </div>
    );
};

export default DetailAccountSection;
