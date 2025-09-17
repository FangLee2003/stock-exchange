import React from 'react';
import styles from "@/components/Account/History/HistoryTable.module.scss";
import withRow from "@/UI/EasyTable/core/withRow";
import {IPaymentHistory} from "@/types/account";

const HistoryRow = ({item, virtual}: any) => {
    const {amount, date, type, status}: IPaymentHistory = item;

    return (
        <div className={`${styles["easy-content--container"]} sm:flex`}>
            <div className={`${styles['easy__responsive']}`}>
                <div className={"flex justify-between items-center"}>
                    <div className={"flex items-center space-x-2"}>
                        <img src={amount.includes("+") ? "/up.png" : "/down.png"} className='h-4 w-auto'
                             alt="Down arrow"/>
                        <div className={"flex flex-col"}>
                            <label className='text-normal'>{date}</label>
                            <label className={"font-medium"}>{type}</label>
                            <label
                                className={`${status.includes("APPROVE") ? "text-secondary" : "text-accent"}`}>{status}</label>
                        </div>
                    </div>
                    <div>
                        {amount}
                    </div>
                </div>
            </div>
            <div className={styles['easy__column']}>
                <div className='flex justify-center gap-1'>
                    <img src={amount.includes("+") ? "/up.png" : "/down.png"} className='h-4 w-auto' alt="Down arrow"/>
                    <label className=''>{date}</label>
                </div>
            </div>
            <div className={styles['easy__column']}>
                {type}
            </div>
            <div className={`${styles['easy__column']} ${amount.includes("+") ? "text-secondary" : "text-accent"}`}>
                {amount}
            </div>
            <div
                className={`${styles['easy__column']} ${status.includes("APPROVE") ? "text-secondary" : "text-accent"}`}>
                {status}
            </div>
        </div>
    );
};

export default withRow(HistoryRow);