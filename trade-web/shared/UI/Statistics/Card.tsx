import React from "react";
import CopyTradingCard from "@/components/Master/CopyTradingCard";
import {ReactFCWithChildren} from "@/types";
import {IScalperMaster} from "@/types/statistics";
import {convertStringToFixed} from "@/utils/help";
import useService from "@/hooks/useService";

const Card: ReactFCWithChildren<{
    // item: IScalperMaster
    avgProfitDay: any,
    preferentialFee: any,
    moneyManager: any,
}> = ({
          // item,
          avgProfitDay,
          preferentialFee,
          moneyManager
      }) => {
    const {translate} = useService();
    return (
        <div
            className='w-full h-auto bg-white flex flex-col gap-4 mb-4 px-6 pb-2 border border-white rounded shadow text-dark'>
            <label className='w-1/2 bg-blue-900 mx-auto p-1 text-white text-center rounded-b-lg'>{translate.master("socialTrading")}</label>
            <label className='text-sm font-bold text-center'>Scalper Master</label>
            <div className='grid grid-cols-3 justify-items-center gap-4 text-xs'>
                <div className='flex flex-col gap-1'>
                    <label className=''>{translate.master("roi")}</label>
                    <label
                        className={`${avgProfitDay < 0 ? "text-accent" : "text-primary"} font-semibold`}>
                        {convertStringToFixed(avgProfitDay)}%
                    </label>
                </div>
                <div className='flex flex-col gap-1'>
                    <label className=''>{translate.master("preferentialFee")}</label>
                    <label className='font-semibold'>{convertStringToFixed(preferentialFee)}%</label>
                </div>
                <div className='flex flex-col gap-1'>
                    <label className=''>{translate.master("moneyManager")}</label>
                    <label className='font-semibold'>{moneyManager}</label>
                </div>
            </div>
            {/* {children} */}
            <button className='w-full bg-primary py-1 px-2 text-white rounded-full'>Follow</button>
        </div>
    )
}
export default Card;
