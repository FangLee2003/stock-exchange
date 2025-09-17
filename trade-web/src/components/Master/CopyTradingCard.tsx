import React from 'react';
import useService from "@/hooks/useService";
import {ReactFCWithChildren} from "@/types";
import {ITransactionMaster} from "@/types/master";
import {convertStringToFixed} from "@/utils/help";
import LineChart from "@/UI/Statistics/StatisticLineChart";
import useCopyTradingApi from "@/hooks/useCopyTradingApi";
import StatisticLineChart from "@/UI/Statistics/StatisticLineChart";
import {toast} from "react-toastify";

const CopyTradingCard: ReactFCWithChildren<{ item: ITransactionMaster }> = ({item}) => {
    const {translate, router} = useService();
    const {getInfoMaster} = useCopyTradingApi();

    const {data} = getInfoMaster.useQuery({accountTransactionId: item?.id});

    const notifyDeveloping = () => {
        toast.info(translate.master("developing"));
    };

    return (
        <div className='w-full h-auto bg-white flex flex-col gap-4 px-6 pb-2 border border-white rounded text-dark'>
            <label
                className='w-1/2 bg-blue-900 mx-auto p-1 text-white text-center rounded-b-lg'>{translate.master("socialTrading")}</label>
            <div className='w-full flex flex-row items-center gap-2 mb-2'>
                <img src={item?.linkAvatar || "/user.png"} className='h-10 w-10 rounded-full' alt="Card icon"/>
                <label className='text-xs font-bold'>{item?.transactionAccount}</label>
                <div className='flex flex-col gap-1 ml-auto text-right'>
                    <label className='text-xs'>{translate.form("email")}</label>
                    <label className='text-xs font-bold'>{item?.email}</label>
                </div>
            </div>
            <div className='flex flex-col gap-1'>
                <label className='text-xs'>{translate.master("invest")}</label>
                <label className='text-2xl text-accent font-bold'>{convertStringToFixed(item?.profitMonthly)}%</label>
            </div>
            <div className={`h-40`}>
                {data != undefined && <StatisticLineChart data={data?.profitDay}/>}
            </div>
            <div className='w-full flex flex-row gap-2 mb-2'>
                <button onClick={() => router.push(`/statistics/${item?.id}`)}
                        className='w-1/2 p-2 text-primary border border-primary rounded-lg'>
                    {translate.master("statistics")}
                </button>
                <button onClick={notifyDeveloping}
                        className='bg-primary w-1/2 py-1 px-2 text-white rounded-lg'>{translate.master("follow")}</button>
            </div>
        </div>
    )
};

export default CopyTradingCard;
