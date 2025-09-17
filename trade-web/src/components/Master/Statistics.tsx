import React, {useEffect, useMemo, useState} from 'react';
import CopyTradingCard from "@/components/Master/CopyTradingCard";
import useService from "@/hooks/useService";
import SelectAccount from "@/components/GoTrade/SelectAccount";
import Button from "@/UI/Button";
import useCopyTradingApi from "@/hooks/useCopyTradingApi";
import Card from "@/UI/Statistics/Card"
import TwoColorProgressBar from "@/UI/Statistics/TwoColorProgressBar"
import StatisticAreaChart from "@/UI/Statistics/StatisticAreaChart";
import ProfitTable from "@/UI/Statistics/ProfitTable";

const Statistics = () => {
    const {translate, dispatch, callApi, router} = useService();
    const {getInfoMaster} = useCopyTradingApi();

    // @ts-ignore
    const {data} = getInfoMaster.useQuery({accountTransactionId: router?.query?.id});

    return (
        <div className="w-full flex flex-col items-center gap-4 px-2 pt-24 md:p-10">
            <div className="w-full grid grid-cols-1 md:grid-cols-3 gap-4">
                <div className="bg-white md:col-span-2 flex flex-col gap-4 text-dark p-4 rounded shadow">
                    <label className='text-md font-bold text-center'>{translate.master("profitability")}</label>
                    <TwoColorProgressBar
                        completedTitle={translate.master("avgPositiveProfit")}
                        remainingTitle={translate.master("avgNegativeProfit")}
                        completedPercentage={data?.avgPositiveProfit}
                        remainingPercentage={data?.avgNegativeProfit}
                    />
                    {data != undefined && <StatisticAreaChart data={data?.profitDay}/>}
                </div>
                <div>
                    <Card avgProfitDay={data?.avgProfitDay}
                          preferentialFee={data?.preferentialFee}
                          moneyManager={data?.transactionAccount}>
                    </Card>
                    <div className="bg-white flex flex-col gap-4 text-dark p-4 rounded shadow">
                        <label className='text-sm font-bold text-center'>{translate.master("trading")}</label>
                        <TwoColorProgressBar completedTitle={translate.master("allGrowth")}
                                             completedPercentage={data?.percent}/>
                        <TwoColorProgressBar completedTitle={translate.master("balanceDrawdown")}
                                             completedPercentage={data?.averageBalance}/>
                    </div>
                </div>
                <div className="bg-white w-full md:col-span-3 flex flex-col gap-4 text-dark py-4">
                    <label className='text-md font-bold text-center'>{translate.master("profitMonth")}</label>
                    <div className={"h-auto"}>
                        <ProfitTable data={data?.profitMonth}/>
                    </div>
                </div>
            </div>
        </div>
    )
        ;
};

export default Statistics;
